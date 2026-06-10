package com.ticket.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单明细表实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_order_detail")
public class OrderDetail extends BaseEntity {

    /** 订单ID */
    private Long orderId;

    /** 订单编号 */
    private String orderNo;

    /** 座位信息（如 A区3排5号） */
    private String seatInfo;

    /** 票码（唯一标识，用于验票） */
    private String ticketCode;

    /** 明细状态（0=待支付 1=已支付 2=已出票 3=已取消 4=已退款 5=超时关闭） */
    private Integer status;
}
