package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.UserQueryRequest;
import com.example.secondhand.dto.request.UserResetPasswordRequest;
import com.example.secondhand.dto.request.UserStatusRequest;
import com.example.secondhand.dto.request.UserUpdateRequest;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.UserManageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台普通用户管理控制器
 *
 * <p>负责管理员查询和管理普通用户，
 * 包括用户分页查询、详情查询、资料修改、状态修改、
 * 密码重置和逻辑删除。</p>
 *
 * <p>本控制器只允许管理员账号访问，
 * 普通用户不能调用这些接口。</p>
 */
@RestController
@RequestMapping("/admin/user")
@RequireAccountType(AccountType.ADMIN)
public class AdminUserController {
    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询普通用户
     *
     * @param request 用户查询条件
     * @return 普通用户分页数据
     */
    @GetMapping("/page")
    public Result<PageResponse<UserManageResponse>> page(@Valid @ModelAttribute UserQueryRequest request) {
        return Result.success(sysUserService.pageForAdmin(request));
    }

    /**
     * 查询普通用户详情
     *
     * @param id 用户编号
     * @return 普通用户详细信息
     */
    @GetMapping("/{id}")
    public Result<UserManageResponse> detail(@PathVariable Long id) {
        return Result.success(sysUserService.getForAdmin(id));
    }

    /**
     * 修改普通用户基本资料
     *
     * <p>该接口只修改昵称、头像、手机号、邮箱和性别，
     * 不修改用户名、密码和账号状态。</p>
     *
     * @param id 用户编号
     * @param request 用户资料修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        sysUserService.updateByAdmin(id, request);
        return Result.success();
    }

    /**
     * 修改普通用户账号状态
     *
     * <p>状态为0表示正常，状态为1表示禁用。
     * 禁用成功后，该用户的旧登录会话会被清除。</p>
     *
     * @param id 用户编号
     * @param request 用户状态参数
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        sysUserService.updateStatusByAdmin(id, request);
        return Result.success();
    }

    /**
     * 重置普通用户密码
     *
     * <p>密码重置成功后，该用户的全部旧登录会话会失效。</p>
     *
     * @param id 用户编号
     * @param request 重置密码参数
     * @return 空响应
     */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody UserResetPasswordRequest  request) {
        sysUserService.resetPasswordByAdmin(id, request);
        return Result.success();
    }

    /**
     * 逻辑删除普通用户
     *
     * <p>数据库记录不会被物理删除，
     * 只会将 {@code del_flag} 修改为1。</p>
     *
     * @param id 用户编号
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteByAdmin(id);
        return Result.success();
    }
}
