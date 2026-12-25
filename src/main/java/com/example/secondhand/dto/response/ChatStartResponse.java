package com.example.secondhand.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发起聊天会话响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatStartResponse {
    /**
     * 会话对方用户编号
     */
    private Long peerId;

    /**
     * 发起会话时关联的商品编号
     */
    private Long goodsId;

    /**
     * 本次请求是否新建了会话
     */
    private boolean created;

    /**
     * 新建会话时产生的首条消息
     *
     * <p>如果会话原来已经存在，该字段为空。</p>
     */
    private ChatMessageResponse firstMessage;
}
