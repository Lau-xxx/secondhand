package com.example.secondhand.service;

import com.example.secondhand.dto.request.StatisticsQueryRequest;
import com.example.secondhand.dto.response.StatisticsDashboardResponse;

/**
 * 后台数据统计业务接口
 *
 * <p>负责定义后台统计看板需要提供的业务能力。</p>
 */
public interface StatisticsService {
    /**
     * 查询后台统计看板数据
     *
     * @param request 统计查询参数
     * @return 完整的统计看板数据
     */
    StatisticsDashboardResponse getDashboard(StatisticsQueryRequest request);
}
