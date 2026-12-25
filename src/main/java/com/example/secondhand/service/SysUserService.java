package com.example.secondhand.service;

import com.example.secondhand.dto.request.*;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.UserManageResponse;
import com.example.secondhand.entity.SysUser;
import org.springframework.stereotype.Service;

@Service
public interface SysUserService {

    /**
     * 根据用户名查询未逻辑删除的普通用户
     *
     * @param username 登录用户名
     * @return 普通用户实体，查询不到时返回 null
     */
    SysUser findByUserName(String username);

    /**
     * 注册普通用户
     *
     * @param request 用户注册请求参数
     */
    void register(RegisterRequest request);

    /**
     * 分页查询普通用户
     *
     * @param request 用户查询条件
     * @return 用户管理分页响应
     */
    PageResponse<UserManageResponse> pageForAdmin(UserQueryRequest request);

    /**
     * 查询普通用户详情
     *
     * @param id 用户编号
     * @return 用户管理响应对象
     */
    UserManageResponse getForAdmin(Long id);

    /**
     * 修改普通用户基本资料
     *
     * @param id 用户编号
     * @param request 用户修改请求参数
     */
    void updateByAdmin(Long id, UserUpdateRequest request);

    /**
     * 修改普通用户账号状态
     *
     * @param id 用户编号
     * @param request 用户状态请求参数
     */
    void updateStatusByAdmin(Long id, UserStatusRequest request);

    /**
     * 重置普通用户密码
     *
     * @param id 用户编号
     * @param request 重置密码请求参数
     */
    void resetPasswordByAdmin(Long id, UserResetPasswordRequest request);

    /**
     * 逻辑删除普通用户
     *
     * @param id 用户编号
     */
    void deleteByAdmin(Long id);
}
