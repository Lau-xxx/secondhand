package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品收藏实体类
 *
 * <p>对应数据库中的 {@code collect} 表，
 * 用于记录用户与商品之间的收藏关系。</p>
 */
@Data
@TableName("collect")
public class Collect {

    /** 收藏记录 id */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 收藏者用户 id */
    private Long userId;

    /** 被收藏商品 id */
    private Long goodsId;

    /** 收藏创建时间 */
    private LocalDateTime createTime;
}
