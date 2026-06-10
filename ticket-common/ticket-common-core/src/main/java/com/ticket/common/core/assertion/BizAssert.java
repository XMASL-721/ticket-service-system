package com.ticket.common.core.assertion;

import cn.hutool.core.util.StrUtil;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;

import java.util.Collection;

/**
 * 业务断言工具类
 * <p>
 * 用一行代码替代 if + throw 的重复写法
 * <p>
 * 使用示例：
 * <pre>
 * BizAssert.notNull(user, ErrorCode.USER_NOT_FOUND);
 * BizAssert.isTrue(amount > 0, ErrorCode.PARAM_ERROR, "金额必须大于0");
 * </pre>
 */
public final class BizAssert {

    private BizAssert() {
    }

    /**
     * 断言条件为 true，否则抛出业务异常
     */
    public static void isTrue(boolean expression, ErrorCode errorCode) {
        if (!expression) {
            throw new BusinessException(errorCode);
        }
    }

    public static void isTrue(boolean expression, ErrorCode errorCode, String message) {
        if (!expression) {
            throw new BusinessException(errorCode, message);
        }
    }

    /**
     * 断言条件为 false，否则抛出业务异常
     */
    public static void isFalse(boolean expression, ErrorCode errorCode) {
        isTrue(!expression, errorCode);
    }

    /**
     * 断言对象不为 null
     */
    public static void notNull(Object obj, ErrorCode errorCode) {
        isTrue(obj != null, errorCode);
    }

    public static void notNull(Object obj, ErrorCode errorCode, String message) {
        isTrue(obj != null, errorCode, message);
    }

    /**
     * 断言字符串不为空
     */
    public static void notBlank(String str, ErrorCode errorCode) {
        isTrue(StrUtil.isNotBlank(str), errorCode);
    }

    public static void notBlank(String str, ErrorCode errorCode, String message) {
        isTrue(StrUtil.isNotBlank(str), errorCode, message);
    }

    /**
     * 断言集合不为空（非null且有元素）
     */
    public static void notEmpty(Collection<?> collection, ErrorCode errorCode) {
        isTrue(collection != null && !collection.isEmpty(), errorCode);
    }

    /**
     * 断言两个对象相等
     */
    public static void equals(Object a, Object b, ErrorCode errorCode) {
        isTrue(a == null ? b == null : a.equals(b), errorCode);
    }

    public static void equals(Object a, Object b, ErrorCode errorCode, String message) {
        isTrue(a == null ? b == null : a.equals(b), errorCode, message);
    }

    /**
     * 直接抛出业务异常（用于 switch/if-else 的兜底）
     */
    public static void fail(ErrorCode errorCode) {
        throw new BusinessException(errorCode);
    }

    public static void fail(ErrorCode errorCode, String message) {
        throw new BusinessException(errorCode, message);
    }
}
