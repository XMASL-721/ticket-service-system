package com.ticket.user.controller;

import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.result.R;
import com.ticket.user.dto.UpdateUserDTO;
import com.ticket.user.service.UserService;
import com.ticket.user.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户控制器
 * <p>
 * 提供用户信息查询、更新及内部调用接口
 */
@Slf4j
@Api(tags = "用户服务")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前登录用户信息
     */
    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public R<UserVO> getUserInfo() {
        Long userId = UserContextHolder.requireUserId();
        log.info("获取用户信息: userId={}", userId);
        return R.ok(userService.getUserInfo(userId));
    }

    /**
     * 更新当前登录用户信息
     */
    @ApiOperation("更新用户信息")
    @PutMapping("/update")
    public R<Void> updateUserInfo(@Valid @RequestBody UpdateUserDTO dto) {
        Long userId = UserContextHolder.requireUserId();
        log.info("更新用户信息: userId={}", userId);
        userService.updateUserInfo(userId, dto);
        return R.ok();
    }

    /**
     * 检查用户是否存在（内部接口，供其他微服务通过 Feign 调用）
     */
    @ApiOperation("检查用户是否存在（内部接口）")
    @GetMapping("/{userId}/exists")
    public R<Boolean> checkUserExists(@PathVariable("userId") Long userId) {
        log.info("检查用户是否存在: userId={}", userId);
        return R.ok(userService.checkUserExists(userId));
    }
}
