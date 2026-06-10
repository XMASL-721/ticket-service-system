package com.ticket.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局错误码枚举
 * <p>
 * 编码规范：
 * 10000          - 成功
 * 10001 ~ 19999  - 通用错误（参数/系统/限流等）
 * 20001 ~ 29999  - 用户服务
 * 30001 ~ 39999  - 内容服务（主页/分类/节目）
 * 40001 ~ 49999  - 订单服务
 * 50001 ~ 59999  - 购票服务
 * 60001 ~ 69999  - 支付服务
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ==================== 成功 ====================
    SUCCESS(10000, "操作成功"),

    // ==================== 通用错误 10xxx ====================
    PARAM_ERROR(10001, "参数错误"),
    SYSTEM_ERROR(10002, "系统内部错误，请稍后重试"),
    DATA_NOT_FOUND(10003, "数据不存在"),
    DATA_ALREADY_EXISTS(10004, "数据已存在"),
    RATE_LIMIT(10005, "访问过于频繁，请稍后重试"),
    UNAUTHORIZED(10006, "未登录或登录已过期"),
    FORBIDDEN(10007, "无权限访问"),
    ILLEGAL_STATE(10008, "状态异常，操作不允许"),
    REMOTE_SERVICE_ERROR(10009, "远程服务调用失败"),
    IDEMPOTENT_ERROR(10010, "请勿重复提交"),

    // ==================== 用户服务 20xxx ====================
    USER_NOT_FOUND(20001, "用户不存在"),
    USER_ALREADY_EXISTS(20002, "用户已存在"),
    PASSWORD_ERROR(20003, "密码错误"),
    CAPTCHA_ERROR(20004, "验证码错误"),
    PHONE_ALREADY_BOUND(20005, "手机号已被绑定"),
    TOKEN_EXPIRED(20006, "登录凭证已过期"),
    TOKEN_INVALID(20007, "登录凭证无效"),
    ACCOUNT_DISABLED(20008, "账号已被禁用"),

    // ==================== 内容服务 30xxx ====================
    CATEGORY_NOT_FOUND(30001, "分类不存在"),
    SHOW_NOT_FOUND(30002, "节目不存在"),
    SHOW_NOT_ON_SALE(30003, "节目尚未开售"),
    SESSION_NOT_FOUND(30004, "场次不存在"),
    SESSION_EXPIRED(30005, "场次已过期"),

    // ==================== 订单服务 40xxx ====================
    ORDER_NOT_FOUND(40001, "订单不存在"),
    ORDER_STATUS_ERROR(40002, "订单状态异常，无法执行此操作"),
    ORDER_ALREADY_CANCELLED(40003, "订单已取消"),
    ORDER_ALREADY_PAID(40004, "订单已支付，请勿重复操作"),
    ORDER_TIMEOUT(40005, "订单已超时，请重新下单"),

    // ==================== 购票服务 50xxx ====================
    TICKET_SOLD_OUT(50001, "票已售罄"),
    TICKET_LIMIT_EXCEEDED(50002, "超过限购数量"),
    PURCHASE_BUSY(50003, "购票人数过多，请稍后重试"),
    STOCK_DEDUCT_FAIL(50004, "库存扣减失败"),
    DUPLICATE_PURCHASE(50005, "请勿重复购票"),

    // ==================== 支付服务 60xxx ====================
    PAY_ORDER_NOT_FOUND(60001, "支付单不存在"),
    PAY_ALREADY_SUCCESS(60002, "已支付成功，请勿重复操作"),
    PAY_AMOUNT_MISMATCH(60003, "支付金额不匹配"),
    PAY_CHANNEL_ERROR(60004, "支付渠道异常"),
    ;

    private final int code;
    private final String message;
}
