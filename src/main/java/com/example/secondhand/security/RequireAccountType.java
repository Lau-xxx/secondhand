package com.example.secondhand.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 账号类型访问限制注解（自定义注解）
 * 用于标记某个 Controller 或接口只允许指定类型的账号访问。
 */
@Target({ElementType.TYPE, ElementType.METHOD}) // 可以写在类、方法上
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAccountType {
    // 指定允许访问的账号类型（数组，可传多个）
    AccountType[] value();
}
