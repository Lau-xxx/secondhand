package com.example.secondhand.constant;

/**
 * 商品模块常量
 */
public final class GoodsConstants {

    /** 在售状态 */
    public static final int STATUS_ON_SALE = 0;

    /** 已售出状态 */
    public  static final int STATUS_SOLD = 1;

    /** 已下架状态 */
    public static final int STATUS_OFF_SHELF = 2;

    /** 无下架来源 */
    public static final int OFF_SHELF_SOURCE_NONE = 0;

    /** 用户主动下架 */
    public static final int OFF_SHELF_SOURCE_USER = 1;

    /** 管理员强制下架 */
    public static final int OFF_SHELF_SOURCE_ADMIN = 2;

    /** 全新商品 */
    public static final int CONDITION_NEW = 1;

    /** 九成新商品 */
    public static final int CONDITION_LIKE_NEW = 2;

    /** 八成新商品 */
    public static final int CONDITION_GOOD = 3;

    /** 其他成色 */
    public static final int CONDITION_OTHER = 4;

    /**
     * 禁止创建常量工具类对象
     */
    private GoodsConstants() {
    }
}
