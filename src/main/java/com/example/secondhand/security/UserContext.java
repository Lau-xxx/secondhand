package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;

/**
 * 当前登录用户上下文
 * 使用 ThreadLocal 保存当前请求对应的登录用户
 */
public final class UserContext {

    /**
     * ThreadLocal 容器
     */
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    /**
     * 私有无参构造函数
     * 目的：禁止 new UserContext () 创建实例对象
     */
    private UserContext() {

    }

    /**
     * 存入登录用户
     * 功能：把登录用户对象放到当前请求线程的 ThreadLocal 中
     */
    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    /**
     * 获取登录用户(宽松)
     * @return
     */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * 必须登录校验（严格）
     * @return
     */
    public static LoginUser requireLogin() {
        LoginUser loginUser = HOLDER.get();

        if (loginUser == null) {
            throw new BusinessException(401, "请先登录");
        }

        return loginUser;
    }

    /**
     * 获取当前登录用户 ID
     */
    public static Long getCurrentUserId() {
        return requireLogin().getUserId();
    }

    /**
     * 清除数据
     * 作用：把当前线程 ThreadLocal 里面的数据删掉
     */
    public static void clear() {
        HOLDER.remove();
    }
}
