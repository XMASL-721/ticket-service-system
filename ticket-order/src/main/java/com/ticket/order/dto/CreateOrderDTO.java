package com.ticket.order.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 创建订单请求参数
 */
@Data
public class CreateOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 节目ID */
    @NotNull(message = "节目ID不能为空")
    private Long showId;

    /** 场次ID */
    @NotNull(message = "场次ID不能为空")
    private Long sessionId;

    /** 票档ID */
    @NotNull(message = "票档ID不能为空")
    private Long ticketLevelId;

    /** 购买数量（最少1张） */
    @NotNull(message = "购买数量不能为空")
    @Min(value = 1, message = "购买数量最少为1")
    private Integer quantity;
}
