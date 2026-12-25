package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品分类实体
 */
@Data
@TableName("type")
public class Type {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名 */
    private String name;

    /** 图标 URL */
    private String icon;

    /** 排序，升序 */
    private Integer sort;

    /** 状态：0显示 1隐藏 */
    private Integer status;

    /**
     * 逻辑删除标记：0表示存在，1表示已删除
     */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
