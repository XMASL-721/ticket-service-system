package com.ticket.common.core.context;

import com.ticket.common.core.exception.AuthException;

/**
 * 用户上下文（基于 ThreadLocal）
 * <p>
 * 每个请求线程独享，用于在 Controller/Service 层获取当前登录用户
 * <p>
 * ⚠️ 注意事项：
 * 1. 异步线程不会自动继承，需要用 get() 获取后手动传入子线程
 * 2. 请求结束必须在 Filter/Interceptor 中调用 clear()，防止内存泄漏
 * <p>
 * 使用示例：
 * <pre>
 * Long userId = UserContextHolder.getUserId();
 * UserInfo user = UserContextHolder.getUser();
 * </pre>
 */
public final class UserContextHolder {

    private static final ThreadLocal<UserInfo> USER_THREAD_LOCAL = new ThreadLocal<>();

    private UserContextHolder() {
    }

    /** 设置当前用户信息（拦截器中调用） */
    public static void set(UserInfo userInfo) {
        USER_THREAD_LOCAL.set(userInfo);
    }

    /** 获取当前用户信息（可能为null） */
    public static UserInfo getUser() {
        return USER_THREAD_LOCAL.get();
    }

    /** 获取当前用户ID（未登录返回null） */
    public static Long getUserId() {
        UserInfo user = getUser();
        return user != null ? user.getUserId() : null;
    }

    /** 获取当前用户ID（未登录抛异常，适合必须登录的接口） */
    public static Long requireUserId() {
        Long userId = getUserId();
        if (userId == null) {
            throw new AuthException();
        }
        return userId;
    }

    /** 判断是否已登录 */
    public static boolean isAuthenticated() {
        return getUser() != null;
    }

    /** 清除上下文（必须在请求结束时调用！） */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}
