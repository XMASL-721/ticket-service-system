package com.ticket.purchase.lua;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;

/**
 * Redis Lua 脚本加载器
 * <p>
 * 在 Spring 容器启动时加载 classpath:lua/ 目录下的所有 Lua 脚本
 * 将 .lua 文件编译为 DefaultRedisScript 对象，运行时直接调用，无需重复解析
 * <p>
 * 高并发抢票的核心设计——Lua 脚本原子操作：
 * <p>
 * 为什么使用 Lua 脚本而不是 Redis 事务（MULTI/EXEC）？
 * 1. Lua 脚本在 Redis 中原子执行（不会被其他命令插入）
 * 2. Lua 脚本支持条件判断（GET 后判断库存是否充足再 DECRBY）
 * 3. Redis 事务不支持"根据上一步结果决定下一步操作"的逻辑
 * 4. Lua 脚本性能更好（一次网络往返 vs 多次）
 * <p>
 * 为什么不用 Redisson 的 RAtomicLong？
 * 1. RAtomicLong 只能做简单的增减，无法先判断再扣减
 * 2. Lua 脚本可以包含复杂的业务逻辑（判断+扣减+返回值）
 * 3. Lua 脚本是 Redis 官方推荐的原子操作方式
 */
@Slf4j
@Component
public class LuaScripts {

    /** 库存扣减脚本 */
    private DefaultRedisScript<Long> deductStockScript;

    /** 库存回滚脚本 */
    private DefaultRedisScript<Long> restoreStockScript;

    /**
     * 容器启动时加载 Lua 脚本
     * <p>
     * 使用 @PostConstruct 确保在 Bean 初始化完成后立即加载
     * 脚本加载失败时抛出异常，阻止服务启动（宁可启动失败也不能运行时出错）
     */
    @PostConstruct
    public void init() {
        // 加载库存扣减脚本
        deductStockScript = new DefaultRedisScript<>();
        deductStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/deduct_stock.lua")));
        deductStockScript.setResultType(Long.class);
        log.info("✅ Lua 脚本加载完成: deduct_stock.lua");

        // 加载库存回滚脚本
        restoreStockScript = new DefaultRedisScript<>();
        restoreStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/restore_stock.lua")));
        restoreStockScript.setResultType(Long.class);
        log.info("✅ Lua 脚本加载完成: restore_stock.lua");
    }

    /**
     * 执行库存扣减（原子操作）
     * <p>
     * 高并发场景下最频繁调用的方法，每次购票请求都会执行
     * <p>
     * 调用链路：
     * PurchaseController -> PurchaseServiceImpl -> LuaScripts.deductStock()
     * <p>
     * 返回值含义：
     * >= 0 : 扣减成功，返回剩余库存
     * -1   : 库存不足（已售罄）
     * -2   : 库存 key 不存在（未初始化或缓存失效）
     *
     * @param redisTemplate RedisTemplate（由调用方传入，支持泛型）
     * @param key           库存 key（格式：ticket:stock:{showId}:{ticketLevelId}）
     * @param quantity      扣减数量（正整数）
     * @return 脚本执行结果（见返回值说明）
     */
    public Long deductStock(RedisTemplate<String, Object> redisTemplate, String key, int quantity) {
        List<String> keys = Collections.singletonList(key);
        Long result = redisTemplate.execute(deductStockScript, keys, quantity);
        if (log.isDebugEnabled()) {
            log.debug("Lua 扣库存: key={}, quantity={}, result={}", key, quantity, result);
        }
        return result;
    }

    /**
     * 执行库存回滚（原子操作）
     * <p>
     * 在以下场景调用：
     * 1. Kafka 消息发送失败，补偿任务回滚库存
     * 2. 订单超时未支付，释放锁定的票
     * 3. 对账任务发现 Redis 与 DB 库存不一致，修正 Redis
     * <p>
     * 回滚时设置 totalStock 上限，防止重复回滚导致库存虚高
     *
     * @param redisTemplate RedisTemplate
     * @param key           库存 key
     * @param quantity      回滚数量
     * @param maxStock      总库存上限（回滚后不能超过此值）
     * @return 回滚后的当前库存值
     */
    public Long restoreStock(RedisTemplate<String, Object> redisTemplate, String key, int quantity, int maxStock) {
        List<String> keys = Collections.singletonList(key);
        Long result = redisTemplate.execute(restoreStockScript, keys, quantity, maxStock);
        log.info("Lua 回滚库存: key={}, quantity={}, maxStock={}, result={}", key, quantity, maxStock, result);
        return result;
    }
}
