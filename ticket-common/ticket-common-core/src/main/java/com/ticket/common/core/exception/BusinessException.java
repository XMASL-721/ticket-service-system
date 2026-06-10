package com.ticket.common.core.exception;

import com.ticket.common.core.enums.ErrorCode;
import lombok.Getter;

/**
 * 业务异常 - 所有可预见的业务逻辑异常统一抛出此类
 * <p>
 * 使用示例：
 *   throw new BusinessException(ErrorCode.USER_NOT_FOUND);
 *   throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户ID=123不存在");
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /** 不打印堆栈（业务异常是预期内的，不需要堆栈） */
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
