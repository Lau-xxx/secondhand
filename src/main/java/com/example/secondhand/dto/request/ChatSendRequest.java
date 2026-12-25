package com.example.secondhand.dto.request;

import lombok.Data;

/**
 * WebSocket 普通发送消息请求
 *
 * <p>该对象由 WebSocket 客户端提交。
 * senderId 不允许由客户端提交，发送者必须从 WebSocket 握手身份中取得。</p>
 */
@Data
public class ChatSendRequest {
    /**
     * 接收者用户编号
     */
    private Long receiverId;

    /**
     * 关联商品编号
     *
     * <p>建立会话后可以为空。</p>
     */
    private Long goodsId;

    /**
     * 消息内容
     *
     * <p>文本消息时保存文字，图片消息时保存图片 URL。</p>
     */
    private String content;

    /**
     * 消息类型
     *
     * <p>0表示文本，1表示图片。</p>
     */
    private Integer msgType;
}
