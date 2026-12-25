package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新令牌请求参数
 */
@Data
public class RefreshTokenRequest {
    @NotBlank(message = "刷新 Token不能为空")
    private String refreshToken;
}
