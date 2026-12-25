package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 超级管理员重置管理员密码请求参数
 *
 * <p>重置成功后，被重置管理员的全部登录会话
 * 应当立即失效。</p>
 */
@Data
public class AdminResetPasswordRequest {
    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度必须在6到64个字符之间")
    private String newPassword;

    /** 确认新密码 */
    @NotBlank(message = "确认密码不能为空")
    @Size(min = 6, max = 64, message = "确认密码长度必须在6到64个字符之间")
    private String confirmPassword;
}
