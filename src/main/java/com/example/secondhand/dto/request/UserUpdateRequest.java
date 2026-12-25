package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员修改普通用户资料请求参数
 *
 * <p>该对象只允许修改普通资料，不允许修改用户编号、
 * 登录账号、密码、状态和创建时间。</p>
 */
@Data
public class UserUpdateRequest {
    /** 昵称 */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /** 头像 URL */
    @Size(max = 255, message = "头像地址不能超过255个字符")
    private String avatar;

    /** 手机号 */
    @Pattern(regexp = "^$|^[0-9+\\- ]{6,20}$", message = "手机号格式错误")
    private String phone;

    /** 邮箱 */
    @Email(message = "邮箱格式错误")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /** 性别：0未知 1男 2女 */
    @Min(value = 0, message = "性别参数错误")
    @Max(value = 2, message = "性别参数错误")
    private Integer gender;
}
