package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.config.WebConfig;
import com.example.secondhand.dto.request.GoodsQueryRequest;
import com.example.secondhand.dto.request.GoodsSaveRequest;
import com.example.secondhand.dto.request.GoodsStatusRequest;
import com.example.secondhand.dto.response.GoodsResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.GoodsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 前台商品接口
 *
 * <p>商品浏览（分页、详情）为游客公开接口，在 {@link WebConfig} 白名单中放行；
 * 发布、编辑、上下架、删除、我的发布均需要普通用户登录后操作。</p>
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    /**
     * 分页查询前台在售商品
     *
     * <p>支持分类、关键词、价格区间、成色筛选，以及按最新/价格排序；游客可访问。</p>
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<GoodsResponse>> page(@Valid @ModelAttribute GoodsQueryRequest request) {
        return Result.success(goodsService.pageForUser(request));
    }

    /**
     * 查询商品详情
     *
     * <p>游客可访问，每次访问浏览量 +1。</p>
     *
     * @param id 商品编号
     * @return 商品详情
     */
    @GetMapping("/detail/{id}")
    public Result<GoodsResponse> detail(@PathVariable Long id) {
        return Result.success(goodsService.getForUser(id));
    }

    /**
     * 查询商品编辑回显数据
     *
     * <p>只有商品发布者本人可以访问，且不会增加商品浏览次数。</p>
     *
     * @param id 商品编号
     * @return 商品编辑回显数据
     */
    @GetMapping("/edit/{id}")
    @RequireAccountType(AccountType.USER)
    public Result<GoodsResponse> editData(@PathVariable Long id) {
        return Result.success(goodsService.getForEdit(id));
    }

    /**
     * 分页查询我发布的商品
     *
     * <p>仅展示当前登录用户发布的商品，支持按状态筛选。</p>
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @GetMapping("/my/page")
    @RequireAccountType(AccountType.USER)
    public Result<PageResponse<GoodsResponse>> myPage(@Valid @ModelAttribute GoodsQueryRequest request) {
        return Result.success(goodsService.pageForOwner(request));
    }

    /**
     * 发布商品
     *
     * @param request 商品保存参数
     * @return 空响应
     */
    @PostMapping
    @RequireAccountType(AccountType.USER)
    public Result<Void> create(@Valid @RequestBody GoodsSaveRequest request) {
        goodsService.create(request);
        return Result.success();
    }

    /**
     * 修改商品（仅发布者本人）
     *
     * @param id 商品编号
     * @param request 商品保存参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    @RequireAccountType(AccountType.USER)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody GoodsSaveRequest request) {
        goodsService.update(id, request);
        return Result.success();
    }

    /**
     * 修改商品的上下架状态
     *
     * @param id 商品编号
     * @param request 商品状态参数（0在售 / 2已下架）
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    @RequireAccountType(AccountType.USER)
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody GoodsStatusRequest request) {
        goodsService.updateStatus(id, request);
        return Result.success();
    }

    /**
     * 逻辑删除商品（仅发布者本人，在售/下架状态可删）
     *
     * @param id 商品编号
     * @return 空响应
     */
    @DeleteMapping("/delete/{id}")
    @RequireAccountType(AccountType.USER)
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success();
    }
}
