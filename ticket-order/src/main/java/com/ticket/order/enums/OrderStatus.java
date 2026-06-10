package com.ticket.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态枚举
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    /** 待支付 */
    PENDING(0, "待支付"),
    /** 已支付 */
    PAID(1, "已支付"),
    /** 已出票 */
    ISSUED(2, "已出票"),
    /** 已取消 */
    CANCELLED(3, "已取消"),
    /** 已退款 */
    REFUNDED(4, "已退款"),
    /** 超时关闭 */
    TIMEOUT(5, "超时关闭"),
    ;

    /** 状态码 */
    private final int code;

    /** 状态描述 */
    private final String desc;

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 对应枚举值，未匹配返回null
     */
    public static OrderStatus fromCode(int code) {
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
