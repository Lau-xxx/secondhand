package com.example.secondhand.dto.request;

import com.example.secondhand.security.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 登录请求参数。
 *
 * <p>包含用户名、密码以及登录角色。
 * 登录角色决定后端查询 {@code sys_user} 还是 {@code sys_admin}。</p>
 */
@Getter
@Setter
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotNull(message = "登录角色不能为空")
    private AccountType accountType;
}
