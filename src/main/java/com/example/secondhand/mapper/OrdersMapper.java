package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单数据访问层
 *
 * <p>基础增删改查能力由 MyBatis-Plus 的 BaseMapper 提供。</p>
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}
