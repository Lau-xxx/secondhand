package com.example.secondhand.service.impl;

import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.OrderConstants;
import com.example.secondhand.dto.request.StatisticsQueryRequest;
import com.example.secondhand.dto.response.StatisticsDashboardResponse;
import com.example.secondhand.dto.response.StatisticsNameValueResponse;
import com.example.secondhand.dto.response.StatisticsOrderStatusCountResponse;
import com.example.secondhand.dto.response.StatisticsTrendPointResponse;
import com.example.secondhand.mapper.StatisticsMapper;
import com.example.secondhand.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台数据统计业务实现类
 *
 * <p>负责计算统计时间范围、查询聚合数据、补齐没有数据的日期，
 * 并将数据库订单状态转换成前端可以直接显示的中文名称。</p>
 */
@Service
public class StatisticsServiceImpl implements StatisticsService{
    /** 平台统计所使用的时区 */
    private static final ZoneId STATISTICS_ZONE_ID = ZoneId.of("Asia/Shanghai");

    @Autowired
    private StatisticsMapper statisticsMapper;

    /**
     * 查询后台统计看板数据
     *
     * <p>统计范围包含今天。如果某一天没有用户、商品或者订单数据，
     * 本方法会为该日期补充数值为0的记录，保证ECharts横轴日期连续。</p>
     *
     * @param request 统计查询参数
     * @return 完整的统计看板数据
     */
    @Override
    public StatisticsDashboardResponse getDashboard(StatisticsQueryRequest request) {
        int days = resolveStatisticsDays(request);

        LocalDate today = LocalDate.now(STATISTICS_ZONE_ID);
        LocalDate startDate = today.minusDays(days -1L);

        // 起始当天 0 点
        LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);
        // 今天 0 点
        LocalDateTime todayStart = LocalDateTime.of(today, LocalTime.MIN);
        // 每天 0 点
        LocalDateTime tomorrowStart = LocalDateTime.of(today.plusDays(1), LocalTime.MIN);

        // 1.查询今日的汇总指标：今日新增用户、今日订单总额等看板顶部大数字卡片
        StatisticsDashboardResponse dashboard = statisticsMapper.selectSummary(todayStart, tomorrowStart);
        // 如果今天没有任何业务数据，数据库返回 null
        if (dashboard == null) {
            return new StatisticsDashboardResponse();
        }
        // 归一化处理方法，将汇总统计中的空值转换成 0
        normalizeSummary(dashboard);

        // 2.构建一个全日期Map，所有日期初始值都是0，解决图表断轴问题
        Map<LocalDate, StatisticsTrendPointResponse> trendMap = createEmptyTrendMap(startDate, days);

        // 3.分别查询 用户、商品、支付订单 每日趋势，合并进trendMap
        mergeUserTrend(trendMap, statisticsMapper.selectUserTrend(startTime, tomorrowStart));
        mergeGoodsTrend(trendMap, statisticsMapper.selectGoodsTrend(startTime, tomorrowStart));
        mergePaidOrderTrend(trendMap, statisticsMapper.selectPaidOrderTrend(startTime, tomorrowStart));
        // map转List放入返回对象，LinkedHashMap保证日期有序
        dashboard.setTrend(new ArrayList<>(trendMap.values()));

        // 4.商品分类分布数据
        List<StatisticsNameValueResponse> categoryDistribution = statisticsMapper.selectCategoryDistribution();
        dashboard.setCategoryDistribution(categoryDistribution == null ? List.of() : categoryDistribution);

        // 5.订单状态分布，数据库查出数字状态，转为中文名称（饼图）
        List<StatisticsOrderStatusCountResponse> orderStatusCounts = statisticsMapper.selectOrderStatusDistribution();
        dashboard.setOrderStatusDistribution(convertOrderStatusDistribution(orderStatusCounts));

        return dashboard;
    }

    /**
     * 解析并校验统计天数
     *
     * @param request 统计查询参数
     * @return 合法的统计天数
     */
    private int resolveStatisticsDays(StatisticsQueryRequest request) {
        if (request == null || request.getDays() == null) {
            return 7;
        }

        int days = request.getDays();
        if (days < 7 || days > 30) {
            throw new BusinessException(400, "统计天数必须在7至30天之间");
        }

        return days;
    }

    /**
     * 将汇总统计中的空值转换成 0
     *
     * <p>聚合查询在没有符合条件的数据时可能返回空值，
     * 统一转换成0可以避免前端进行重复的空值判断。</p>
     *
     * @param dashboard 统计看板汇总数据
     */
    private void normalizeSummary(StatisticsDashboardResponse dashboard) {
        dashboard.setUserTotal(zeroIfNull(dashboard.getUserTotal()));
        dashboard.setGoodsTotal(zeroIfNull(dashboard.getGoodsTotal()));
        dashboard.setOnSaleGoodsTotal(zeroIfNull(dashboard.getOnSaleGoodsTotal()));
        dashboard.setOrderTotal(zeroIfNull(dashboard.getOrderTotal()));
        dashboard.setPaidOrderTotal(zeroIfNull(dashboard.getPaidOrderTotal()));
        dashboard.setPaidAmount(zeroIfNull(dashboard.getPaidAmount()));
        dashboard.setTodayNewUserTotal(zeroIfNull(dashboard.getTodayNewUserTotal()));
        dashboard.setTodayNewGoodsTotal(zeroIfNull(dashboard.getTodayNewGoodsTotal()));
        dashboard.setTodayPaidOrderTotal(zeroIfNull(dashboard.getTodayPaidOrderTotal()));
        dashboard.setTodayPaidAmount(zeroIfNull(dashboard.getTodayPaidAmount()));
    }

    /**
     * 创建完整日期范围的空趋势数据
     *
     * <p>每个日期的数量和金额初始值均为0，后续再合并数据库查询结果。</p>
     *
     * @param startDate 统计开始日期
     * @param days 统计天数
     * @return 按照日期升序排列的趋势数据映射
     */
    private Map<LocalDate, StatisticsTrendPointResponse> createEmptyTrendMap(LocalDate startDate, int days) {
        Map<LocalDate, StatisticsTrendPointResponse> trendMap = new LinkedHashMap<>();
        for (int index = 0; index < days; index++) {
            LocalDate statisticDate = startDate.plusDays(index);
            StatisticsTrendPointResponse point = new StatisticsTrendPointResponse();
            point.setStatisticDate(statisticDate);
            point.setNewUserCount(0L);
            point.setNewGoodsCount(0L);
            point.setPaidOrderCount(0L);
            point.setPaidAmount(BigDecimal.ZERO);
            trendMap.put(statisticDate, point);
        }

        return trendMap;
    }

    /**
     * 将每日新增用户查询结果合并到完整趋势数据中
     *
     * @param trendMap 完整日期趋势映射
     * @param userTrend 数据库查询出的新增用户趋势
     */
    private void mergeUserTrend(
            Map<LocalDate, StatisticsTrendPointResponse> trendMap,
            List<StatisticsTrendPointResponse> userTrend
    ) {
        if (userTrend == null) {
            return;
        }
        // 遍历数据库查到的每一天新增用户记录
        for (StatisticsTrendPointResponse source : userTrend) {
            // 拿数据库记录里的日期`source.getStatisticDate()`，去`trendMap`查找对应的那条预生成好的趋势数据
            StatisticsTrendPointResponse target = trendMap.get(source.getStatisticDate());
            // 判断：这个日期是否在我们预设的统计时间范围内
            if (target != null) {
                // 取出数据库里查到的新增用户数量，调用`zeroIfNull`把`null`转为`0`，然后覆盖写入 trendMap 里面对应日期对象的新增用户字段
                target.setNewUserCount(source.getNewUserCount());
            }
        }
    }

    /**
     * 将每日新增商品查询结果合并到完整趋势数据中
     *
     * @param trendMap 完整日期趋势映射
     * @param goodsTrend 数据库查询出的新增商品趋势
     */
    private void mergeGoodsTrend(
            Map<LocalDate, StatisticsTrendPointResponse> trendMap,
            List<StatisticsTrendPointResponse> goodsTrend
    ) {
        if (goodsTrend == null) {
            return;
        }

        for (StatisticsTrendPointResponse source : goodsTrend) {
            StatisticsTrendPointResponse target = trendMap.get(source.getStatisticDate());
            if (target != null) {
                target.setNewGoodsCount(source.getNewGoodsCount());
            }
        }
    }

    /**
     * 将每日支付订单查询结果合并到完整趋势数据中
     *
     * @param trendMap 完整日期趋势映射
     * @param paidOrderTrend 数据库查询出的支付订单趋势
     */
    private void mergePaidOrderTrend(
            Map<LocalDate, StatisticsTrendPointResponse> trendMap,
            List<StatisticsTrendPointResponse> paidOrderTrend
    ) {
        if (paidOrderTrend == null) {
            return;
        }

        for (StatisticsTrendPointResponse source : paidOrderTrend) {
            StatisticsTrendPointResponse target = trendMap.get(source.getStatisticDate());
            if (target != null) {
                target.setPaidOrderCount(zeroIfNull(source.getPaidOrderCount()));
                target.setPaidAmount(zeroIfNull(source.getPaidAmount()));
            }
        }
    }

    /**
     * 将订单状态数量转换成ECharts饼图需要的名称和值结构
     *
     * @param statusCounts 数据库订单状态分组结果
     * @return 包含中文订单状态名称的统计数据
     */
    private List<StatisticsNameValueResponse> convertOrderStatusDistribution(
            List<StatisticsOrderStatusCountResponse> statusCounts
    ) {
        // 判空：如果数据库返回null或者空集合，直接返回空不可变List
        if (statusCounts == null || statusCounts.isEmpty()) {
            return List.of();
        }
        // 创建新ArrayList，用来存放转换后的饼图数据
        List<StatisticsNameValueResponse> result = new ArrayList<>();

        // 遍历数据库查询出来的订单状态分组结果
        for (StatisticsOrderStatusCountResponse statusCount : statusCounts) {
            // 新建一个前端饼图需要的实体对象
            StatisticsNameValueResponse item = new StatisticsNameValueResponse();

            // 把数据库里的数字状态码，转为中文名称（调用resolveOrderStatusName）
            item.setName(resolveOrderStatusName(statusCount.getStatus()));
            // 取出该状态订单数量，null转0
            item.setValue(zeroIfNull(statusCount.getValue()));

            // 把转换好的name-value对象加入结果集合
            result.add(item);
        }
        // 返回转换完成的集合，交给前端ECharts饼图渲染
        return result;
    }

    /**
     * 将订单状态数字转换成中文名称
     *
     * @param status 订单状态数字
     * @return 订单状态中文名称
     */
    private String resolveOrderStatusName(Integer status) {
        if (status == null) {
            return "未知状态";
        }

        return switch (status) {
            case OrderConstants.STATUS_PENDING_PAYMENT -> "待付款";
            case OrderConstants.STATUS_PENDING_SHIPMENT -> "待发货";
            case OrderConstants.STATUS_PENDING_RECEIPT -> "待收货";
            case OrderConstants.STATUS_COMPLETED -> "已完成";
            case OrderConstants.STATUS_CANCELLED -> "已取消";
            default -> "未知状态("+ status +")";
        };
    }

    /**
     * 将空的长整型数值转换成0
     *
     * @param value 原始长整型数值
     * @return 非空的长整型数值
     */
    private Long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 将空的金额转换成0
     *
     * @param value 原始金额
     * @return 非空金额
     */
    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
