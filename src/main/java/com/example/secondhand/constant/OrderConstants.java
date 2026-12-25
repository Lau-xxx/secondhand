package com.example.secondhand.constant;

/**
 * 订单模块常量类
 */
public final class OrderConstants {

    /** 待付款 */
    public static final int STATUS_PENDING_PAYMENT = 0;

    /** 待发货 */
    public static final int STATUS_PENDING_SHIPMENT = 1;

    /** 待收货 */
    public static final int STATUS_PENDING_RECEIPT = 2;

    /** 已完成 */
    public static final int STATUS_COMPLETED = 3;

    /** 已取消 */
    public static final int STATUS_CANCELLED = 4;

    /** 收货地址快照最大字符数 */
    public static final int ADDRESS_SNAPSHOT_MAX_LENGTH = 1000;

    /**
     * 禁止创建常量类对象
     */
    private OrderConstants() {

    }
}
