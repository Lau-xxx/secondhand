package com.example.secondhand.security;

/**
 * 管理员角色枚举
 *
 * <p>用于统一管理普通管理员和超级管理员的角色值，
 * 避免在业务代码中重复书写角色字符串。</p>
 */
public enum AdminRole {
    /**
     * 普通管理员。
     */
    ADMIN("admin"),

    /**
     * 超级管理员。
     */
    SUPER_ADMIN("super_admin");

    /**
     * 保存到数据库中的角色值。
     */
    private final String value;

    /**
     * 创建管理员角色枚举
     *
     * @param value 数据库中的角色值
     */
    AdminRole(String value) {
        this.value = value;
    }

    /**
     * 获取数据库角色值
     *
     * @return admin 或 super_admin
     */
    public String getValue() {
        return value;
    }

    /**
     * 判断数据库角色值是否与当前枚举相同
     *
     * @param role 数据库中的角色值
     * @return 相同返回 true，否则返回 false
     */
    public boolean matches(String role) {
        return value.equalsIgnoreCase(role);
    }

    /**
     * 根据数据库角色值获取枚举
     *
     * @param value 数据库中的角色值
     * @return 对应的管理员角色
     * @throws IllegalArgumentException 角色值不受支持时抛出
     */
    public static AdminRole fromValue(String value) {
        if (value != null) {
            // 取出 AdminRole 全部枚举，逐个拿出来放到 role 变量
            for (AdminRole role : values()) {
                // role 就是当前循环到的那个枚举对象
                if (role.matches(value.trim())) {
                    return role;
                }
            }
        }
        throw new IllegalArgumentException("管理员角色参数错误");
    }
}