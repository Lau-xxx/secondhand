package com.example.secondhand.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 用户登录响应结果
 */
@Data
@Builder
public class LoginResponse {

    /**
     * 令牌类型
     */
    private String tokenType;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 访问有效期
     */
    private Long accessExpiresIn;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 刷新过期时间
     */
    private Long refreshExpiresIn;

    /**
     * 用户信息
     */
    private UserInfoResponse userInfo;
}
