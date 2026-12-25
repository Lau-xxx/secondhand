package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.StatisticsQueryRequest;
import com.example.secondhand.dto.response.StatisticsDashboardResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.StatisticsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台数据统计控制器
 *
 * <p>提供后台首页数据看板所需的统计接口。
 * 本控制器只允许管理员账号访问。</p>
 */
@RestController
@RequestMapping("/admin/statistics")
@RequireAccountType(AccountType.ADMIN)
public class AdminStatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    /**
     * 查询后台数据统计看板
     *
     * <p>接口地址为：
     * GET /admin/statistics/dashboard?days=7。</p>
     *
     * @param request 统计查询参数
     * @return 用户、商品、订单、金额、趋势及分布统计数据
     */
    @GetMapping("/dashboard")
    public Result<StatisticsDashboardResponse> dashboard(@Valid @ModelAttribute StatisticsQueryRequest request) {
        return Result.success(statisticsService.getDashboard(request));
    }
}
