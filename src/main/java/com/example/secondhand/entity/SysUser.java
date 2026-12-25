package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统普通用户实体类
 *
 * <p>对应数据库中的 {@code sys_user} 表，
 * 保存二手交易平台普通用户的账号和基本资料。</p>
 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 用户编号 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号 */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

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