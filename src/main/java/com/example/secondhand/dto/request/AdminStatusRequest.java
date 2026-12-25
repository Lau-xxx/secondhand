package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 超级管理员修改管理员账号状态请求参数
 */
@Data
public class AdminStatusRequest {
    /** 账号状态：0正常，1禁用 */
    @NotNull(message = "管理员状态不能为空")
    @Min(value = 0, message = "管理员状态参数错误")
    @Max(value = 1, message = "管理员状态参数错误")
    private Integer status;
}
