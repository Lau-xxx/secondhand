package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.CollectQueryRequest;
import com.example.secondhand.dto.response.CollectResponse;
import com.example.secondhand.dto.response.CollectStatusResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.CollectService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品收藏接口
 *
 * <p>提供收藏商品、取消收藏、查询收藏状态和查询我的收藏等接口。
 * 本控制器中的所有接口均要求普通用户登录后访问。</p>
 */
@RestController
@RequestMapping("/collect")
@RequireAccountType(AccountType.USER)
public class CollectController {
    @Autowired
    private CollectService collectService;

    /**
     * 收藏商品
     *
     * @param goodsId 商品编号
     * @return 收藏成功后的统一响应结果
     */
    @PostMapping("/{goodsId}")
    public Result<Void> add(@PathVariable Long goodsId) {
        collectService.add(goodsId);
        return Result.success();
    }

    /**
     * 取消收藏商品
     *
     * @param goodsId 商品编号
     * @return 取消收藏成功后的统一响应结果
     */
    @DeleteMapping("/{goodsId}")
    public Result<Void> cancel(@PathVariable Long goodsId) {
        collectService.cancel(goodsId);
        return Result.success();
    }

    /**
     * 查询当前用户是否已经收藏指定商品
     *
     * @param goodsId 商品编号
     * @return 商品收藏状态
     */
    @GetMapping("/check/{goodsId}")
    public Result<CollectStatusResponse> check(@PathVariable Long goodsId) {
        boolean collected = collectService.isCollected(goodsId);
        return Result.success(new CollectStatusResponse(goodsId, collected));
    }

    /**
     * 分页查询当前用户的收藏列表
     *
     * @param request 收藏分页查询参数
     * @return 当前用户的收藏分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<CollectResponse>> page(
            @Valid @ModelAttribute CollectQueryRequest request) {
        return Result.success(collectService.page(request));
    }
}
