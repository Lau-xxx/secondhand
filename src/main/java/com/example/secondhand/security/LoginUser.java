package com.example.secondhand.security;

import com.example.secondhand.entity.SysAdmin;
import com.example.secondhand.entity.SysUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录会话用户信息
 *
 * <p>该类用于保存 Redis 会话中的身份信息，
 * 同时支持普通用户和管理员两种账号类型。</p>
 *
 * <p>对象中不保存密码等敏感信息。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    /** Redis 登录会话唯一标识 */
    private String sessionId;

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;

    /** 账号类型："USER" 或 "ADMIN" */
    private AccountType accountType;

    /** 管理员角色： admin 或 super_admin */
    private String adminRole;

    public static LoginUser from(SysUser user, String sessionId) {
        return new LoginUser(
                sessionId,
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getEmail(),
                user.getGender(),
                AccountType.USER,
                null
        );
    }

    public static LoginUser from(SysAdmin admin, String sessionId) {
        return new LoginUser(
                sessionId,
                admin.getId(),
                admin.getUsername(),
                admin.getNickname(),
                admin.getAvatar(),
                null,
                null,
                null,
                AccountType.ADMIN,
                admin.getRole()
        );
    }

}
