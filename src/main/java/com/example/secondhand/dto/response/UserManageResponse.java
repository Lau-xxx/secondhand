package com.example.secondhand.dto.response;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.example.secondhand.entity.SysUser;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台普通用户管理响应对象
 *
 * <p>只向管理员返回允许公开的用户资料，
 * 不返回密码、逻辑删除标记和登录会话信息。</p>
 */
@Data
@Builder
public class UserManageResponse {
    /** 用户编号 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 用户昵称 */
    private String nickname;

    /** 用户头像地址 */
    private String avatar;

    /** 手机号码 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 性别：0未知，1男，2女 */
    private Integer gender;

    /** 账号状态：0正常，1禁用 */
    private Integer status;

    /** 最近一次登录时间 */
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /**
     * 将普通用户实体转换成后台响应对象
     *
     * @param user 普通用户实体
     * @return 后台普通用户响应对象
     */
    public static UserManageResponse from(SysUser user) {
        return UserManageResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .email(user.getEmail())
                .gender(user.getGender())
                .status(user.getStatus())
                .lastLoginTime(user.getLastLoginTime())
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .build();
    }
}
