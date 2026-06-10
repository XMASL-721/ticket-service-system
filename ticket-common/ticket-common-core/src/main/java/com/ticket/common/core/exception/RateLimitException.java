package com.ticket.common.core.exception;

import com.ticket.common.core.enums.ErrorCode;
import lombok.Getter;

/**
 * 限流异常 - 请求过于频繁
 */
@Getter
public class RateLimitException extends RuntimeException {

    private final int code;

    public RateLimitException() {
        super(ErrorCode.RATE_LIMIT.getMessage());
        this.code = ErrorCode.RATE_LIMIT.getCode();
    }

    public RateLimitException(String message) {
        super(message);
        this.code = ErrorCode.RATE_LIMIT.getCode();
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
