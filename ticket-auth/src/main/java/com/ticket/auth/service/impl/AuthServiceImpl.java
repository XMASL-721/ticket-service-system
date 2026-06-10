package com.ticket.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.ticket.auth.config.JwtConfig;
import com.ticket.auth.dto.LoginDTO;
import com.ticket.auth.dto.RegisterDTO;
import com.ticket.auth.entity.User;
import com.ticket.auth.mapper.UserMapper;
import com.ticket.auth.service.AuthService;
import com.ticket.auth.vo.LoginVO;
import com.ticket.auth.vo.UserVO;
import com.ticket.common.core.constant.Constants;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.redis.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtConfig jwtConfig;
    private final RedisUtil redisUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 查询用户
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 校验状态
        if (user.getStatus() == Constants.STATUS_DISABLE) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 3. 校验密码（BCrypt）
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        // 4. 生成 JWT Token
        String token = jwtConfig.generateToken(
                user.getId(), user.getUsername(), user.getPhone(), user.getRole()
        );

        // 5. Token 存入 Redis（用于主动踢下线 / Token刷新）
        String redisKey = Constants.REDIS_TOKEN + user.getId();
        redisUtil.set(redisKey, token, Constants.TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        return LoginVO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getExpiration())
                .user(toUserVO(user))
                .build();
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        // 1. 用户名唯一校验
        User existUser = userMapper.selectByUsername(dto.getUsername());
        if (existUser != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // 2. 手机号唯一校验
        User existPhone = userMapper.selectByPhone(dto.getPhone());
        if (existPhone != null) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_BOUND);
        }

        // 3. 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRole(Constants.ROLE_USER);
        user.setStatus(Constants.STATUS_ENABLE);
        userMapper.insert(user);

        log.info("用户注册成功: userId={}, username={}", user.getId(), user.getUsername());

        return toUserVO(user);
    }

    @Override
    public LoginVO refreshToken(String oldToken) {
        // 1. 解析旧Token
        if (jwtConfig.isTokenExpired(oldToken)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        io.jsonwebtoken.Claims claims = jwtConfig.parseToken(oldToken);
        Long userId = claims.get("userId", Long.class);
        String username = claims.get("username", String.class);
        String phone = claims.get("phone", String.class);
        String role = claims.get("role", String.class);

        // 2. 验证Redis中是否存在（判断是否已主动下线）
        String redisKey = Constants.REDIS_TOKEN + userId;
        String storedToken = redisUtil.get(redisKey);
        if (StrUtil.isBlank(storedToken)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "登录已失效，请重新登录");
        }

        // 3. 生成新Token
        String newToken = jwtConfig.generateToken(userId, username, phone, role);
        redisUtil.set(redisKey, newToken, Constants.TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        return LoginVO.builder()
                .accessToken(newToken)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getExpiration())
                .build();
    }

    @Override
    public void logout(Long userId) {
        // 删除Redis中的Token，使Token失效
        String redisKey = Constants.REDIS_TOKEN + userId;
        redisUtil.delete(redisKey);
        log.info("用户退出登录: userId={}", userId);
    }

    // ==================== 私有方法 ====================

    private UserVO toUserVO(User user) {
        return UserVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .phone(maskPhone(user.getPhone()))
                .avatar(user.getAvatar())
                .role(user.getRole())
                .build();
    }

    /** 手机号脱敏：138****5678 */
    private String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
