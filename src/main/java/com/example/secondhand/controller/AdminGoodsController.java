package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.GoodsQueryRequest;
import com.example.secondhand.dto.response.GoodsResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.GoodsService;
import io.lettuce.core.output.ValueOutput;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台商品管理接口
 *
 * <p>仅管理员可访问（类级 {@link RequireAccountType} 控制），
 * 提供全量商品查询与强制下架能力。</p>
 */
@RestController
@RequestMapping("/admin/goods")
@RequireAccountType(AccountType.ADMIN)
public class AdminGoodsController {

    @Autowired
    private GoodsService goodsService;

    /**
     * 管理员分页查询商品
     *
     * <p>可查看全部状态商品，支持按状态、下架来源、发布者、分类、关键词等筛选。</p>
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<GoodsResponse>> pageForAdmin(@Valid @ModelAttribute GoodsQueryRequest request) {
        return Result.success(goodsService.pageForAdmin(request));
    }

    /**
     * 管理员强制下架商品
     *
     * @param id 商品编号
     * @return 空响应
     */
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelfByAdmin(@PathVariable long id) {
        goodsService.offShelfByAdmin(id);
        return Result.success();
    }
}
