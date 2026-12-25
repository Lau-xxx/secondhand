package com.example.secondhand.dto.response;

import com.example.secondhand.entity.SysAdmin;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台管理员管理响应对象
 *
 * <p>用于向超级管理员返回管理员资料，
 * 不返回密码、逻辑删除标记和登录会话信息。</p>
 */
@Data
@Builder
public class AdminManageResponse {
    /** 管理员编号 */
    private Long id;

    /** 管理员登录账号 */
    private String username;

    /** 管理员昵称 */
    private String nickname;

    /** 管理员头像地址 */
    private String avatar;

    /** 管理员角色：admin 或 super_admin */
    private String role;

    /** 账号状态：0正常，1禁用 */
    private Integer status;

    /** 最近一次登录时间 */
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /**
     * 将管理员实体转换成后台响应对象
     *
     * @param admin 管理员实体
     * @return 后台管理员响应对象
     */
    public static AdminManageResponse from(SysAdmin admin) {
        return AdminManageResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getNickname())
                .avatar(admin.getAvatar())
                .role(admin.getRole())
                .status(admin.getStatus())
                .lastLoginTime(admin.getLastLoginTime())
                .createTime(admin.getCreateTime())
                .updateTime(admin.getUpdateTime())
                .build();
    }
}
