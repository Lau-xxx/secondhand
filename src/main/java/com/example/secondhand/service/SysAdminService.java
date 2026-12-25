package com.example.secondhand.service;

import com.example.secondhand.dto.request.*;
import com.example.secondhand.dto.response.AdminManageResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.SysAdmin;
import org.springframework.stereotype.Service;

/**
 * 系统管理员业务接口
 *
 * <p>负责管理员账号查询以及管理员相关业务操作。</p>
 */

@Service
public interface SysAdminService {

    /**
     * 根据用户名查询未逻辑删除的管理员
     *
     * @param username 管理员用户名
     * @return 管理员实体，查询不到时返回 null
     */
    SysAdmin findByUsername(String username);

    /**
     * 分页查询管理员
     *
     * @param request 管理员查询条件
     * @return 管理员分页响应
     */
    PageResponse<AdminManageResponse> pageForAdmin(AdminQueryRequest request);

    /**
     * 查询管理员详情
     *
     * @param id 管理员编号
     * @return 管理员管理响应对象
     */
    AdminManageResponse getForAdmin(Long id);

    /**
     * 创建管理员
     *
     * @param request 管理员创建请求参数
     */
    void create(AdminCreateRequest request);

    /**
     * 修改管理员基本资料
     *
     * @param id 管理员编号
     * @param request 管理员修改请求参数
     */
    void updateByAdmin(Long id, AdminUpdateRequest request);

    /**
     * 修改管理员角色
     *
     * @param id 管理员编号
     * @param request 管理员角色请求参数
     */
    void updateRole(Long id, AdminRoleRequest request);

    /**
     * 修改管理员账号状态
     *
     * @param id 管理员编号
     * @param request 管理员状态请求参数
     */
    void updateStatus(Long id, AdminStatusRequest request);

    /**
     * 重置管理员密码
     *
     * @param id 管理员编号
     * @param request 管理员密码请求参数
     */
    void resetPassword(Long id, AdminResetPasswordRequest request);

    /**
     * 逻辑删除管理员
     *
     * @param id 管理员编号
     */
    void deleteByAdmin(Long id);
}
