package com.ticket.common.core.exception;

import com.ticket.common.core.enums.ErrorCode;
import lombok.Getter;

/**
 * 权限异常 - 无访问权限
 */
@Getter
public class ForbiddenException extends RuntimeException {

    private final int code;

    public ForbiddenException() {
        super(ErrorCode.FORBIDDEN.getMessage());
        this.code = ErrorCode.FORBIDDEN.getCode();
    }

    public ForbiddenException(String message) {
        super(message);
        this.code = ErrorCode.FORBIDDEN.getCode();
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
