package com.example.secondhand.dto.response;

import lombok.Data;

/**
 * 统计名称和值响应对象
 *
 * <p>主要用于ECharts饼图，例如“教材书籍=10”、
 * “待付款=5”。name表示显示名称，value表示数量。</p>
 */
@Data
public class StatisticsNameValueResponse {
    /** 统计项目名称 */
    private String name;

    /** 统计项目对应的数量 */
    private Long value;
}
