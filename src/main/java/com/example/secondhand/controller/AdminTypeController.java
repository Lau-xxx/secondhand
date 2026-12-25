package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.TypeBatchDeleteRequest;
import com.example.secondhand.dto.request.TypeQueryRequest;
import com.example.secondhand.dto.request.TypeSaveRequest;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.TypeResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.TypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员商品分类管理接口
 */
@RestController
@RequestMapping("/admin/type")
@RequireAccountType(AccountType.ADMIN)
public class AdminTypeController {

    @Autowired
    private TypeService typeService;

    /**
     * 分页查询商品分类
     *
     * @param request 查询条件
     * @return 商品分类分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<TypeResponse>> page(@Valid @ModelAttribute TypeQueryRequest request) {
        return Result.success(typeService.pageForAdmin(request));
    }

    /**
     * 新增商品分类
     *
     * @param request 分类新增参数
     * @return 空响应
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody TypeSaveRequest request) {
        typeService.create(request);
        return Result.success();
    }

    /**
     * 修改商品分类
     *
     * @param id 分类编号
     * @param request 分类修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TypeSaveRequest request) {
        typeService.update(id, request);
        return Result.success();
    }

    /**
     * 批量逻辑删除商品分类
     *
     * <p>删除一条记录时，ids 数组中只传一个 id。</p>
     *
     * @param request 批量删除请求参数
     * @return 空响应
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@Valid @RequestBody TypeBatchDeleteRequest request) {
        typeService.batchDelete(request.getIds());
        return Result.success();
    }

    /**
     * 修改商品分类的显示状态
     *
     * @param id 分类编号
     * @param status 显示状态，0表示显示，1表示隐藏
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateDisplayStatus(@PathVariable Long id, @RequestParam Integer status) {
        typeService.updateDisplayStatus(id, status);
        return Result.success();
    }
}
