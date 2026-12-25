package com.example.secondhand.dto.response;

import com.example.secondhand.entity.SysAdmin;
import com.example.secondhand.entity.SysUser;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import lombok.Builder;
import lombok.Data;

/**
 * 当前登录用户信息响应对象。
 *
 * <p>用于向前端返回用户的非敏感资料，
 * 包括账号类型和管理员角色信息。</p>
 */
@Data
@Builder
public class UserInfoResponse {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;
    private AccountType accountType;
    private String adminRole;

    public static UserInfoResponse from(SysUser user) {
        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .email(user.getEmail())
                .gender(user.getGender())
                .accountType(AccountType.USER)
                .adminRole(null)
                .build();
    }

    public static UserInfoResponse from(SysAdmin admin) {
        return UserInfoResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getNickname())
                .avatar(admin.getAvatar())
                .accountType(AccountType.ADMIN)
                .adminRole(admin.getRole())
                .build();
    }

    public static UserInfoResponse from(LoginUser user) {
        return UserInfoResponse.builder()
                .id(user.getUserId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .email(user.getEmail())
                .gender(user.getGender())
                .accountType(user.getAccountType())
                .adminRole(user.getAdminRole())
                .build();
    }
}