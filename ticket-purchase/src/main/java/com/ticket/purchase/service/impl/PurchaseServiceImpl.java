package com.ticket.purchase.service.impl;

import cn.hutool.core.lang.UUID;
import com.ticket.common.core.constant.Constants;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.kafka.KafkaProducerHelper;
import com.ticket.common.redis.DistributedLock;
import com.ticket.common.redis.RedisUtil;
import com.ticket.purchase.dto.PurchaseRequest;
import com.ticket.purchase.entity.PurchaseMessage;
import com.ticket.purchase.entity.TicketStock;
import com.ticket.purchase.event.OrderCreateEvent;
import com.ticket.purchase.lua.LuaScripts;
import com.ticket.purchase.mapper.PurchaseMessageMapper;
import com.ticket.purchase.mapper.TicketStockMapper;
import com.ticket.purchase.service.PurchaseService;
import com.ticket.purchase.vo.PurchaseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 购票服务实现（高并发核心）
 * <p>
 * ======================================================================
 * 高并发抢票架构设计（四层一致性保障）
 * ======================================================================
 * <p>
 * 第一层：Redis Lua 脚本原子扣库存
 * - 在 Redis 中执行 Lua 脚本，原子性地检查并扣减库存
 * - 库存不足时直接返回"售罄"，不进入后续流程
 * - 这一层挡住 99% 的请求，保护 DB 不被击穿
 * <p>
 * 第二层：本地消息表 + Kafka 异步下单
 * - Lua 扣库存成功后，在同一 DB 事务中写入本地消息表（PurchaseMessage）
 * - 然后异步发送 Kafka 消息（OrderCreateEvent），订单服务消费后创建订单
 * - 本地消息表保证：即使 Kafka 发送失败，也有 DB 记录可以追溯和重试
 * <p>
 * 第三层：定时任务补偿重试
 * - 每 30 秒扫描 PENDING 状态的消息，重试发送到 Kafka
 * - 采用指数退避策略（30s -> 60s -> 120s -> 240s -> 480s）
 * - 超过最大重试次数（5次）后，回滚 Redis 库存并标记 FAILED
 * <p>
 * 第四层：Redis vs DB 对账
 * - 每 5 分钟比对 Redis 库存与 DB 库存
 * - 如果 Redis 比 DB 少（且无 PENDING 消息），说明有漏扣，修复 Redis
 * - 如果 Redis 比 DB 多，说明有超卖风险，以 DB 为准修复 Redis
 * <p>
 * ======================================================================
 * 幂等性保证
 * ======================================================================
 * - 前端在用户点击"购票"前先获取一次性 idempotentToken
 * - 服务端通过 Redis SETNX 验证 token 唯一性（5分钟过期）
 * - 同一 token 只能购票一次，防止重复提交
 * <p>
 * ======================================================================
 * 限流策略
 * ======================================================================
 * - 每用户每场次最多请求 10 次/秒（Redis 计数器）
 * - 超过限制返回 RATE_LIMIT 错误，保护系统不被恶意刷接口
 * <p>
 * ======================================================================
 * 分布式锁
 * ======================================================================
 * - 购票主流程使用 Redisson 分布式锁，防止同一用户并发购票
 * - 锁粒度：userId + showId（同一用户同一节目不能并发购票）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final RedisUtil redisUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final LuaScripts luaScripts;
    private final DistributedLock distributedLock;
    private final KafkaProducerHelper kafkaProducerHelper;
    private final TicketStockMapper ticketStockMapper;
    private final PurchaseMessageMapper purchaseMessageMapper;

    /** 限流阈值：每用户每场次最多请求次数（每秒） */
    private static final int RATE_LIMIT_THRESHOLD = 10;

    /** 幂等 token 过期时间（分钟） */
    private static final int IDEMPOTENT_EXPIRE_MINUTES = 5;

    /** 本地消息首次重试延迟（秒） */
    private static final int FIRST_RETRY_DELAY_SECONDS = 30;

    /** 单次重试处理的最大消息数量 */
    private static final int RETRY_BATCH_SIZE = 100;

    @Override
    public PurchaseResult purchase(Long userId, PurchaseRequest request) {
        // ========== 1. 幂等校验 ==========
        // 使用 Redis SETNX 验证 idempotentToken 的唯一性
        // 同一 token 只能使用一次，防止前端重复提交或用户快速双击
        if (request.getIdempotentToken() != null && !request.getIdempotentToken().isEmpty()) {
            String idempotentKey = Constants.REDIS_IDEMPOTENT + request.getIdempotentToken();
            boolean isFirstRequest = redisUtil.setNx(idempotentKey, String.valueOf(userId),
                    IDEMPOTENT_EXPIRE_MINUTES, TimeUnit.MINUTES);
            if (!isFirstRequest) {
                // token 已被使用，说明是重复请求
                log.warn("重复购票请求: userId={}, token={}", userId, request.getIdempotentToken());
                throw new BusinessException(ErrorCode.DUPLICATE_PURCHASE);
            }
        }

        // ========== 2. 限流检查 ==========
        // 每用户每场次限制请求频率，防止恶意刷接口
        String rateLimitKey = Constants.REDIS_RATE_LIMIT + userId + ":" + request.getShowId();
        Long currentCount = redisUtil.increment(rateLimitKey, 1);
        if (currentCount != null && currentCount == 1) {
            // 首次请求，设置 1 秒过期（滑动窗口限流）
            redisUtil.expire(rateLimitKey, 1, TimeUnit.SECONDS);
        }
        if (currentCount != null && currentCount > RATE_LIMIT_THRESHOLD) {
            log.warn("购票请求限流: userId={}, showId={}, count={}", userId, request.getShowId(), currentCount);
            throw new BusinessException(ErrorCode.RATE_LIMIT);
        }

        // ========== 3. 分布式锁保护 ==========
        // 防止同一用户同一节目并发购票（多个浏览器标签、多个设备等）
        String lockKey = Constants.REDIS_LOCK + "purchase:" + userId + ":" + request.getShowId();
        return distributedLock.executeWithLock(lockKey, 1, 5, TimeUnit.SECONDS, () -> {
            return doPurchase(userId, request);
        });
    }

    /**
     * 执行购票核心逻辑（在分布式锁内执行）
     * <p>
     * 此方法在分布式锁保护下执行，保证同一用户同一节目不会并发处理
     */
    @Transactional(rollbackFor = Exception.class)
    public PurchaseResult doPurchase(Long userId, PurchaseRequest request) {
        // ========== 4. Redis Lua 原子扣减库存 ==========
        // 这是最关键的一步——在 Redis 中通过 Lua 脚本原子性地扣减库存
        // 高并发场景下，DB 的行锁会成为瓶颈，所以用 Redis 内存扣减
        String stockKey = Constants.REDIS_STOCK + request.getShowId() + ":" + request.getTicketLevelId();
        Long deductResult = luaScripts.deductStock(redisTemplate, stockKey, request.getQuantity());

        if (deductResult == null || deductResult == -2) {
            // 库存 key 不存在，可能是缓存未初始化或已过期
            // 此时需要查 DB 确认库存状态
            log.error("库存 key 不存在，尝试从 DB 加载: stockKey={}", stockKey);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "库存数据未初始化，请稍后重试");
        }

        if (deductResult == -1) {
            // 库存不足，已售罄
            // 这是抢票场景下最常见的结果——大部分请求都会走到这里
            log.info("库存不足，已售罄: showId={}, levelId={}, userId={}",
                    request.getShowId(), request.getTicketLevelId(), userId);
            return PurchaseResult.soldOut();
        }

        // ========== 5. 生成订单号 ==========
        // 使用 UUID（生产环境建议用雪花算法，保证全局唯一 + 趋势递增）
        String orderNo = generateOrderNo();
        log.info("Redis 扣库存成功: stockKey={}, deductQty={}, remaining={}, orderNo={}",
                stockKey, request.getQuantity(), deductResult, orderNo);

        // ========== 6. 写入本地消息表 ==========
        // 在同一个 DB 事务中写入 PurchaseMessage
        // 即使后续 Kafka 发送失败，这条记录也已经在 DB 中，补偿任务可以重试
        PurchaseMessage message = PurchaseMessage.builder()
                .orderNo(orderNo)
                .showId(request.getShowId())
                .sessionId(request.getSessionId())
                .ticketLevelId(request.getTicketLevelId())
                .userId(userId)
                .quantity(request.getQuantity())
                .msgStatus(Constants.MSG_PENDING)
                .retryCount(0)
                .maxRetry(Constants.MAX_RETRY_COUNT)
                .nextRetryTime(LocalDateTime.now().plusSeconds(FIRST_RETRY_DELAY_SECONDS))
                .build();
        purchaseMessageMapper.insert(message);
        log.info("本地消息表写入成功: orderNo={}, messageId={}", orderNo, message.getId());

        // ========== 7. 异步发送 Kafka 消息 ==========
        // 发送 OrderCreateEvent 到 Kafka，订单服务消费后创建订单
        // 注意：这里使用异步发送，不阻塞当前请求
        OrderCreateEvent event = OrderCreateEvent.builder()
                .orderNo(orderNo)
                .showId(request.getShowId())
                .sessionId(request.getSessionId())
                .ticketLevelId(request.getTicketLevelId())
                .userId(userId)
                .quantity(request.getQuantity())
                .createTime(LocalDateTime.now())
                .build();

        kafkaProducerHelper.send(
                Constants.TOPIC_ORDER_CREATE,
                orderNo,  // key = orderNo，保证同一订单路由到同一分区
                event,
                // 成功回调：更新本地消息状态为 SUCCESS
                result -> {
                    purchaseMessageMapper.updateStatus(message.getId(), Constants.MSG_SUCCESS);
                    log.info("Kafka 发送成功，更新消息状态: orderNo={}, partition={}, offset={}",
                            orderNo,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                },
                // 失败回调：记录日志，补偿任务会重试
                ex -> {
                    log.error("Kafka 发送失败，等待补偿任务重试: orderNo={}, error={}",
                            orderNo, ex.getMessage());
                    // 不更新状态，保持 PENDING，补偿任务会扫描并重试
                }
        );

        // ========== 8. 返回处理中结果 ==========
        return PurchaseResult.processing(orderNo);
    }

    @Override
    public void rollbackStock(Long showId, Long ticketLevelId, Integer quantity) {
        // 查询 DB 中的库存记录，获取 totalStock 作为回滚上限
        TicketStock stock = ticketStockMapper.selectByShowAndLevel(showId, ticketLevelId);
        if (stock == null) {
            log.error("回滚库存失败，库存记录不存在: showId={}, levelId={}", showId, ticketLevelId);
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "库存记录不存在");
        }

        // 执行 Redis Lua 回滚脚本（原子操作，带回滚上限保护）
        String stockKey = Constants.REDIS_STOCK + showId + ":" + ticketLevelId;
        Long result = luaScripts.restoreStock(redisTemplate, stockKey, quantity, stock.getTotalStock());

        log.info("库存回滚完成: showId={}, levelId={}, rollbackQty={}, currentStock={}, totalStock={}",
                showId, ticketLevelId, quantity, result, stock.getTotalStock());
    }

    /**
     * 生成订单号
     * <p>
     * 格式：时间戳 + 随机数（保证唯一性）
     * 生产环境建议使用雪花算法（Snowflake），保证全局唯一 + 趋势递增
     * <p>
     * 这里使用 Hutool 的 UUID 简化实现
     *
     * @return 订单号
     */
    private String generateOrderNo() {
        return UUID.fastUUID().toString(true);
    }
}
