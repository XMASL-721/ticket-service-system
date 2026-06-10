package com.ticket.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表视图对象
 */
@Data
public class OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单编号 */
    private String orderNo;

    /** 节目名称 */
    private String showTitle;

    /** 场次名称 */
    private String sessionName;

    /** 票档名称 */
    private String ticketLevelName;

    /** 购买数量 */
    private Integer quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 订单状态码 */
    private Integer status;

    /** 订单状态描述 */
    private String statusDesc;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 订单过期时间 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
