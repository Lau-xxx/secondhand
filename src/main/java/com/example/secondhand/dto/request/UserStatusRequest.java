package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员修改普通用户账号状态请求参数
 */
@Data
public class UserStatusRequest {
    /** 状态：0正常 1禁用 */
    @NotNull(message = "用户状态不能为空")
    @Min(value = 0, message = "用户状态参数错误")
    @Max(value = 1, message = "用户状态参数错误")
    private Integer status;
}
