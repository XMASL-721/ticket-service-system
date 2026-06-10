package com.ticket.purchase.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单创建事件（Kafka 消息体）
 * <p>
 * 购票服务在 Redis 扣库存成功后，通过 Kafka 异步发送此事件
 * 订单服务（ticket-order）消费此消息，执行：
 * 1. 创建订单记录（DB insert）
 * 2. 锁定库存（ticket_stock.locked_stock += quantity）
 * 3. 启动 15 分钟超时关闭定时任务
 * <p>
 * 序列化要求：
 * - 必须实现 Serializable（Kafka 序列化/反序列化需要）
 * - 所有字段使用包装类型（避免基本类型的默认值歧义）
 * - 时间使用 LocalDateTime（与 DB 字段类型一致，JSON 序列化友好）
 * <p>
 * 发送到 Topic：Constants.TOPIC_ORDER_CREATE ("ticket-order-create")
 * Key：orderNo（保证同一订单的所有事件路由到同一分区，顺序消费）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     * <p>
     * 由购票服务生成（雪花算法 / UUID），作为 Kafka 消息的 key
     * 订单服务收到后直接使用此订单号创建订单，保证两端一致
     */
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
     * 事件创建时间
     * <p>
     * 用于：
     * 1. 订单服务判断消息是否过期（如超过 5 分钟未消费则直接丢弃）
     * 2. 日志排查问题时的事件时间线
     */
    private LocalDateTime createTime;
}
