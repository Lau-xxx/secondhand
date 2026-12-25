package com.example.secondhand.service;

import com.example.secondhand.dto.request.ChatHistoryQueryRequest;
import com.example.secondhand.dto.request.ChatSendRequest;
import com.example.secondhand.dto.request.ChatStartRequest;
import com.example.secondhand.dto.response.ChatMessageResponse;
import com.example.secondhand.dto.response.ChatSessionResponse;
import com.example.secondhand.dto.response.ChatStartResponse;

import java.util.List;

/**
 * 聊天业务接口
 *
 * <p>负责发起会话、发送消息、查询历史、查询会话列表、
 * 标记已读和统计未读数量。</p>
 */
public interface ChatService {
    /**
     * 从商品详情页发起聊天会话
     *
     * <p>第一次建立会话时，接收者由商品发布者确定，
     * 不允许前端自行指定接收者。</p>
     *
     * @param request 发起会话请求
     * @param buyerId 当前登录用户编号
     * @return 发起会话结果
     */
    ChatStartResponse startConversation(ChatStartRequest request, Long buyerId);

    /**
     * 发送普通聊天消息
     *
     * <p>只有已经建立会话的用户对，才可以调用普通发送逻辑。
     * 第一次聊天必须先调用发起会话接口。</p>
     *
     * @param request 发送消息请求
     * @param senderId 当前发送者编号
     * @return 保存后的消息
     */
    ChatMessageResponse sendMessage(ChatSendRequest request, Long senderId);

    /**
     * 查询双方聊天历史
     *
     * @param request 查询条件
     * @param userId 当前登录用户编号
     * @return 历史消息列表
     */
    List<ChatMessageResponse> getHistory(ChatHistoryQueryRequest request, Long userId);

    /**
     * 查询当前用户的会话列表
     *
     * @param userId 当前登录用户编号
     * @return 会话列表
     */
    List<ChatSessionResponse> getSessionList(Long userId);

    /**
     * 将对方发来的消息标记为已读
     *
     * @param peerId 对方用户编号
     * @param userId 当前登录用户编号
     */
    void markRead(Long peerId, Long userId);

    /**
     * 查询当前用户总未读消息数量
     *
     * @param userId 当前登录用户编号
     * @return 总未读数量
     */
    Long getUnreadCount(Long userId);
}
