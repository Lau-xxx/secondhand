package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.*;
import com.example.secondhand.dto.response.AdminManageResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.AdminRole;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.security.RequireAdminRole;
import com.example.secondhand.service.SysAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台管理员管理控制器
 *
 * <p>负责管理员账号的查询、创建、资料修改、
 * 角色修改、状态修改、密码重置和逻辑删除。</p>
 *
 * <p>管理员账号管理属于高风险操作，
 * 所有接口只允许超级管理员访问。</p>
 */
@RestController
@RequestMapping("/admin/admin")
@RequireAccountType(AccountType.ADMIN)
@RequireAdminRole(AdminRole.SUPER_ADMIN)
public class AdminAdminController {
    @Autowired
    private SysAdminService sysAdminService;

    /**
     * 分页查询管理员
     *
     * @param request 管理员查询条件
     * @return 管理员分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<AdminManageResponse>> page(@Valid @ModelAttribute AdminQueryRequest request) {
        return Result.success(sysAdminService.pageForAdmin(request));
    }

    /**
     * 查询管理员详情
     *
     * @param id 管理员编号
     * @return 管理员详细信息
     */
    @GetMapping("/{id}")
    public Result<AdminManageResponse> detail(@PathVariable Long id) {
        return Result.success(sysAdminService.getForAdmin(id));
    }

    /**
     * 创建管理员账号
     *
     * <p>管理员不能自行注册，只能由超级管理员创建。</p>
     *
     * @param request 管理员创建参数
     * @return 空响应
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody AdminCreateRequest request) {
        sysAdminService.create(request);
        return Result.success();
    }

    /**
     * 修改管理员基本资料
     *
     * <p>该接口只修改管理员昵称和头像，
     * 不修改用户名、密码、角色和状态。</p>
     *
     * @param id 管理员编号
     * @param request 管理员资料修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AdminUpdateRequest request) {
        sysAdminService.updateByAdmin(id, request);
        return Result.success();
    }

    /**
     * 修改管理员角色
     *
     * <p>只能在 {@code admin} 和 {@code super_admin}
     * 两个角色之间切换。</p>
     *
     * @param id 管理员编号
     * @param request 管理员角色参数
     * @return 空响应
     */
    @PutMapping("/{id}/role")
    public Result<Void> updateRole(@PathVariable Long id, @Valid @RequestBody AdminRoleRequest request) {
        sysAdminService.updateRole(id, request);
        return Result.success();
    }

    /**
     * 修改管理员账号状态
     *
     * <p>状态为0表示正常，状态为1表示禁用。
     * 禁用管理员后，其旧登录会话会立即失效。</p>
     *
     * @param id 管理员编号
     * @param request 管理员状态参数
     * @return 空响应
     */
     @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody AdminStatusRequest request) {
         sysAdminService.updateStatus(id, request);
         return Result.success();
     }

    /**
     * 重置管理员密码
     *
     * <p>重置成功后，该管理员原有登录会话会立即失效。</p>
     *
     * @param id 管理员编号
     * @param request 管理员密码参数
     * @return 空响应
     */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody AdminResetPasswordRequest request) {
        sysAdminService.resetPassword(id, request);
        return Result.success();
    }

    /**
     * 逻辑删除管理员
     *
     * <p>不能删除当前登录管理员，
     * 也不能删除系统中最后一个正常超级管理员。</p>
     *
     * @param id 管理员编号
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysAdminService.deleteByAdmin(id);
        return Result.success();
    }
}
