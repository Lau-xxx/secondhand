package com.example.secondhand.websocket;

import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.ChatConstants;
import com.example.secondhand.dto.request.ChatSendRequest;
import com.example.secondhand.dto.response.ChatMessageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.TokenService;
import com.example.secondhand.service.ChatService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import org.apache.ibatis.javassist.bytecode.annotation.StringMemberValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/**
 * 聊天 WebSocket 消息处理器
 *
 * <p>负责接收客户端消息、识别消息类型、调用聊天 Service，
 * 并将保存后的消息推送给接收者。</p>
 */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ChatService chatService;

    @Autowired
    private WebSocketSessionManager sessionManager;

    @Autowired
    private TokenService tokenService;

    /**
     * WebSocket 连接建立后的处理逻辑
     *
     * @param session 新建立的 WebSocket Session
     * @throws Exception 发送连接成功消息时可能发生的异常
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception  {
        // 从 session 的属性中读取握手阶段放入的 userId
        Long userId = getUserId(session);
        if (userId == null) { // 说明这个连接没有有效用户身份
            // 关闭连接。POLICY_VIOLATION 表示策略违规，常用于鉴权失败
            session.close(CloseStatus.POLICY_VIOLATION);
            return; // 关闭后直接结束方法
        }

        // 把用户 ID 和当前 WebSocket 会话注册到会话管理器中。之后可以通过用户 ID 找到对应连接并推送消息
        sessionManager.register(userId, session);
        // 向当前连接发送一条成功响应
        sendToSession(
                session,
                ChatSocketResponse.success(
                        ChatConstants.WS_TYPE_CONNECTED,
                        null,
                        Map.of("userId", userId) // 创建不可变 Map
                )
        );
    }

    /**
     * 处理客户端发送的文本消息
     *
     * @param session 当前 WebSocket Session
     * @param message 客户端文本消息
     */
    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) {
        String requestId = null;
        try {
            // 每次业务消息都重新校验 token，防止 token 过期、账号被踢后旧连接继续使用
            LoginUser loginUser = authenticateConnection(session);
            // Jackson 反序列化客户端 JSON 为`ChatSocketRequest`
            ChatSocketRequest request = objectMapper.readValue(message.getPayload(), ChatSocketRequest.class);

            if (request == null || request.getType() == null) {
                throw new BusinessException(400, "消息类型不能为空");
            }

            // 从请求中取出客户端生成的请求 ID。后续发送 ACK 或错误响应时会带上这个 ID，方便客户端匹配是哪条请求
            requestId = request.getRequestId();

            String type = request.getType().trim().toUpperCase(Locale.ROOT);

            switch (type) {
                // 普通发送聊天消息，调用 handleSend
                case ChatConstants.WS_TYPE_SEND -> handleSend(session, request, loginUser);
                // 标记已读，调用 handleRead
                case ChatConstants.WS_TYPE_READ -> handleRead(session, request, loginUser);
                // 应用层心跳，调用 handlePing
                case ChatConstants.WS_TYPE_PING -> handlePing(session, request);
                // 未知类型，抛出异常
                default -> throw new BusinessException(400, "不支持的 WebSocket 消息类型");
            }
        } catch (BusinessException e) { //  业务异常
            sendError(session, requestId, e.getCode(), e.getMessage());
        } catch (JsonProcessingException e) { // JSON 解析异常
            sendError(session, requestId, 400, "消息格式错误");
        } catch (JwtException | IllegalArgumentException e) { // JWT 或参数异常
            sendError(session, requestId, 401, "登录状态已失效");
        } catch (Exception e) { // 其他异常
            sendError(session, requestId, 500, "聊天消息处理失败");
        }
    }

    /**
     * 处理连接传输异常
     *
     * @param session 当前 WebSocket Session
     * @param exception 传输异常
     */
    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception
    ) {
        // 从会话管理器中注销该 session
        sessionManager.unregister(session);
        // 尝试以服务器错误状态关闭连接
        closeQuitely(session, CloseStatus.SERVER_ERROR);
    }

    /**
     * 处理连接关闭
     *
     * @param session 当前 WebSocket Session
     * @param status  关闭状态
     */
    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {
        // 清理会话映射，防止内存泄漏或向已关闭连接发送消息
        sessionManager.unregister(session);
    }

    /**
     * 判断是否支持接收分片 WebSocket 消息。
     *
     * <p>返回 {@code false} 表示当前处理器只接收完整消息，
     * Spring 会在消息接收完整后再调用消息处理方法。</p>
     *
     * @return 当前处理器不支持分片消息，固定返回 {@code false}
     */
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 处理普通发送消息
     *
     * @param session   当前 WebSocket Session
     * @param request   WebSocket 请求
     * @param loginUser 当前登录用户
     */
    private void handleSend(
            WebSocketSession session,
            ChatSocketRequest request,
            LoginUser loginUser
    ) {
        ChatSendRequest sendRequest = new ChatSendRequest();
        sendRequest.setReceiverId(request.getReceiverId());
        sendRequest.setGoodsId(request.getGoodsId());
        sendRequest.setContent(request.getContent());
        sendRequest.setMsgType(request.getMsgType());

        // 把消息保存到业务层，并返回 ChatMessageResponse
        ChatMessageResponse response = chatService.sendMessage(sendRequest, loginUser.getUserId());

        ChatSocketResponse ack = ChatSocketResponse.success(
                ChatConstants.WS_TYPE_ACK,  // 表示确认收到并处理成功
                request.getRequestId(),     // 原客户端的请求 ID，方便客户端匹配
                response                    // 保存后的消息详情
        );

        // 把 ACK 发给发送方
        sendToSession(session, ack);

        // 把消息推送给接收方
        sessionManager.sendTo(
                response.getReceiverId(),
                ChatSocketResponse.success(
                        ChatConstants.WS_TYPE_MESSAGE,
                        null,
                        response
                )
        );
    }

    /**
     * 处理已读消息
     *
     * @param session   当前 WebSocket Session
     * @param request   WebSocket 请求
     * @param loginUser 当前登录用户
     */
    private void handleRead(
            WebSocketSession session,
            ChatSocketRequest request,
            LoginUser loginUser
    ) {
        // 校验对方用户 ID 是否为空。如果为空，抛业务异常 400
        if (request.getPeerId() == null) {
            throw new BusinessException(400, "对方用户编号不能为空");
        }

        // 标记当前用户与对方之间的消息为已读
        chatService.markRead(request.getPeerId(), loginUser.getUserId());

        sendToSession(
                session,
                ChatSocketResponse.success(
                        ChatConstants.WS_TYPE_ACK,
                        request.getRequestId(),
                        Map.of("peerId", request.getPeerId()) // 告诉客户端已读操作对应的对方用户
                )
        );
    }

    /**
     * 处理应用层心跳
     *
     * @param session 当前 WebSocket Session
     * @param request WebSocket 请求
     */
    private void handlePing(
            WebSocketSession session,
            ChatSocketRequest request
    ) {
        sendToSession(
                session,
                ChatSocketResponse.success(
                        ChatConstants.WS_TYPE_PONG,
                        request.getRequestId(),
                        null
                )
        );
    }

    /**
     * 重新校验当前连接的 Access Token
     *
     * <p>握手成功后，每次业务消息仍然重新检查 Redis 登录状态，
     * 这样用户退出登录或被禁用后，旧连接不会永久有效。</p>
     *
     * @param session 当前 WebSocket Session
     * @return 当前登录用户
     */
    private LoginUser authenticateConnection(WebSocketSession session) {
        Object tokenObject = session.getAttributes().get("accessToken");
        Object userIdObject = session.getAttributes().get("userId");

        if (!(tokenObject instanceof String token) || !(userIdObject instanceof Long userId)) {
            throw new BusinessException(401, "WebSocket身份无效");
        }

        LoginUser loginUser = tokenService.authenticateAccessToken(token);

        if (loginUser.getAccountType() != AccountType.USER) {
            throw new BusinessException(403, "管理员不能使用普通用户聊天");
        }

        if (!userId.equals(loginUser.getUserId())) {
            throw new BusinessException(401, "WebSocket身份不匹配");
        }

        return loginUser;
    }

    /**
     * 从 WebSocket Session 属性中读取用户编号
     *
     * @param session WebSocket Session
     * @return 用户编号
     */
    private Long getUserId(WebSocketSession session) {
        Object userId = session.getAttributes().get("userId");
        return userId instanceof Long ? (Long) userId : null;
    }

    /**
     * 向当前连接发送响应帧
     *
     * @param session 当前 WebSocket Session
     * @param payload 响应对象
     */
    private void sendToSession(WebSocketSession session, ChatSocketResponse payload) {
        if (session == null || !session.isOpen()) {
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(payload);
            // 对当前 session 加锁，保证同一连接的消息串行发送
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) { // 如果发生 IOException，安静关闭连接
            closeQuitely(session, CloseStatus.SERVER_ERROR);
        }
    }

    /**
     * 向当前连接发送错误响应
     *
     * @param session   当前 WebSocket Session
     * @param requestId 客户端请求编号
     * @param code      错误码
     * @param message   错误信息
     */
    private void sendError(
            WebSocketSession session,
            String requestId,
            Integer code,
            String message
    ) {
        // 使用 ChatSocketResponse.error(requestId, code, message) 构造错误响应
        // 再通过 sendToSession 发送
        sendToSession(
                session,
                ChatSocketResponse.error(
                        requestId,
                        code,
                        message
                )
        );
    }

    /**
     * 安静关闭 WebSocket 连接
     *
     * @param session WebSocket Session
     * @param status  关闭状态
     */
    private void closeQuitely(WebSocketSession session, CloseStatus status) {
        try {
            if (session != null && session.isOpen()) {
                session.close(status);
            }
        } catch (IOException ignored) {
            // 关闭失败时由 afterConnectionClosed 完成连接清理。
        }
    }
}
