package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

/**
 * 公告批量删除请求参数
 */
@Data
public class NoticeBatchDeleteRequest {

    /**
     * 待删除的公告编号集合
     */
    @NotEmpty(message = "至少选择一条公告")
    private List<@NotNull(message = "公告编号不能为空") @Positive(message = "公告编号必须为正数") Long> ids;
}