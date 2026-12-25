package com.example.secondhand.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品查询请求参数
 */
@Data
public class GoodsQueryRequest {
    /** 商品分类编号 */
    private Long typeId;

    /** 商品发布者编号，管理员查询时使用 */
    private Long userId;

    /** 商品标题关键词 */
    @Size(max = 100, message = "查询关键词不能超过100个字符")
    private String keyword;

    /** 商品最低价格 */
    @DecimalMin(value = "0", message = "最低价格不能小于0")
    private BigDecimal priceMin;

    /** 商品最高价格 */
    @DecimalMin(value = "0", message = "最高价格不能小于0")
    private BigDecimal priceMax;

    /** 商品成色 */
    @Min(value = 1, message = "商品成色参数错误")
    @Max(value = 4, message = "商品成色参数错误")
    private Integer conditionLevel;

    /** 商品状态：0在售，1已售出，2已下架 */
    @Min(value = 0, message = "商品状态参数错误")
    @Max(value = 2, message = "商品状态参数错误")
    private Integer status;

    /** 下架来源：0无下架，1用户下架，2管理员下架 */
    @Min(value = 0, message = "下架来源参数错误")
    @Max(value = 2, message = "下架来源参数错误")
    private Integer offShelfSource;

    /** 排序方式：newest、priceAsc、priceDesc */
    private String sort = "newest";

    /** 当前页码 */
    @Min(value = 1, message = "页码必须大于等于1")
    private long page = 1;

    /** 每页数据条数 */
    @Min(value = 1, message = "每页数量必须大于等于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;

}
