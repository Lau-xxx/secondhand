package com.example.secondhand.mapper;

import com.example.secondhand.dto.response.StatisticsDashboardResponse;
import com.example.secondhand.dto.response.StatisticsNameValueResponse;
import com.example.secondhand.dto.response.StatisticsOrderStatusCountResponse;
import com.example.secondhand.dto.response.StatisticsTrendPointResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台数据统计数据访问层
 *
 * <p>负责查询用户、商品和订单相关的聚合统计数据。
 * 该Mapper不对应单独的数据表，因此不继承BaseMapper。</p>
 */
@Mapper
public interface StatisticsMapper {
    /**
     * 查询统计看板汇总数据
     *
     * @param todayStart 今日零点
     * @param tomorrowStart 明日零点，不包含该时间点
     * @return 平台汇总数据
     */
    StatisticsDashboardResponse selectSummary(
            @Param("todayStart") LocalDateTime todayStart,
            @Param("tomorrowStart") LocalDateTime tomorrowStart
    );

    /**
     * 查询指定时间范围内每日新增用户数量
     *
     * @param startTime 统计开始时间，包含该时间
     * @param endTime 统计结束时间，不包含该时间
     * @return 每日新增用户统计数据
     */
    List<StatisticsTrendPointResponse> selectUserTrend(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 查询指定时间范围内每日新增商品数量
     *
     * @param startTime 统计开始时间，包含该时间
     * @param endTime 统计结束时间，不包含该时间
     * @return 每日新增商品统计数据
     */
    List<StatisticsTrendPointResponse> selectGoodsTrend(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 查询指定时间范围内每日支付订单数量和支付金额
     *
     * @param startTime 统计开始时间，包含该时间
     * @param endTime 统计结束时间，不包含该时间
     * @return 每日支付订单统计数据
     */
    List<StatisticsTrendPointResponse> selectPaidOrderTrend(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 查询未删除商品的分类数量分布
     *
     * @return 商品分类数量分布
     */
    List<StatisticsNameValueResponse> selectCategoryDistribution();

    /**
     * 查询各个订单状态对应的订单数量
     *
     * @return 订单状态数量统计数据
     */
    List<StatisticsOrderStatusCountResponse> selectOrderStatusDistribution();
}
