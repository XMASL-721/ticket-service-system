package com.ticket.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息视图对象
 * <p>
 * 返回给前端的用户信息，手机号已脱敏处理
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 手机号（脱敏，如 138****8888） */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 真实姓名 */
    private String realName;

    /** 用户角色（USER / ADMIN） */
    private String role;

    /** 注册时间 */
    private LocalDateTime createTime;
}
