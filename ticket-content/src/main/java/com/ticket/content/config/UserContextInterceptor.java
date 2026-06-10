package com.ticket.content.config;

import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.context.UserInfo;
import com.ticket.common.core.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户上下文拦截器
 * <p>
 * 从网关注入的 Header 中解析用户信息，存入 ThreadLocal
 * 请求结束后清除，防止内存泄漏
 */
@Slf4j
@Component
public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userIdStr = request.getHeader(Constants.HEADER_USER_ID);
        if (userIdStr != null && !"null".equals(userIdStr)) {
            UserInfo userInfo = UserInfo.builder()
                    .userId(Long.valueOf(userIdStr))
                    .username(request.getHeader(Constants.HEADER_USERNAME))
                    .phone(request.getHeader(Constants.HEADER_USER_PHONE))
                    .role(request.getHeader(Constants.HEADER_USER_ROLE))
                    .build();
            UserContextHolder.set(userInfo);
            log.debug("内容服务 - 解析用户上下文: userId={}, username={}", userInfo.getUserId(), userInfo.getUsername());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, Exception ex) {
        UserContextHolder.clear();
    }
}
