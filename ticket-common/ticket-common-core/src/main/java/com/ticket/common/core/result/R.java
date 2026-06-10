package com.ticket.common.core.result;

import com.ticket.common.core.enums.ErrorCode;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一API响应结果封装
 * <p>
 * 所有接口统一返回此对象，前端根据 code 判断成功/失败
 * code = 10000 表示成功，其他均为失败
 *
 * @param <T> 响应数据类型
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 时间戳 */
    private long timestamp;

    public R() {
        this.timestamp = System.currentTimeMillis();
    }

    public R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // ======================== 成功 ========================

    public static <T> R<T> ok() {
        return new R<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    public static <T> R<T> ok(T data, String message) {
        return new R<>(ErrorCode.SUCCESS.getCode(), message, data);
    }

    // ======================== 失败 ========================

    public static <T> R<T> fail() {
        return new R<>(ErrorCode.SYSTEM_ERROR.getCode(), ErrorCode.SYSTEM_ERROR.getMessage(), null);
    }

    public static <T> R<T> fail(String message) {
        return new R<>(ErrorCode.SYSTEM_ERROR.getCode(), message, null);
    }

    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null);
    }

    public static <T> R<T> fail(ErrorCode errorCode) {
        return new R<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> R<T> fail(ErrorCode errorCode, String message) {
        return new R<>(errorCode.getCode(), message, null);
    }

    // ======================== 判断 ========================

    /** 是否成功 */
    public boolean isSuccess() {
        return this.code == ErrorCode.SUCCESS.getCode();
    }

    /** 是否失败 */
    public boolean isFail() {
        return !isSuccess();
    }

    /** 失败时抛出异常（方便链式调用） */
    public T getOrThrow() {
        if (isFail()) {
            throw new com.ticket.common.core.exception.BusinessException(this.code, this.message);
        }
        return this.data;
    }
}
