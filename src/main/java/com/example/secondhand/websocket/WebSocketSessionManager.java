package com.example.secondhand.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 连接管理器
 *
 * <p>维护用户编号和 WebSocket Session 之间的关系，
 * 支持一个用户同时打开多个浏览器窗口或多个设备。</p>
 */
@Component
public class WebSocketSessionManager {
    /**
     * 用户编号到多个 WebSocket 连接的映射
     * userId -> 用户所有WebSocket会话集合
     */
    private final Map<Long, Set<WebSocketSession>> userSessions =
            new ConcurrentHashMap<>();

    /**
     * WebSocket Session 编号到用户编号的映射
     * sessionId -> userId，反向映射，根据会话找到所属用户
     */
    private final Map<String, Long> sessionUsers =
            new ConcurrentHashMap<>();

    /**
     * JSON 序列化对象
     */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 注册一个用户连接
     *
     * @param userId  用户编号
     * @param session WebSocket Session
     */
    public void register(Long userId, WebSocketSession session) {
        if (userId == null || session == null) {
            return;
        }

        // 作用：解决原生 WebSocketSession非线程安全问题，多线程并发 send 消息不会报错
        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(
                session,
                10_000,
                512 * 1024
        );

        // 如果 userId 不存在，新建一个并发 Set；存在就直接取出 Set。然后把包装后的 safeSession 加入集合
        userSessions.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(safeSession);
        // 建立反向映射，保存会话 ID 对应的用户 ID，后面断开时使用
        sessionUsers.put(session.getId(), userId);
    }

    /**
     * 移除一个用户连接
     *
     * @param session 已关闭的 WebSocket Session
     */
    public void unregister(WebSocketSession session) {
        if (session == null) {
            return;
        }

        // // 根据session拿到sessionId
        String sessionId = session.getId();
        // // 删除反向映射，拿到userId
        Long userId = sessionUsers.remove(sessionId);
        if (userId == null) {
            return;
        }

        // 获取该用户全部会话
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null) {
            return;
        }

        // 在当前用户的会话集合中，删除 sessionId 和当前断开会话一致的那条 WebSocketSession
        sessions.removeIf(item -> sessionId.equals(item.getId()));

        // 如果用户所有会话都删光了，把userId从userSessions移除
        if (sessions.isEmpty()) {
            userSessions.remove(userId);
        }
    }

    /**
     * 向指定用户的所有在线连接发送消息
     *
     * @param userId 目标用户编号
     * @param payload 要发送的对象
     * @return 成功发送的连接数量
     */
    public int sendTo(Long userId, Object payload) {
        if (userId == null || payload == null) {
            return 0;
        }

        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return 0;
        }

        String json;
        try {
            // Jackson 序列化对象为 JSON 字符串；序列化失败直接返回 0
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            return 0;
        }

        int sentCount = 0;
        // `new ArrayList<>(sessions)`：拷贝一份集合再遍历。重要：防止遍历过程中其他线程增删 Set，触发并发修改异常
        for (WebSocketSession session : new ArrayList<>(sessions)) {
            // 会话已经关闭，调用 unregister 清理，跳过发送
            if(!session.isOpen()) {
                continue;
            }

            try {
                // 发送文本消息；发送成功`sentCount++`
                session.sendMessage(new TextMessage(json));
                sentCount++;
            } catch (IOException | IllegalStateException e) { // 发送抛出 IO / 状态异常：连接失效，调用 unregister 清理
                unregister(session);
            }
        }

        // 成功发送的终端数量（用户多端在线时，可能大于 1）
        return sentCount;
    }

    /**
     * 判断指定用户是否在线
     *
     * @param userId 用户编号
     * @return 存在至少一个打开的连接时返回 true
     */
    public boolean isOnline(Long userId) {
        if (userId == null) {
            return false;
        }

        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return false;
        }

        boolean online = false;
        // 只要任意一个会话是打开状态 → 用户在线 `online=true`
        for (WebSocketSession session : new ArrayList<>(sessions)) {
            if (session.isOpen()) {
                online = true;
            } else {
                unregister(session);
            }
        }

        return online;
    }

    /**
     * 获取当前在线用户编号集合
     *
     * @return 在线用户编号集合
     */
    public Set<Long> onlineUserIds() {
        if (userSessions.isEmpty()) {
            // 返回一个不可变的空 Set
            return Collections.emptySet();
        }

        return Set.copyOf(userSessions.keySet());
    }

    /**
     * 关闭指定用户的全部 WebSocket 连接
     *
     * @param userId 用户编号
     */
    public void closeUser(Long userId) {
        if (userId == null) {
            return;
        }

        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null) {
            return;
        }

        for (WebSocketSession session : new ArrayList<>(sessions)) {
            try {
                // 如果会话处于打开状态，调用`session.close(CloseStatus.NORMAL)`主动关闭 WebSocket 连接
                if (session.isOpen()) {
                    session.close(CloseStatus.NORMAL);
                }
            } catch (IOException ignored) {
                // 连接关闭失败时仍然清理本地映射。
            } finally {
                unregister(session);
            }
        }
    }
}
