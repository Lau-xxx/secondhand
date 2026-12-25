package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录状态拦截器
 *
 * 判断当前请求是否已经登录，
 * 未登录用户不能访问受保护接口。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 登录状态预处理
     * @param request
     * @param response
     * @param handler
     * @return
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (UserContext.get() == null) {
            throw new BusinessException(401, "请先登录");
        }

        return true;
    }

}
