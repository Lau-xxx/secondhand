package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 超级管理员修改管理员基本资料请求参数
 *
 * <p>该对象只修改昵称和头像。角色、状态和密码
 * 分别通过独立接口修改。</p>
 */
@Data
public class AdminUpdateRequest {
    /** 管理员昵称。 */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /** 管理员头像地址。 */
    @Size(max = 255, message = "头像地址不能超过255个字符")
    private String avatar;
}
