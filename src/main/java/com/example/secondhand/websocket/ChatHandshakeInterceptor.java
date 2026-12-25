package com.example.secondhand.websocket;

import com.example.secondhand.common.BusinessException;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.TokenService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * 聊天 WebSocket 握手拦截器
 *
 * <p>浏览器原生 WebSocket 不方便设置 Authorization 请求头，
 * 因此当前实现从握手 URL 的 token 参数中读取 Access Token。</p>
 */
@Component
public class ChatHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private TokenService tokenService;

    /**
     * WebSocket 握手前的身份校验
     *
     * @param request    HTTP 握手请求
     * @param response   HTTP 握手响应
     * @param wsHandler  WebSocket 处理器
     * @param attributes 需要传递到 WebSocket Session 的属性
     * @return 鉴权成功返回 true，否则返回 false
     */
    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        // 从请求 URL 的查询参数拿 token，例如 `ws://xxx/chat?token=xxxx`
        String token = UriComponentsBuilder
                .fromUri(request.getURI())
                .build()
                .getQueryParams()
                .getFirst("token"); // 获取 url 上第一个名为 token 的参数

        // 判断 token 为空 / 空白串 → 直接返回 false，拒绝握手，WebSocket 连接建立失败
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            // 调用 tokenService 校验 token：校验 JWT 签名、是否过期，解析 token，返回封装好的登录用户对象 `LoginUser`
            LoginUser loginUser = tokenService.authenticateAccessToken(token);
            // 身份类型校验：只允许普通`USER`账号建立 ws 聊天连接，管理员 / 其他账号直接拦截
            if (loginUser.getAccountType() != AccountType.USER) {
                return false;
            }

            // 鉴权成功，把用户信息存入`attributes`
            attributes.put("userId", loginUser.getUserId());
            attributes.put("sessionId", loginUser.getSessionId());
            attributes.put("accessToken", token);
            attributes.put("loginUser", loginUser);

            return true;
        } catch (BusinessException | JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * WebSocket 握手完成回调
     *
     * @param request    HTTP 握手请求
     * @param response   HTTP 握手响应
     * @param wsHandler  WebSocket 处理器
     * @param exception  握手过程中的异常
     */
    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception
    ) {
        // 当前不需要额外处理
    }
}
