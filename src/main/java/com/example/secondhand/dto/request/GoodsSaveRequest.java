package com.example.secondhand.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品新增和修改请求参数
 */
@Data
public class GoodsSaveRequest {

    /** 商品分类编号 */
    @NotNull(message = "商品分类不能为空")
    private Long typeId;

    /** 商品标题 */
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 100, message = "商品标题不能超过100个字符")
    private String title;

    /** 商品描述 */
    @Size(max = 5000, message = "商品描述不能超过5000个字符")
    private String description;

    /** 商品售价 */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    private BigDecimal price;

    /** 商品原价 */
    @DecimalMin(value = "0.01", message = "商品原价不能小于0")
    private BigDecimal originalPrice;

    /** 商品图片地址列表 */
    @NotEmpty(message = "至少上传一张商品图片")
    @Size(max = 9, message = "商品图片不能超过9张")
    private List<@NotBlank(message = "商品图片地址不能为空") String> images;

    /** 商品成色：1全新，2九成新，3八成新，4其他 */
    @NotNull(message = "商品成色不能为空")
    @Min(value = 1, message = "商品成色参数错误")
    @Max(value = 4, message = "商品成色参数错误")
    private Integer conditionLevel;

    /** 商品所在省份 */
    @Size(max = 50, message = "省份名称不能超过50给字符")
    private String province;

    /** 商品所在城市 */
    @Size(max = 50, message = "城市名称不能超过50给字符")
    private String city;

    /** 商品所在区县 */
    @Size(max = 50, message = "区县名称不能超过50给字符")
    private String district;
}
