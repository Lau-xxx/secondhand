package com.example.secondhand.service;

import com.example.secondhand.dto.request.LoginRequest;
import com.example.secondhand.dto.response.LoginResponse;
import com.example.secondhand.dto.response.UserInfoResponse;
import org.springframework.stereotype.Service;

/**
 * 登录业务接口
 *
 * 定义登录、退出登录、刷新令牌和获取当前用户等功能。
 */
@Service
public interface LoginService {
    /**
     * 登录主方法
     * @param request
     * @return
     */
    LoginResponse login(LoginRequest request);

    /**
     * 刷新令牌
     * @param refreshToken
     * @return
     */
    LoginResponse refresh(String refreshToken);

    /**
     * 用户退出登录
     * @param refreshToken
     */
    void logout(String refreshToken);

    /**
     * 获取当前登录用户信息
     * @return
     */
    UserInfoResponse getCurrentUser();
}
