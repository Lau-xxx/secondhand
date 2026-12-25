package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 超级管理员分页查询管理员请求参数
 */
@Data
public class AdminQueryRequest {
    /** 管理员用户名或昵称关键词 */
    @Size(max = 100, message = "查询关键词不能超过100个字符")
    private String keyword;

    /** 管理员角色：admin 或 super_admin */
    @Pattern(regexp = "^(admin|super_admin)$", message = "管理员角色参数错误")
    private String role;

    /** 账号状态：0正常，1禁用 */
    @Min(value = 0, message = "管理员状态参数错误")
    @Max(value = 1, message = "管理员状态参数错误")
    private Integer status;

    /** 创建时间范围的开始时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createTimeStart;

    /** 创建时间范围的结束时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createTimeEnd;

    /** 当前页码 */
    @Min(value = 1, message = "页码必须大于等于1")
    private long page = 1;

    /** 每页数据数量 */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;
}
