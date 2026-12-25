package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 轮播图新增和修改请求参数
 */
@Data
public class BannerSaveRequest {
    /**
     * 轮播图名称
     */
    @NotBlank(message = "轮播图名称不能为空")
    @Size(max = 255, message = "轮播图名称不能超过255个字符")
    private String name;

    /**
     * 图片访问地址
     */
    @NotBlank(message = "图片地址不能为空")
    @Size(max = 255, message = "图片地址不能超过255个字符")
    private String image;
}
