package com.example.secondhand.websocket;

import lombok.Data;

/**
 * WebSocket 客户端请求帧
 *
 * <p>不同 type 使用不同字段：
 *
 * <ul>
 *     <li>SEND：使用 receiverId、goodsId、content、msgType；</li>
 *     <li>READ：使用 peerId；</li>
 *     <li>PING：不需要其他字段。</li>
 * </ul>
 */
@Data
public class ChatSocketRequest {
    /**
     * 请求类型
     */
    private String type;

    /**
     * 客户端请求编号
     *
     * <p>用于前端将 ACK 与原始请求对应起来。</p>
     */
    private String requestId;

    /**
     * 接收者编号
     */
    private Long receiverId;

    /**
     * 商品编号
     */
    private Long goodsId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型
     */
    private Integer msgType;

    /**
     * 已读操作对应的对方用户编号
     */
    private Long peerId;
}
