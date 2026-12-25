package com.example.secondhand.dto.response;

import lombok.Data;

/**
 * 聊天会话列表响应对象
 *
 * <p>当前项目把“一对用户”视为一个会话，
 * 不区分同一对用户之间的不同商品。</p>
 */
@Data
public class ChatSessionResponse {
    /**
     * 对方用户编号
     */
    private Long peerId;

    /**
     * 对方昵称
     */
    private String peerNickname;

    /**
     * 对方头像
     */
    private String peerAvatar;

    /**
     * 最后一条消息编号
     */
    private Long lastMessageId;

    /**
     * 最后一条消息内容
     */
    private String lastMessage;

    /**
     * 最后一条消息类型
     */
    private Integer lastMessageType;

    /**
     * 最后一条消息时间
     */
    private java.time.LocalDateTime lastMessageTime;

    /**
     * 当前会话未读数量
     */
    private Long unreadCount;

    /**
     * 对方当前是否在线
     */
    private boolean online;
}
