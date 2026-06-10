package com.ticket.purchase.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 购票结果 VO
 * <p>
 * 购票服务的统一返回结果，前端根据 status 判断后续流程：
 * - PROCESSING：购票请求已受理，订单正在异步创建中，前端轮询订单状态
 * - SOLD_OUT  ：票已售罄，前端提示用户并引导选择其他场次/票档
 * - FAILED    ：购票失败（系统错误/限流等），前端提示用户稍后重试
 * <p>
 * 使用静态工厂方法创建，语义清晰：
 * PurchaseResult.processing(orderNo)
 * PurchaseResult.soldOut()
 * PurchaseResult.failed("系统繁忙")
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     * <p>
     * status=PROCESSING 时有值，前端凭此轮询订单详情接口
     * status=SOLD_OUT/FAILED 时为 null
     */
    private String orderNo;

    /**
     * 购票状态
     * <p>
     * PROCESSING - 处理中（Redis 已扣库存，Kafka 消息已投递，等待订单服务创建订单）
     * SOLD_OUT   - 已售罄（Redis Lua 脚本返回库存不足）
     * FAILED     - 失败（系统异常、限流、参数错误等）
     */
    private String status;

    /** 提示信息（展示给用户） */
    private String message;

    // ==================== 静态工厂方法 ====================

    /**
     * 购票处理中（最常见结果）
     * <p>
     * Redis 库存已扣减，Kafka 消息已发送，订单服务异步创建订单
     * 前端应跳转到"购票结果页"并轮询订单状态
     *
     * @param orderNo 订单号
     * @return 处理中的购票结果
     */
    public static PurchaseResult processing(String orderNo) {
        return PurchaseResult.builder()
                .orderNo(orderNo)
                .status("PROCESSING")
                .message("购票请求已受理，正在为您创建订单")
                .build();
    }

    /**
     * 票已售罄
     * <p>
     * Redis Lua 脚本返回 -1（库存不足），快速失败，不进入后续流程
     * 这是抢票场景下最常见的结果——大部分请求都会走到这里
     *
     * @return 售罄的购票结果
     */
    public static PurchaseResult soldOut() {
        return PurchaseResult.builder()
                .status("SOLD_OUT")
                .message("很遗憾，票已售罄，请尝试其他场次或票档")
                .build();
    }

    /**
     * 购票失败
     * <p>
     * 系统异常、限流、参数错误等情况，前端展示 message 给用户
     *
     * @param msg 失败原因
     * @return 失败的购票结果
     */
    public static PurchaseResult failed(String msg) {
        return PurchaseResult.builder()
                .status("FAILED")
                .message(msg)
                .build();
    }
}
