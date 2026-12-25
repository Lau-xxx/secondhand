package com.example.secondhand.dto.response;

import lombok.Data;

/**
 * 订单状态数量统计中间响应对象
 *
 * <p>该对象用于接收数据库按照订单状态分组后的查询结果，
 * 随后由Service层将状态数字转换成中文状态名称。</p>
 */
@Data
public class StatisticsOrderStatusCountResponse {
    /** 订单状态：0待付款，1待发货，2待收货，3已完成，4已取消 */
    private Integer status;

    /** 当前订单状态对应的订单数量 */
    private Long value;
}
