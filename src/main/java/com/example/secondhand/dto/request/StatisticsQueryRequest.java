package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 后台数据统计查询请求参数
 *
 * <p>用于指定统计趋势覆盖的天数。当前允许查询最近7至30天的数据，
 * 未传递参数时默认查询最近7天。</p>
 */
@Data
public class StatisticsQueryRequest {

    /**
     * 统计天数
     *
     * <p>统计范围包含今天，例如传入7表示统计今天以及之前6天。</p>
     */
    @Min(value = 7, message = "统计天数不能少于7天")
    @Max(value = 30, message = "统计天数不能超过30天")
    private Integer days = 7;
}
