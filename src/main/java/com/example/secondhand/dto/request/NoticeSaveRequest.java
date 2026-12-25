package com.example.secondhand.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 公告新增和修改请求参数
 */
@Data
public class NoticeSaveRequest {

    /**
     * 公告标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "公告标题不能超过100个字符")
    private String title;

    /**
     * 公告内容
     */
    @NotBlank(message = "公告内容不能为空")
    private String content;

    /**
     * 是否置顶：0否，1是
     */
    @NotNull(message = "是否置顶不能为空")
    @Min(value = 0, message = "是否置顶参数错误")
    @Max(value = 1, message = "是否置顶参数错误")
    private Integer isTop = 0;

    /**
     * 公告状态：0草稿，1已发布
     */
    @NotNull(message = "公告状态不能为空")
    @Min(value = 0, message = "公告状态参数错误")
    @Max(value = 1, message = "公告状态参数错误")
    private Integer status = 0;
}
