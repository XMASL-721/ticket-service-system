package com.ticket.auth.controller;

import com.ticket.auth.dto.LoginDTO;
import com.ticket.auth.dto.RegisterDTO;
import com.ticket.auth.service.AuthService;
import com.ticket.auth.vo.LoginVO;
import com.ticket.auth.vo.UserVO;
import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@Api(tags = "认证服务")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public R<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return R.ok(authService.register(dto));
    }

    @ApiOperation("刷新Token")
    @PostMapping("/refresh")
    public R<LoginVO> refreshToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return R.ok(authService.refreshToken(token));
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public R<Void> logout() {
        Long userId = UserContextHolder.requireUserId();
        authService.logout(userId);
        return R.ok();
    }
}
