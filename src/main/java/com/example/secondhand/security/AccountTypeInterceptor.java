package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 账号类型权限拦截器
 *
 * <p>读取接口上的 {@link RequireAccountType} 注解，
 * 判断当前登录用户是否具有访问该接口所需的账号类型。</p>
 *
 * <p>未登录请求由 {@link LoginInterceptor} 处理，
 * 本拦截器主要负责已登录用户的角色校验。</p>
 */
@Component
public class AccountTypeInterceptor implements HandlerInterceptor {

    /**
     * 执行账号类型权限校验
     *
     * <p>优先读取方法上的 {@link RequireAccountType} 注解
     * 如果方法上没有注解，则继续读取 Controller 类上的注解</p>
     *
     * @param request 当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler 当前请求对应的处理器
     * @return 如果权限校验通过则返回 true
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        // 优先读取方法级别权限注解
        RequireAccountType annotation = handlerMethod.getMethodAnnotation(RequireAccountType.class);
        // 方法上没有注解时，读取 Controller 类级别权限注解
        if (annotation == null) {
            annotation = handlerMethod
                    .getBeanType()
                    .getAnnotation(RequireAccountType.class);
        }

        /*
          方法和 Controller 类都没有权限注解，
          表示该接口不要求指定账号类型。
         */
        if (annotation == null) {
            return true;
        }

        // 获取当前登录用户
        LoginUser loginUser = UserContext.requireLogin();

        // 校验用户账号类型和注解要求的类型是否一致
        boolean allowed = false;
        for (AccountType type : annotation.value()) {
            if (type == loginUser.getAccountType()) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw new BusinessException(403, "无权访问该接口");
        }

        return true;
    }
}
