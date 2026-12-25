package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 后台普通用户分页查询请求参数
 *
 * <p>管理员可以根据关键词、账号状态和注册时间范围
 * 分页查询普通用户。</p>
 */
@Data
public class UserQueryRequest {
    /** 用户名、昵称、手机号或邮箱关键词 */
    @Size(max = 100, message = "查询关键词不能超过100个字符")
    private String keyword;

    /** 账号状态：0正常，1禁用 */
    @Min(value = 0, message = "用户状态参数错误")
    @Max(value = 1, message = "用户状态参数错误")
    private Integer status;

    /** 注册时间范围的开始时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createTimeStart;

    /** 注册时间范围的结束时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createTimeEnd;

    /** 当前页码 */
    @Min(value = 1, message = "页码必须大于等于1")
    private long page = 1;

    /** 每页数据条数 */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;
}
