package com.ticket.user.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;

/**
 * 更新用户信息 DTO
 * <p>
 * 所有字段均为可选，只更新传入的非空字段
 */
@Data
public class UpdateUserDTO {

    /** 头像URL */
    private String avatar;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    private String email;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
