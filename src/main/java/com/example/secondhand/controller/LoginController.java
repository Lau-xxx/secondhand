package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.LoginRequest;
import com.example.secondhand.dto.request.RefreshTokenRequest;
import com.example.secondhand.dto.response.LoginResponse;
import com.example.secondhand.dto.response.UserInfoResponse;
import com.example.secondhand.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 登录接口
 *
 * 提供用户登录、退出登录、刷新令牌
 * 和获取当前用户信息等接口。
 */
@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private LoginService loginService;

    /**
     * 登录接口
     * @param request 登录请求参数
     * @return 登录令牌和用户信息
     */
    @PostMapping({"", "/user"})
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(loginService.login(request));
    }

    /**
     * 刷新 Token 接口
     * @param request 刷新令牌请求参数
     * @return 新的登录令牌
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.success(loginService.refresh(request.getRefreshToken()));
    }

    /**
     * 退出登录接口
     * @return 空响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        loginService.logout(request.getRefreshToken());
        return Result.success();
    }

    /**
     * 获取当前登录用户信息接口
     * @return 当前用户信息
     */
    @GetMapping("/current")
    public Result<UserInfoResponse> getCurrentUser() {
        return Result.success(loginService.getCurrentUser());
    }
}
