package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Goods;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoodsResponse {
    /** 商品编号 */
    private Long id;

    /** 发布者编号 */
    private Long userId;

    /** 商品分类编号 */
    private Long typeId;

    /** 商品标题 */
    private String title;

    /** 商品描述 */
    private String description;

    /** 商品售价 */
    private BigDecimal price;

    /** 商品原价 */
    private BigDecimal originalPrice;

    /** 商品图片地址列表 */
    private List<String> images;

    /** 商品成色 */
    private Integer conditionLevel;

    /** 商品状态 */
    private Integer status;

    /** 下架来源 */
    private Integer offShelfSource;

    /** 商品浏览次数 */
    private Integer viewCount;

    /** 商品想要次数 */
    private Integer wantCount;

    /** 商品所在省份 */
    private String province;

    /** 商品所在城市 */
    private String city;

    /** 商品所在区县 */
    private String district;

    /** 商品创建时间 */
    private LocalDateTime createTime;

    /**
     * 将商品实体转换为响应对象
     *
     * @param goods 商品实体
     * @return 商品响应对象
     */
    public static GoodsResponse from(Goods goods) {
        return new GoodsResponse(
                goods.getId(),
                goods.getUserId(),
                goods.getTypeId(),
                goods.getTitle(),
                goods.getDescription(),
                goods.getPrice(),
                goods.getOriginalPrice(),
                goods.getImages(),
                goods.getConditionLevel(),
                goods.getStatus(),
                goods.getOffShelfSource(),
                goods.getViewCount(),
                goods.getWantCount(),
                goods.getProvince(),
                goods.getCity(),
                goods.getDistrict(),
                goods.getCreateTime()
        );
    }
}
