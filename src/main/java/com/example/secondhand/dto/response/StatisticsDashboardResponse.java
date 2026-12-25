package com.example.secondhand.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台数据统计看板响应对象
 *
 * <p>包含平台总体数据、今日数据、每日变化趋势、
 * 商品分类分布和订单状态分布。</p>
 */
@Data
public class StatisticsDashboardResponse {
    /** 未被逻辑删除的普通用户总数 */
    private Long userTotal;

    /** 未被逻辑删除的商品总数 */
    private Long goodsTotal;

    /** 当前在售并且未被逻辑删除的商品总数 */
    private Long onSaleGoodsTotal;

    /** 平台全部订单总数，包括待付款和已取消订单 */
    private Long orderTotal;

    /** 已支付订单总数 */
    private Long paidOrderTotal;

    /** 已支付订单累计金额 */
    private BigDecimal paidAmount;

    /** 今日新增普通用户数 */
    private Long todayNewUserTotal;

    /** 今日新增商品数 */
    private Long todayNewGoodsTotal;

    /** 今日支付订单数 */
    private Long todayPaidOrderTotal;

    /** 今日支付金额 */
    private BigDecimal todayPaidAmount;

    /** 每日用户、商品、支付订单和支付金额变化趋势 */
    private List<StatisticsTrendPointResponse> trend;

    /** 商品分类数量分布 */
    private List<StatisticsNameValueResponse> categoryDistribution;

    /** 订单状态数量分布 */
    private List<StatisticsNameValueResponse> orderStatusDistribution;
}
