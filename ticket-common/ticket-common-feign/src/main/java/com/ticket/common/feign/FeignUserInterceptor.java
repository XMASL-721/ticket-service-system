package com.ticket.common.feign;

import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.context.UserInfo;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 请求拦截器 - 自动透传用户信息到下游服务
 * <p>
 * 服务A通过Feign调用服务B时，当前用户的ID/用户名等信息
 * 会自动通过Header传递给服务B，保证整条调用链的用户上下文不丢失
 */
@Slf4j
@Configuration
public class FeignUserInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        UserInfo user = UserContextHolder.getUser();
        if (user != null) {
            template.header("X-User-Id", String.valueOf(user.getUserId()));
            template.header("X-Username", user.getUsername());
            template.header("X-User-Phone", user.getPhone());
            template.header("X-User-Role", user.getRole());
        }
        // 标记为内部调用
        template.header("X-From-Gateway", "feign");
    }
}
