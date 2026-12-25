package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 超级管理员新增管理员账号请求参数
 *
 * <p>管理员账号不能自行注册，只能由超级管理员创建。</p>
 */
@Data
public class AdminCreateRequest {

    /** 管理员登录账号 */
    @NotBlank(message = "管理员用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "用户名只能包含字母、数字和下划线，长度为4到20个字符")
    private String username;

    /** 初始密码 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度必须在6到64个字符之间")
    private String password;

    /** 确认初始密码 */
    @NotBlank(message = "确认密码不能为空")
    @Size(min = 6, max = 64, message = "确认密码长度必须在6到64个字符之间")
    private String confirmPassword;

    /** 管理员昵称 */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /** 管理员角色：admin 或 super_admin */
    @NotBlank(message = "管理员角色不能为空")
    @Pattern(regexp = "^(admin|super_admin)$", message = "管理员角色参数错误")
    private String role;
}