package com.ticket.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体
 * <p>
 * 对应表 ticket_user，存储用户基本信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_user")
public class User extends BaseEntity {

    /** 用户名（登录账号，唯一） */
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

    /** 身份证号 */
    private String idCard;

    /** 用户角色（USER / ADMIN） */
    private String role;

    /** 账号状态（1=启用，0=禁用） */
    private Integer status;
}
