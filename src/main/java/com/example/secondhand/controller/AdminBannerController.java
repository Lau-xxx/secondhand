package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.BannerBatchDeleteRequest;
import com.example.secondhand.dto.request.BannerQueryRequest;
import com.example.secondhand.dto.request.BannerSaveRequest;
import com.example.secondhand.dto.response.BannerResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.BannerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员轮播图管理接口
 */
@RestController
@RequestMapping("/admin/banner")
@RequireAccountType(AccountType.ADMIN)
public class AdminBannerController {

    @Autowired
    private BannerService bannerService;

    /**
     * 分页查询轮播图
     *
     * @param request 查询条件
     * @return 分页轮播图数据
     */
    @GetMapping("/page")
    public Result<PageResponse<BannerResponse>> page(@Valid @ModelAttribute BannerQueryRequest request) {
        return Result.success(bannerService.pageForAdmin(request));
    }

    /**
     * 新增轮播图
     *
     * @param request 新增参数
     * @return 空响应
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody BannerSaveRequest request) {
        bannerService.create(request);
        return Result.success();
    }

    /**
     * 修改轮播图
     *
     * @param id 轮播图编号
     * @param request 修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BannerSaveRequest request) {
        bannerService.update(id, request);
        return Result.success();
    }

    /**
     * 删除单条轮播图
     *
     * @param id 轮播图编号
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success();
    }

    /**
     * 批量删除轮播图
     *
     * @param request 批量删除参数
     * @return 空响应
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@Valid @RequestBody BannerBatchDeleteRequest request) {
        bannerService.batchDelete(request.getIds());
        return Result.success();
    }
}
