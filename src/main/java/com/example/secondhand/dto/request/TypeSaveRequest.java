package com.example.secondhand.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 商品分类新增和修改请求参数
 */
@Data
public class TypeSaveRequest {
    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称不能超过50个字符")
    private String name;

    /**
     * 分类图标地址
     */
    @Size(max = 255, message = "分类图标地址不能超过255个字符")
    private String icon;

    /**
     * 分类排序值，数值越小越靠前
     */
    @NotNull(message = "排序值不能为空")
    @Min(value = 0, message = "排序值不能小于0")
    private Integer sort = 0;

    /**
     * 分类显示状态：0显示，1隐藏
     */
    @NotNull(message = "分类显示状态不能为空")
    @Min(value = 0, message = "分类显示状态参数错误")
    @Max(value = 1, message = "分类显示状态参数错误")
    private Integer status = 0;
}
