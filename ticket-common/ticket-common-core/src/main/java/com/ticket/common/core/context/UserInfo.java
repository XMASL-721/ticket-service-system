package com.ticket.common.core.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 当前登录用户信息
 * <p>
 * 网关解析 JWT 后将用户信息放入请求 Header，
 * 下游服务通过拦截器将 Header 信息解析为 UserInfo 存入 ThreadLocal
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 手机号 */
    private String phone;

    /** 用户角色（USER / ADMIN） */
    private String role;
}
