package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品订单实体类
 *
 * <p>对应数据库中的 orders 表，
 * 一笔订单当前只对应一个商品。</p>
 */
@Data
@TableName("orders")
public class Orders {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 商品 id */
    private Long goodsId;

    /** 商品快照标题（防历史失真） */
    private String goodsTitle;

    /** 商品快照主图（防历史失真） */
    private String goodsImage;

    /** 买家 id */
    private Long buyerId;

    /** 卖家 id */
    private Long sellerId;

    /** 收货地址 id */
    private Long addressId;

    /** 收货地址 JSON 快照（防历史失真） */
    private String addressSnapshot;

    /** 成交价 */
    private BigDecimal price;

    /** 状态：0待付款 1待发货 2待收货 3已完成 4已取消 */
    private Integer status;

    /** 买家留言 */
    private String remark;

    /** 付款时间 */
    private LocalDateTime payTime;

    /** 发货时间 */
    private LocalDateTime shipTime;

    /** 完成时间 */
    private LocalDateTime finishTime;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;
}
