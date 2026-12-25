package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 闲置商品实体类
 */
@Data
@TableName(value = "goods", autoResultMap = true)
public class Goods {

    /** 商品编号 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布者 id → sys_user.id */
    private Long userId;

    /** 分类 id → type.id */
    private Long typeId;

    /** 标题 */
    private String title;

    /** 描述 */
    private String description;

    /** 售价 */
    private BigDecimal price;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 图片 URL 数组（JSON 字段，自动序列化） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /** 成色：1全新 2九成新 3八成新 4其他 */
    private Integer conditionLevel;

    /** 状态：0在售 1已售出 2已下架 */
    private Integer status;

    /**下架来源：0无下架，1用户下架，2管理员下架 */
    private Integer offShelfSource;

    /** 逻辑删除标记：0正常，1已删除 */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

    /** 浏览数 */
    private Integer viewCount;

    /** 想要/心动数 */
    private Integer wantCount;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** 区 */
    private String district;

    /** 创建时间 */
    private LocalDateTime createTime;
}
