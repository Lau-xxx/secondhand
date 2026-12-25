package com.example.secondhand.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天未读数量响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatUnreadResponse {
    /**
     * 当前用户总未读消息数量
     */
    private Long totalUnread;
}
