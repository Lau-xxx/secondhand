package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

/**
 * 轮播图批量删除请求参数
 */
@Data
public class BannerBatchDeleteRequest {
    /**
     * 待删除的轮播图编号集合。
     */
    @NotEmpty(message = "至少选择一条轮播图")
    private List<@NotNull(message = "轮播图编号不能为空") @Positive(message = "轮播图编号必须为正数") Long> ids;
}
