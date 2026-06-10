package com.ticket.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付单表实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_pay_order")
public class PayOrder extends BaseEntity {

    /** 支付单号 */
    private String payOrderNo;

    /** 关联订单编号 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 支付金额 */
    private BigDecimal payAmount;

    /** 支付渠道（如 WECHAT/ALIPAY） */
    private String payChannel;

    /** 支付状态（0=待支付 1=支付成功 2=支付失败 3=已退款） */
    private Integer payStatus;

    /** 支付成功时间 */
    private LocalDateTime payTime;

    /** 回调时间 */
    private LocalDateTime callbackTime;
}
