package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

/**
 * 商品分类批量逻辑删除请求参数
 */
@Data
public class TypeBatchDeleteRequest {
    /**
     * 待删除的商品分类编号集合
     */
    @NotEmpty(message = "至少选择一个商品分类")
    private List<@NotNull(message = "商品分类编号不能为空") @Positive(message = "商品分类编号必须为正数") Long> ids;
}
