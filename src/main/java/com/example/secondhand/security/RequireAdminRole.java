package com.example.secondhand.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 管理员角色访问限制注解
 *
 * <p>用于标记只有指定管理员角色才能访问的
 * Controller 或 Controller 方法。</p>
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAdminRole {
    /**
     * 配置允许访问接口的管理员角色
     *
     * @return 允许访问的管理员角色数组
     */
    AdminRole[] value();
}
