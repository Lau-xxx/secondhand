package com.example.secondhand.service;

import com.example.secondhand.dto.request.OrderCreateRequest;
import com.example.secondhand.dto.request.OrderQueryRequest;
import com.example.secondhand.dto.response.OrderResponse;
import com.example.secondhand.dto.response.PageResponse;
import org.springframework.stereotype.Service;

/**
 * 订单业务接口。
 *
 * <p>负责创建订单、查询订单详情、查询买卖双方订单、
 * 模拟支付、取消订单、模拟发货以及确认收货。</p>
 */
@Service
public interface OrdersService {
    /**
     * 创建订单
     *
     * @param request 创建订单请求参数
     * @return 创建成功后的订单
     */
    OrderResponse create(OrderCreateRequest request);

    /**
     * 分页查询当前用户购买的订单
     *
     * @param request 分页查询参数
     * @return 买家订单分页数据
     */
    PageResponse<OrderResponse> pageForBuyer(OrderQueryRequest request);

    /**
     * 分页查询当前用户出售的订单
     *
     * @param request 分页查询参数
     * @return 卖家订单分页数据
     */
    PageResponse<OrderResponse> pageForSeller(OrderQueryRequest request);

    /**
     * 查询订单详情
     *
     * @param id 订单主键
     * @return 订单详情
     */
    OrderResponse getDetail(Long id);

    /**
     * 模拟支付订单
     *
     * <p>只允许订单买家支付待付款订单，支付金额以订单落库价格为准。</p>
     *
     * @param id 订单主键
     */
    void pay(Long id);

    /**
     * 取消待付款订单
     *
     * @param id 订单主键
     */
    void cancel(Long id);

    /**
     * 模拟卖家发货
     *
     * <p>只有当前登录用户是订单卖家，并且订单处于待发货状态时，
     * 才允许执行发货操作。</p>
     *
     * <p>发货成功后，订单状态从待发货变为待收货，
     * 同时记录发货时间。</p>
     *
     * @param id 订单主键
     */
    void ship(Long id);

    /**
     * 模拟买家确认收货
     *
     * <p>只有当前登录用户是订单买家，并且订单处于待收货状态时，
     * 才允许执行确认收货操作。</p>
     *
     * <p>确认收货成功后，订单状态从待收货变为已完成，
     * 同时记录完成时间。</p>
     *
     * @param id 订单主键
     */
    void confirmReceipt(Long id);
}
