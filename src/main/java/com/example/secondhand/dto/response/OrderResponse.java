package com.example.secondhand.dto.response;

import com.example.secondhand.dto.OrderAddressSnapshot;
import com.example.secondhand.entity.Orders;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    /** 订单主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 商品 id */
    private Long goodsId;

    /** 商品标题快照 */
    private String goodsTitle;

    /** 商品主图快照 */
    private String goodsImage;

    /** 买家 id */
    private Long buyerId;

    /** 卖家 id */
    private Long sellerId;

    /** 收货地址 id */
    private Long addressId;

    /** 收货地址 JSON 快照 */
    private OrderAddressSnapshot addressSnapshot;

    /** 成交价格 */
    private BigDecimal price;

    /** 订单状态：0待付款 1待发货 2待收货 3已完成 4已取消 */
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

    /**
     * 将订单实体转换为订单响应对象
     *
     * @param orders 订单实体
     * @param snapshot 收货地址快照
     * @return 订单响应对象
     */
    public static OrderResponse from(Orders orders, OrderAddressSnapshot snapshot) {
        return new OrderResponse(
                orders.getId(),
                orders.getOrderNo(),
                orders.getGoodsId(),
                orders.getGoodsTitle(),
                orders.getGoodsImage(),
                orders.getBuyerId(),
                orders.getSellerId(),
                orders.getAddressId(),
                snapshot,
                orders.getPrice(),
                orders.getStatus(),
                orders.getRemark(),
                orders.getPayTime(),
                orders.getShipTime(),
                orders.getFinishTime(),
                orders.getCancelTime(),
                orders.getCreateTime(),
                orders.getUpdateTime()
        );
    }
}
