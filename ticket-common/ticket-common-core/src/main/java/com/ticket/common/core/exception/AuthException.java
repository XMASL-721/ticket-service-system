package com.ticket.common.core.exception;

import com.ticket.common.core.enums.ErrorCode;
import lombok.Getter;

/**
 * 认证异常 - 未登录 / Token过期 / Token无效
 */
@Getter
public class AuthException extends RuntimeException {

    private final int code;

    public AuthException() {
        super(ErrorCode.UNAUTHORIZED.getMessage());
        this.code = ErrorCode.UNAUTHORIZED.getCode();
    }

    public AuthException(String message) {
        super(message);
        this.code = ErrorCode.UNAUTHORIZED.getCode();
    }

    public AuthException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
