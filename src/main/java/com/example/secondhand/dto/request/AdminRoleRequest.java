package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 超级管理员修改管理员角色请求参数。
 *
 * <p>角色修改成功后，被修改管理员的全部登录会话
 * 应当立即失效。</p>
 */
@Data
public class AdminRoleRequest {
    /** 新角色：admin 或 super_admin */
    @NotBlank(message = "管理员角色不能为空")
    @Pattern(regexp = "^(admin|super_admin)$", message = "管理员角色参数错误")
    private String role;
}
