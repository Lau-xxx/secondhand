package com.example.secondhand.constant;

/**
 * 聊天模块常量
 *
 * <p>统一保存聊天消息类型和 WebSocket 消息类型，
 * 避免在 Controller、Service、WebSocket Handler 中直接散落魔法数字和字符串。</p>
 */
public final class ChatConstants {
    /**
     * 文本消息类型
     */
    public static final int MSG_TYPE_TEXT = 0;

    /**
     * 图片消息类型
     */
    public static final int MSG_TYPE_IMAGE = 1;

    /**
     * 普通文本消息的最大长度
     */
    public static final int MAX_CONTENT_LENGTH = 1000;

    /**
     * WebSocket 发送消息类型
     */
    public static final String WS_TYPE_SEND = "SEND";

    /**
     * WebSocket 已读消息类型
     */
    public static final String WS_TYPE_READ = "READ";

    /**
     * WebSocket 心跳请求类型
     */
    public static final String WS_TYPE_PING = "PING";

    /**
     * WebSocket 连接成功类型
     */
    public static final String WS_TYPE_CONNECTED = "CONNECTED";

    /**
     * WebSocket 新消息推送类型
     */
    public static final String WS_TYPE_MESSAGE = "MESSAGE";

    /**
     * WebSocket 消息保存成功应答类型
     */
    public static final String WS_TYPE_ACK = "ACK";

    /**
     * WebSocket 心跳响应类型
     */
    public static final String WS_TYPE_PONG = "PONG";

    /**
     * WebSocket 错误响应类型
     */
    public static final String WS_TYPE_ERROR = "ERROR";

    /**
     * 私有构造方法，禁止创建常量类对象
     */
    private ChatConstants() {

    }
}
