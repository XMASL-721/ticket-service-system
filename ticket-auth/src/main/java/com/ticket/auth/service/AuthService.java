package com.ticket.auth.service;

import com.ticket.auth.dto.LoginDTO;
import com.ticket.auth.dto.RegisterDTO;
import com.ticket.auth.vo.LoginVO;
import com.ticket.auth.vo.UserVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param dto 登录参数
     * @return Token + 用户信息
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     *
     * @param dto 注册参数
     * @return 注册成功的用户信息
     */
    UserVO register(RegisterDTO dto);

    /**
     * 刷新Token
     *
     * @param oldToken 旧Token
     * @return 新Token信息
     */
    LoginVO refreshToken(String oldToken);

    /**
     * 退出登录
     *
     * @param userId 用户ID
     */
    void logout(Long userId);
}
