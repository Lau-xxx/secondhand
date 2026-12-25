package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 身份认证过滤器
 *
 * 从请求头中读取 JWT，校验令牌有效性，
 * 并将当前用户信息保存到 UserContext。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION = "Authorization";

    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private TokenService tokenService;

    /**
     * 核心过滤方法
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = resolveToken(request);
            if (token != null) {
                try {
                    // 校验 token，解析出登录用户信息
                    LoginUser loginUser = tokenService.authenticateAccessToken(token);
                    UserContext.set(loginUser);
                } catch (JwtException | IllegalArgumentException | BusinessException e) {
                    /*
                     * Token无效时不在Filter中直接写响应。
                     * 需要登录的接口由LoginInterceptor统一返回401。
                     * 公开接口仍然可以继续访问。
                     */
                }
            }
            // 无条件放行请求，无论有没有 token，token 是否合法，都会往后走
            filterChain.doFilter(request, response);
        } finally {
            // 清空 ThreadLocal，防止 ThreadLocal 内存泄漏、用户串号
            UserContext.clear();
        }
    }

    /**
     * 解析令牌
     * 功能：从请求头提取纯净 token
     */
    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader(AUTHORIZATION);
        // 如果请求头为空，或者不是 "Bearer" 开头,则返回空（没有携带 token）
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        // 截取字符串，删掉"Bearer"前缀
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        // 如果截取完剩下是空字符串，返回 null；否则返回纯净 token
        return token.isEmpty() ? null : token;
    }

}
