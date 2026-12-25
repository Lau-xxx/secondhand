package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员商品分类查询请求参数
 */
@Data
public class TypeQueryRequest {
    /**
     * 按分类名称进行模糊查询
     */
    @Size(max = 50, message = "查询关键字不能超过50个字符")
    private String keyword;

    /**
     * 分类显示状态：0显示，1隐藏
     *
     * <p>为空时查询全部状态。</p>
     */
    @Min(value = 0, message = "分类状态参数错误")
    @Max(value = 1, message = "分类状态参数错误")
    private Integer status;

    /** 当前页码 */
    @Min(value = 1, message = "页码必须大于等于1")
    private long page = 1;

    /** 每页数据条数 */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;
}
