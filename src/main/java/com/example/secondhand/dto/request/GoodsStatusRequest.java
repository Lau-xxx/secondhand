package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户修改商品上下架状态请求参数
 */
@Data
public class GoodsStatusRequest {

    @NotNull(message = "商品状态不能为空")
    @Min(value = 0, message = "商品状态参数错误")
    @Max(value = 2, message = "商品状态参数错误")
    private Integer status;
}
