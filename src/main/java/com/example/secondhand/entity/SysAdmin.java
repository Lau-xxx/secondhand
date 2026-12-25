package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统管理员实体类
 *
 * <p>对应数据库中的 {@code sys_admin} 表，
 * 保存后台管理员账号、管理员角色和账号状态。</p>
 */
@Data
@TableName("sys_admin")
public class SysAdmin {

    /** 管理员编号 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 管理员登录账号 */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

    /** 管理员昵称 */
    private String nickname;

    /** 管理员头像地址 */
    private String avatar;

    /** 管理员角色：admin 或 super_admin */
    private String role;

    /** 账号状态：0正常，1禁用 */
    private Integer status;

    /** 逻辑删除标记：0存在，1删除 */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

    /** 最近一次登录时间 */
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}