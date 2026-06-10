package com.ticket.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 全局鉴权过滤器
 * <p>
 * 1. 白名单路径直接放行（登录/注册/验证码等）
 * 2. 其他路径必须携带有效 JWT Token
 * 3. 解析成功后将用户信息注入 Header 传递给下游服务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final ObjectMapper objectMapper;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Value("${gateway.auth.secret:ticket-platform-jwt-secret-key}")
    private String jwtSecret;

    /** 白名单路径（不需要登录） */
    @Value("${gateway.auth.white-list:/api/auth/login,/api/auth/register,/api/auth/captcha,/api/auth/refresh,/doc.html,/swagger-resources/**,/v2/api-docs/**,/webjars/**,/actuator/**}")
    private List<String> whiteList;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. 白名单放行
        if (isWhiteListed(path)) {
            return chain.filter(exchange);
        }

        // 2. 获取 Token
        String token = extractToken(request);
        if (token == null) {
            return unauthorizedResponse(exchange, "缺少登录凭证");
        }

        // 3. 解析 JWT
        try {
            Claims claims = parseJwt(token);

            // 4. 将用户信息注入 Header，传递给下游服务
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", String.valueOf(claims.get("userId", Long.class)))
                    .header("X-Username", String.valueOf(claims.get("username", String.class)))
                    .header("X-User-Phone", String.valueOf(claims.get("phone", String.class)))
                    .header("X-User-Role", String.valueOf(claims.get("role", String.class)))
                    .header("X-From-Gateway", "true")
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (ExpiredJwtException e) {
            return unauthorizedResponse(exchange, "登录已过期，请重新登录");
        } catch (Exception e) {
            log.error("JWT解析失败: {}", e.getMessage());
            return unauthorizedResponse(exchange, "登录凭证无效");
        }
    }

    @Override
    public int getOrder() {
        // 优先级较高，在其他过滤器之前执行
        return -100;
    }

    // ==================== 私有方法 ====================

    private boolean isWhiteListed(String path) {
        return whiteList.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, path));
    }

    private String extractToken(ServerHttpRequest request) {
        // 优先从 Authorization Header 获取
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        // 兜底从 Query 参数获取（WebSocket等场景）
        return request.getQueryParams().getFirst("token");
    }

    private Claims parseJwt(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 构建 401 未授权响应（返回JSON格式）
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 10006);
        result.put("message", message);
        result.put("data", null);
        result.put("timestamp", System.currentTimeMillis());

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            bytes = ("{\"code\":10006,\"message\":\"" + message + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
