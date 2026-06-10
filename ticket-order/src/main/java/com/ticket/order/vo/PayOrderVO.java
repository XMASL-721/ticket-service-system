package com.ticket.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付单视图对象
 */
@Data
public class PayOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 支付单号 */
    private String payOrderNo;

    /** 关联订单编号 */
    private String orderNo;

    /** 支付金额 */
    private BigDecimal payAmount;

    /** 支付渠道 */
    private String payChannel;

    /** 支付状态 */
    private Integer payStatus;

    /** 支付时间 */
    private LocalDateTime payTime;
}
