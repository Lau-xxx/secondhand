package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 我的收藏分页查询请求参数
 *
 * <p>用于接收当前用户查询收藏列表时提交的页码和每页数量。</p>
 */
@Data
public class CollectQueryRequest {
    /**
     * 当前页码，默认查询第1页
     */
    @Min(value = 1, message = "页码必须大于等于1")
    private long page = 1;

    /**
     * 每页数据条数，默认每页查询10条
     */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;
}
