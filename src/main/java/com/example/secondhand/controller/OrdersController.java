package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.OrderCreateRequest;
import com.example.secondhand.dto.request.OrderQueryRequest;
import com.example.secondhand.dto.response.OrderResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.OrdersService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 订单接口
 *
 * <p>订单接口统一使用 /order 路径，
 * 只允许普通用户访问。</p>
 */
@RestController
@RequestMapping("/order")
@RequireAccountType(AccountType.USER)
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    /**
     * 创建订单
     *
     * @param request 创建订单请求参数
     * @return 创建成功后的订单
     */
    @PostMapping
    public Result<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(ordersService.create(request));
    }

    /**
     * 分页查询当前用户购买的订单。
     *
     * @param request 分页查询参数
     * @return 买家订单分页数据
     */
    @GetMapping("/my/buy/page")
    public Result<PageResponse<OrderResponse>> pageForBuyer(@Valid @ModelAttribute OrderQueryRequest request) {
        return Result.success(ordersService.pageForBuyer(request));
    }

    /**
     * 分页查询当前用户出售的订单
     *
     * @param request 分页查询参数
     * @return 卖家订单分页数据
     */
    @GetMapping("/my/sell/page")
    public Result<PageResponse<OrderResponse>> pageForSeller(@Valid @ModelAttribute OrderQueryRequest request) {
        return Result.success(ordersService.pageForSeller(request));
    }

    /**
     * 查询订单详情
     *
     * @param id 订单主键
     * @return 订单详情
     */
    @GetMapping("/{id}")
    public Result<OrderResponse> getDetail(@PathVariable Long id) {
        return Result.success(ordersService.getDetail(id));
    }

    /**
     * 模拟支付订单
     *
     * @param id 订单主键
     * @return 空响应
     */
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        ordersService.pay(id);
        return Result.success();
    }

    /**
     * 取消待付款订单
     *
     * @param id 订单主键
     * @return 空响应
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        ordersService.cancel(id);
        return Result.success();
    }

    /**
     * 模拟卖家发货
     *
     * <p>只有订单卖家可以调用此接口，
     * 且订单必须处于待发货状态。</p>
     *
     * <p>该接口不需要请求体，
     * 只通过路径参数传入订单编号。</p>
     *
     * @param id 订单主键
     * @return 空响应
     */
    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        ordersService.ship(id);
        return Result.success();
    }

    /**
     * 模拟买家确认收货
     *
     * <p>只有订单买家可以调用此接口，
     * 且订单必须处于待收货状态。</p>
     *
     * <p>该接口不需要请求体，
     * 只通过路径参数传入订单编号。</p>
     *
     * @param id 订单主键
     * @return 空响应
     */
    @PutMapping("/{id}/confirm-receipt")
    public Result<Void> confirmReceipt(@PathVariable Long id) {
        ordersService.confirmReceipt(id);
        return Result.success();
    }
}
