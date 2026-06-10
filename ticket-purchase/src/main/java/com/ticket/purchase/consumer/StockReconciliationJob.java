package com.ticket.purchase.consumer;

import com.ticket.common.core.constant.Constants;
import com.ticket.common.kafka.KafkaProducerHelper;
import com.ticket.purchase.entity.PurchaseMessage;
import com.ticket.purchase.entity.TicketStock;
import com.ticket.purchase.event.OrderCreateEvent;
import com.ticket.purchase.lua.LuaScripts;
import com.ticket.purchase.mapper.PurchaseMessageMapper;
import com.ticket.purchase.mapper.TicketStockMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存对账与消息补偿定时任务
 * <p>
 * ======================================================================
 * 第三层保障：定时任务补偿重试
 * ======================================================================
 * 本组件包含两个定时任务：
 * <p>
 * 1. retryPendingMessages（每30秒执行）
 *    - 扫描本地消息表中 PENDING 状态的记录
 *    - 重新发送 Kafka 消息（指数退避策略）
 *    - 超过最大重试次数后回滚 Redis 库存并标记 FAILED
 * <p>
 * 2. reconcileStock（每5分钟执行）
 *    - 比对 Redis 库存与 DB 库存
 *    - 如果 Redis 比 DB 少（且无 PENDING 消息），修复 Redis
 *    - 防止因异常导致 Redis 库存与 DB 不一致
 * <p>
 * ======================================================================
 * 为什么需要定时对账？
 * ======================================================================
 * 分布式系统中，Redis 和 DB 是两个独立的存储，以下场景可能导致不一致：
 * <p>
 * 场景1：Redis 扣库存成功，但 DB 事务提交失败（网络抖动、DB 超时）
 *   -> Redis 库存 < DB 库存（Redis 多扣了）
 *   -> 对账任务发现后修复 Redis
 * <p>
 * 场景2：Kafka 消息发送成功，但本地消息表状态更新失败
 *   -> 消息被重复发送（Kafka 幂等消费端需要去重）
 *   -> 不影响库存一致性
 * <p>
 * 场景3：Redis 节点宕机，库存 key 丢失
 *   -> Redis 库存 key 不存在
 *   -> 需要从 DB 重新加载库存到 Redis
 * <p>
 * 对账任务就是"最后一道防线"，兜底修复所有异常情况
 * ======================================================================
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockReconciliationJob {

    private final PurchaseMessageMapper purchaseMessageMapper;
    private final TicketStockMapper ticketStockMapper;
    private final KafkaProducerHelper kafkaProducerHelper;
    private final LuaScripts luaScripts;
    private final RedisTemplate<String, Object> redisTemplate;

    /** 单次重试处理的最大消息数量 */
    private static final int RETRY_BATCH_SIZE = 100;

    /** 指数退避基数（秒） */
    private static final int BACKOFF_BASE_SECONDS = 30;

    // ======================================================================
    // 任务一：补偿重试 PENDING 消息
    // ======================================================================

    /**
     * 重试待发送的本地消息
     * <p>
     * 每 30 秒执行一次，扫描 PENDING 状态的消息：
     * 1. 查询条件：msg_status='PENDING' AND next_retry_time < NOW()
     *    AND retry_count < max_retry
     * 2. 对每条消息重新发送 Kafka
     * 3. 发送成功 -> 更新状态为 SUCCESS
     * 4. 发送失败 -> retry_count + 1，next_retry_time 指数退避
     * 5. 超过最大重试次数 -> 回滚 Redis 库存，标记 FAILED
     * <p>
     * 指数退避策略：
     * 第1次：30s 后重试
     * 第2次：60s 后重试
     * 第3次：120s 后重试
     * 第4次：240s 后重试
     * 第5次：480s 后重试（如果仍失败则回滚库存）
     * <p>
     * 为什么用指数退避而不是固定间隔？
     * - Kafka 短暂不可用时，固定间隔重试会持续给 Kafka 施压
     * - 指数退避让重试间隔逐渐增大，给下游系统恢复时间
     */
    @Scheduled(fixedRate = 30000)
    public void retryPendingMessages() {
        LocalDateTime now = LocalDateTime.now();
        List<PurchaseMessage> pendingMessages = purchaseMessageMapper.selectPendingMessages(now, RETRY_BATCH_SIZE);

        if (pendingMessages == null || pendingMessages.isEmpty()) {
            return;
        }

        log.info("补偿任务启动: 发现 {} 条待重试消息", pendingMessages.size());

        for (PurchaseMessage msg : pendingMessages) {
            try {
                retrySingleMessage(msg);
            } catch (Exception e) {
                // 单条消息处理失败不影响其他消息
                log.error("补偿任务处理消息异常: messageId={}, orderNo={}", msg.getId(), msg.getOrderNo(), e);
                handleRetryFailure(msg);
            }
        }

        log.info("补偿任务完成: 处理 {} 条消息", pendingMessages.size());
    }

    /**
     * 重试单条消息
     * <p>
     * 重新构建 OrderCreateEvent 并发送到 Kafka
     * 成功则更新状态，失败则更新重试信息
     */
    private void retrySingleMessage(PurchaseMessage msg) {
        log.info("重试发送 Kafka 消息: orderNo={}, retryCount={}/{}", msg.getOrderNo(), msg.getRetryCount(), msg.getMaxRetry());

        // 构建 Kafka 事件
        OrderCreateEvent event = OrderCreateEvent.builder()
                .orderNo(msg.getOrderNo())
                .showId(msg.getShowId())
                .sessionId(msg.getSessionId())
                .ticketLevelId(msg.getTicketLevelId())
                .userId(msg.getUserId())
                .quantity(msg.getQuantity())
                .createTime(msg.getCreateTime())
                .build();

        // 同步发送（补偿任务要求确认结果，使用同步方式）
        try {
            kafkaProducerHelper.sendSync(Constants.TOPIC_ORDER_CREATE, event);
            // 发送成功，更新状态为 SUCCESS
            purchaseMessageMapper.updateStatus(msg.getId(), Constants.MSG_SUCCESS);
            log.info("补偿发送成功: orderNo={}", msg.getOrderNo());
        } catch (Exception e) {
            log.error("补偿发送失败: orderNo={}, retryCount={}", msg.getOrderNo(), msg.getRetryCount(), e);
            handleRetryFailure(msg);
        }
    }

    /**
     * 处理重试失败
     * <p>
     * 如果未超过最大重试次数：更新 retry_count 和 next_retry_time（指数退避）
     * 如果超过最大重试次数：回滚 Redis 库存，标记消息为 FAILED
     */
    private void handleRetryFailure(PurchaseMessage msg) {
        int newRetryCount = msg.getRetryCount() + 1;

        if (newRetryCount >= msg.getMaxRetry()) {
            // 超过最大重试次数，放弃重试，回滚 Redis 库存
            log.error("消息超过最大重试次数，回滚库存: orderNo={}, showId={}, levelId={}, qty={}",
                    msg.getOrderNo(), msg.getShowId(), msg.getTicketLevelId(), msg.getQuantity());

            // 回滚 Redis 库存
            try {
                rollbackRedisStock(msg);
            } catch (Exception e) {
                // 回滚也失败了，记录告警日志，需要人工介入
                log.error("回滚 Redis 库存失败！需要人工介入: orderNo={}, error={}",
                        msg.getOrderNo(), e.getMessage(), e);
            }

            // 标记消息为 FAILED
            purchaseMessageMapper.updateStatus(msg.getId(), Constants.MSG_FAILED);
        } else {
            // 未超过最大重试次数，更新重试信息（指数退避）
            // 退避时间 = 30s * 2^retryCount
            long backoffSeconds = (long) (BACKOFF_BASE_SECONDS * Math.pow(2, newRetryCount));
            LocalDateTime nextRetryTime = LocalDateTime.now().plusSeconds(backoffSeconds);

            purchaseMessageMapper.updateRetryInfo(msg.getId(), newRetryCount, nextRetryTime);
            log.info("更新重试信息: orderNo={}, retryCount={}, nextRetryTime={} ({}s后)",
                    msg.getOrderNo(), newRetryCount, nextRetryTime, backoffSeconds);
        }
    }

    /**
     * 回滚 Redis 库存
     * <p>
     * 当消息最终发送失败时，将之前扣减的 Redis 库存加回
     * 使用 restore_stock.lua 脚本，保证原子性和上限保护
     */
    private void rollbackRedisStock(PurchaseMessage msg) {
        // 查询 DB 获取 totalStock 作为回滚上限
        TicketStock stock = ticketStockMapper.selectByShowAndLevel(msg.getShowId(), msg.getTicketLevelId());
        if (stock == null) {
            log.error("回滚库存时找不到库存记录: showId={}, levelId={}",
                    msg.getShowId(), msg.getTicketLevelId());
            return;
        }

        String stockKey = Constants.REDIS_STOCK + msg.getShowId() + ":" + msg.getTicketLevelId();
        Long result = luaScripts.restoreStock(redisTemplate, stockKey, msg.getQuantity(), stock.getTotalStock());
        log.info("补偿回滚 Redis 库存完成: orderNo={}, stockKey={}, restoreQty={}, currentStock={}",
                msg.getOrderNo(), stockKey, msg.getQuantity(), result);
    }

    // ======================================================================
    // 任务二：Redis vs DB 库存对账
    // ======================================================================

    /**
     * 库存对账任务
     * <p>
     * 每 5 分钟执行一次，比对 Redis 库存与 DB 库存：
     * 1. 遍历所有活跃的库存记录（DB 中 remainingStock > 0 或 lockedStock > 0）
     * 2. 获取 Redis 中对应的库存值
     * 3. 统计该 showId+levelId 下 PENDING 消息的数量（在途消息）
     * 4. 计算差异并修复：
     *    - Redis 库存 > DB 库存：以 DB 为准，下调 Redis（防止超卖）
     *    - Redis 库存 < DB 库存：
     *      a. 如果有 PENDING 消息，说明是"在途扣减"，暂不修复
     *      b. 如果没有 PENDING 消息，说明有漏扣，以 DB 为准上调 Redis
     * <p>
     * 为什么不在 Redis 和 DB 不一致时立即修复？
     * - 因为有"在途"操作：Redis 已扣减但 Kafka 消息尚未被消费
     * - 此时 DB 库存还没更新（订单服务还没处理），Redis 少是正常的
     * - 必须等所有 PENDING 消息都处理完后才能判断是否真的不一致
     */
    @Scheduled(fixedRate = 300000)
    public void reconcileStock() {
        log.info("库存对账任务启动...");

        // 查询所有有库存的记录（remainingStock > 0 或 lockedStock > 0）
        // 这里简化实现：查询所有库存记录
        // 生产环境应该只查询"活跃"的节目（即将开演或正在售票的）
        // 避免对已结束演出的节目做无意义的对账
        // 注：这里使用 MyBatis-Plus 的 LambdaQueryWrapper 查询
        List<TicketStock> allStocks = getAllActiveStocks();

        if (allStocks == null || allStocks.isEmpty()) {
            log.info("库存对账: 无活跃库存记录");
            return;
        }

        int fixedCount = 0;
        for (TicketStock stock : allStocks) {
            try {
                boolean fixed = reconcileSingleStock(stock);
                if (fixed) {
                    fixedCount++;
                }
            } catch (Exception e) {
                log.error("对账异常: showId={}, levelId={}", stock.getShowId(), stock.getTicketLevelId(), e);
            }
        }

        log.info("库存对账完成: 检查 {} 条记录, 修复 {} 条", allStocks.size(), fixedCount);
    }

    /**
     * 对账单条库存记录
     *
     * @return true=进行了修复, false=无需修复
     */
    private boolean reconcileSingleStock(TicketStock stock) {
        String stockKey = Constants.REDIS_STOCK + stock.getShowId() + ":" + stock.getTicketLevelId();

        // 获取 Redis 库存值
        Object redisValue = redisTemplate.opsForValue().get(stockKey);
        if (redisValue == null) {
            // Redis 中不存在，从 DB 重新加载
            log.warn("对账发现 Redis 库存 key 不存在，重新加载: stockKey={}, dbRemaining={}",
                    stockKey, stock.getRemainingStock());
            redisTemplate.opsForValue().set(stockKey, stock.getRemainingStock());
            return true;
        }

        long redisStock = Long.parseLong(redisValue.toString());
        int dbRemaining = stock.getRemainingStock();

        // 计算在途消息数量（PENDING 状态的消息代表已扣 Redis 但尚未更新 DB 的操作）
        int pendingCount = purchaseMessageMapper.countPendingByShow(stock.getShowId(), stock.getTicketLevelId());

        if (redisStock == dbRemaining) {
            // 一致，无需修复
            return false;
        }

        if (redisStock > dbRemaining) {
            // Redis 库存 > DB 库存，说明 Redis 多扣了或者 DB 少扣了
            // 这种情况有超卖风险，必须以 DB 为准修复 Redis
            log.warn("对账发现 Redis 库存偏高（超卖风险）: stockKey={}, redis={}, db={}, 修复Redis",
                    stockKey, redisStock, dbRemaining);
            redisTemplate.opsForValue().set(stockKey, dbRemaining);
            return true;
        }

        // Redis 库存 < DB 库存
        // 可能原因：
        // 1. 有在途的 PENDING 消息（Redis 已扣但 DB 还没更新）—— 正常
        // 2. 有异常的 Redis 扣减没有对应的 DB 记录 —— 需要修复
        if (pendingCount > 0) {
            // 有在途消息，暂不修复，等消息处理完再判断
            log.info("对账: Redis 库存偏低但在途消息 {} 条，暂不修复: stockKey={}, redis={}, db={}",
                    pendingCount, stockKey, redisStock, dbRemaining);
            return false;
        }

        // 没有在途消息，说明确实不一致，修复 Redis
        long diff = dbRemaining - redisStock;
        log.warn("对账发现 Redis 库存偏低（无在途消息）: stockKey={}, redis={}, db={}, diff={}, 修复Redis",
                stockKey, redisStock, dbRemaining, diff);
        redisTemplate.opsForValue().set(stockKey, dbRemaining);
        return true;
    }

    /**
     * 获取所有活跃的库存记录
     * <p>
     * 生产环境应添加过滤条件：
     * - 只查询即将开演或正在售票的节目
     * - 排除已结束演出的节目
     * <p>
     * 这里使用 MyBatis-Plus 的 LambdaQueryWrapper 简化查询
     */
    private List<TicketStock> getAllActiveStocks() {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TicketStock> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        // 查询剩余库存 > 0 或 锁定库存 > 0 的记录
        wrapper.and(w -> w.gt(TicketStock::getRemainingStock, 0)
                .or()
                .gt(TicketStock::getLockedStock, 0));
        return ticketStockMapper.selectList(wrapper);
    }
}
