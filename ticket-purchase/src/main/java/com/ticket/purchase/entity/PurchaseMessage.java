package com.ticket.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 本地消息表（Local Message Table）
 * <p>
 * 高并发购票的数据一致性核心保障——"本地消息表"模式：
 * <p>
 * 设计原理：
 * 1. 购票请求在 Redis Lua 扣减库存成功后，立即在 同一个数据库事务 中
 *    插入一条 PENDING 状态的消息记录（保证 DB 操作的原子性）
 * 2. 随后异步发送 Kafka 消息，成功则更新为 SUCCESS
 * 3. 若 Kafka 发送失败，定时任务扫描 PENDING 记录进行重试
 * 4. 超过最大重试次数后，回滚 Redis 库存并标记 FAILED
 * <p>
 * 为什么不直接用 Kafka 事务消息？
 * - Kafka 事务消息性能开销大，抢票场景下 QPS 可达数万
 * - 本地消息表 + 定时补偿 是更可靠的最终一致性方案
 * - DB 写入（insert message）是单次 insert，性能可控
 * <p>
 * 为什么不直接同步发 Kafka 再返回？
 * - Kafka 偶尔会有发送超时（broker 抖动），同步等待会影响用户体验
 * - 异步发送 + 本地消息表 实现"先响应，后处理"，用户无感知
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("purchase_message")
public class PurchaseMessage extends BaseEntity {

    /** 订单号（业务侧生成，作为 Kafka 消息的 key，保证同一订单路由到同一分区） */
    private String orderNo;

    /** 节目ID */
    private Long showId;

    /** 场次ID */
    private Long sessionId;

    /** 票档ID */
    private Long ticketLevelId;

    /** 购票用户ID */
    private Long userId;

    /** 购票数量 */
    private Integer quantity;

    /**
     * 消息状态
     * PENDING  - 待发送（已写入本地表，Kafka 尚未确认）
     * SUCCESS  - 发送成功（Kafka 已确认接收）
     * FAILED   - 发送失败（超过最大重试次数，已回滚库存）
     */
    private String msgStatus;

    /** 当前已重试次数（从0开始） */
    private Integer retryCount;

    /** 最大重试次数（默认5次，超过后回滚库存） */
    private Integer maxRetry;

    /**
     * 下次重试时间
     * <p>
     * 采用指数退避策略：
     * 第1次：now + 30s
     * 第2次：now + 60s
     * 第3次：now + 120s
     * 第4次：now + 240s
     * 第5次：now + 480s
     * 定时任务只扫描 next_retry_time < now() 的记录，避免过早重试
     */
    private LocalDateTime nextRetryTime;
}
