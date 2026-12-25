package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Chat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息响应对象
 *
 * <p>用于 REST 接口和 WebSocket 推送，
 * 不直接向前端暴露数据库实体对象。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {
    /**
     * 消息编号
     */
    private Long id;

    /**
     * 发送者编号
     */
    private Long senderId;

    /**
     * 接收者编号
     */
    private Long receiverId;

    /**
     * 关联商品编号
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
     * 是否已读
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 将聊天实体转换为响应对象
     *
     * @param chat 聊天消息实体
     * @return 聊天消息响应对象
     */
    public static ChatMessageResponse from(Chat chat) {
        if (chat == null) {
            return null;
        }

        return new ChatMessageResponse(
                chat.getId(),
                chat.getSenderId(),
                chat.getReceiverId(),
                chat.getGoodsId(),
                chat.getContent(),
                chat.getMsgType(),
                chat.getIsRead(),
                chat.getCreateTime()
        );
    }
}
