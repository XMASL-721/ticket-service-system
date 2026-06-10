package com.ticket.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_order")
public class Order extends BaseEntity {

    /** 订单编号（雪花算法生成） */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 节目ID */
    private Long showId;

    /** 场次ID */
    private Long sessionId;

    /** 票档ID */
    private Long ticketLevelId;

    /** 购买数量 */
    private Integer quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 订单状态（0=待支付 1=已支付 2=已出票 3=已取消 4=已退款 5=超时关闭） */
    private Integer status;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 订单过期时间（超时未支付自动关闭） */
    private LocalDateTime expireTime;
}
