package com.ticket.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ticket.common.core.constant.Constants;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.redis.RedisUtil;
import com.ticket.user.dto.UpdateUserDTO;
import com.ticket.user.entity.User;
import com.ticket.user.mapper.UserMapper;
import com.ticket.user.service.UserService;
import com.ticket.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RedisUtil redisUtil;

    /**
     * 获取用户信息
     * <p>
     * 从数据库查询用户信息，对手机号进行脱敏处理后返回
     */
    @Override
    public UserVO getUserInfo(Long userId) {
        log.info("获取用户信息: userId={}", userId);
        User user = userMapper.selectByIdWithDetails(userId);
        if (user == null) {
            log.warn("用户不存在: userId={}", userId);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return toUserVO(user);
    }

    /**
     * 更新用户信息
     * <p>
     * 只更新 DTO 中非空的字段，更新后清除 Redis 缓存
     */
    @Override
    public void updateUserInfo(Long userId, UpdateUserDTO dto) {
        log.info("更新用户信息: userId={}, dto={}", userId, dto);

        // 校验用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 构建更新条件，只更新非空字段
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId);

        if (StrUtil.isNotBlank(dto.getAvatar())) {
            updateWrapper.set(User::getAvatar, dto.getAvatar());
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            updateWrapper.set(User::getEmail, dto.getEmail());
        }
        if (StrUtil.isNotBlank(dto.getRealName())) {
            updateWrapper.set(User::getRealName, dto.getRealName());
        }
        if (StrUtil.isNotBlank(dto.getPhone())) {
            updateWrapper.set(User::getPhone, dto.getPhone());
        }

        userMapper.update(null, updateWrapper);

        // 清除 Redis 用户缓存
        String cacheKey = Constants.REDIS_PREFIX + "user:" + userId;
        redisUtil.delete(cacheKey);
        log.info("用户信息更新成功，已清除缓存: userId={}", userId);
    }

    /**
     * 检查用户是否存在
     */
    @Override
    public boolean checkUserExists(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null;
    }

    /**
     * 实体转 VO，手机号脱敏处理
     *
     * @param user 用户实体
     * @return 用户视图对象
     */
    private UserVO toUserVO(User user) {
        return UserVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .phone(maskPhone(user.getPhone()))
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .realName(user.getRealName())
                .role(user.getRole())
                .createTime(user.getCreateTime())
                .build();
    }

    /**
     * 手机号脱敏：138****8888
     *
     * @param phone 原始手机号
     * @return 脱敏后的手机号
     */
    private String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
