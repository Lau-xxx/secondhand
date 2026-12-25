package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员轮播图查询请求参数
 */
@Data
public class BannerQueryRequest {

    /**
     * 按轮播图名称进行模糊查询
     */
    @Size(max = 255, message = "查询关键字不能超过255个字符")
    public String keyword;

    /**
     * 当前页码
     */
    @Min(value = 1, message = "页码必须大于等于1")
    public long page = 1;

    /**
     * 每页数据条数
     */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    public long size = 10;
}
