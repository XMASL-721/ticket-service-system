package com.ticket.user.service;

import com.ticket.user.dto.UpdateUserDTO;
import com.ticket.user.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息视图（手机号脱敏）
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param dto    更新内容
     */
    void updateUserInfo(Long userId, UpdateUserDTO dto);

    /**
     * 检查用户是否存在（供其他微服务内部调用）
     *
     * @param userId 用户ID
     * @return true=存在
     */
    boolean checkUserExists(Long userId);
}
