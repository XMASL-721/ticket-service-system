package com.ticket.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户表实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_user")
public class User extends BaseEntity {

    /** 用户名 */
    private String username;

    /** 密码（BCrypt加密） */
    private String password;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 真实姓名 */
    private String realName;

    /** 身份证号（加密存储） */
    private String idCard;

    /** 角色（USER/ADMIN） */
    private String role;

    /** 状态（0=禁用 1=正常） */
    private Integer status;
}
