package com.ticket.purchase.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 购票请求 DTO
 * <p>
 * 客户端发起购票时的入参，Controller 层接收后传入 Service 层
 * <p>
 * 设计说明：
 * 1. idempotentToken 是防重复提交令牌，由前端在用户点击"购票"前先从服务端获取
 *    每个令牌只能使用一次（Redis SETNX），防止用户快速双击或前端重复请求
 * 2. quantity 最小为 1，最大限购数量在 Service 层根据业务规则校验
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 节目ID（演唱会/话剧/体育赛事等） */
    @NotNull(message = "节目ID不能为空")
    private Long showId;

    /** 场次ID（同一节目可能有多个场次，如 2024-06-01 场 / 2024-06-02 场） */
    @NotNull(message = "场次ID不能为空")
    private Long sessionId;

    /** 票档ID（VIP / 一等座 / 二等座 / 站票等） */
    @NotNull(message = "票档ID不能为空")
    private Long ticketLevelId;

    /**
     * 购票数量
     * <p>
     * 必须 >= 1，上限由 Service 层根据限购规则校验
     * 单次请求最多购买 MAX_TICKETS_PER_USER 张（默认4张）
     */
    @NotNull(message = "购票数量不能为空")
    @Min(value = 1, message = "购票数量必须大于0")
    private Integer quantity;

    /**
     * 幂等令牌（防止重复提交）
     * <p>
     * 前端在用户点击"购票"按钮前，先调用接口获取一次性 token
     * 购票时携带此 token，服务端通过 Redis SETNX 验证唯一性
     * - 首次请求：SETNX 成功，正常处理
     * - 重复请求：SETNX 失败，返回 DUPLICATE_PURCHASE 错误
     * <p>
     * token 有效期 5 分钟，过期后需重新获取
     */
    private String idempotentToken;
}
