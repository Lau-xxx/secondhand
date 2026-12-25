package com.example.secondhand.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 单日统计趋势响应对象
 *
 * <p>一条记录代表某一天的新增用户数、新增商品数、
 * 支付订单数和支付金额。</p>
 */
@Data
public class StatisticsTrendPointResponse {
    /** 当前统计数据对应的日期 */
    private LocalDate statisticDate;

    /** 当日新增普通用户数 */
    private Long newUserCount;

    /** 当日新增商品数 */
    private Long newGoodsCount;

    /** 当日支付订单数 */
    private Long paidOrderCount;

    /** 当日支付金额 */
    private BigDecimal paidAmount;
}
