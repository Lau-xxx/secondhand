package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员角色权限拦截器
 *
 * <p>读取接口上的 {@link RequireAdminRole} 注解，
 * 判断当前登录管理员是否拥有相应角色。</p>
 */
@Component
public class AdminRoleInterceptor implements HandlerInterceptor {
    /**
     * 执行管理员角色权限校验
     *
     * <p>优先读取方法上的注解；方法没有注解时，
     * 再读取 Controller 类上的注解。</p>
     *
     * @param request 当前请求
     * @param response 当前响应
     * @param handler 当前请求对应的处理器
     * @return 校验通过返回 true
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 判断 handler 是否是 HandlerMethod
        // handler 代表本次请求对应的处理器。
        // 如果不是 HandlerMethod，说明不是调用Controller接口（比如静态资源），直接放行 return true
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 获取 @RequireAdminRole 注解，优先【方法上】的注解
        RequireAdminRole annotation = handlerMethod.getMethodAnnotation(RequireAdminRole.class);

        // 如果方法上没有注解，再去【Controller类】上找注解
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequireAdminRole.class);
        }

        // 类和方法上都没有 @RequireAdminRole，不需要管理员权限，直接放行
        if (annotation == null) {
            return true;
        }

        // 拿到当前上下文登录用户信息，没有登录会直接抛出异常（UserContext.requireLogin()）
        LoginUser loginUser = UserContext.requireLogin();

        // 判断账号类型必须是 ADMIN（管理员账号），普通用户直接403
        if (loginUser.getAccountType() != AccountType.ADMIN) {
            throw new BusinessException(403, "只有管理员可以访问该接口");
        }

        // 遍历注解里允许的角色列表，匹配当前管理员角色
        for (AdminRole allowedRole : annotation.value()) {
            if (allowedRole.matches(loginUser.getAdminRole())) {
                // 匹配成功，权限校验通过，放行接口
                return true;
            }
        }

        // 循环走完，没有匹配到允许角色 → 权限不足，抛出403异常
        throw new BusinessException(403, "管理员权限不足");
    }
}
