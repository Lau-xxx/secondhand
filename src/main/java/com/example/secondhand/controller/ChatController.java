package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.ChatHistoryQueryRequest;
import com.example.secondhand.dto.request.ChatStartRequest;
import com.example.secondhand.dto.response.ChatMessageResponse;
import com.example.secondhand.dto.response.ChatSessionResponse;
import com.example.secondhand.dto.response.ChatStartResponse;
import com.example.secondhand.dto.response.ChatUnreadResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.ChatService;
import com.example.secondhand.websocket.ChatSocketResponse;
import com.example.secondhand.websocket.WebSocketSessionManager;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天 REST 接口控制器
 *
 * <p>所有接口只允许普通用户访问。
 * WebSocket 负责实时传输，REST 接口负责会话列表、历史记录、已读和未读查询。</p>
 */
@RestController
@RequestMapping("/chat")
@RequireAccountType(AccountType.USER)
public class ChatController {
    @Autowired
    private ChatService chatService;

    @Autowired
    private WebSocketSessionManager sessionManager;

    /**
     * 从商品详情页发起聊天会话
     *
     * <p>接收者由后端根据商品发布者确定，
     * 前端不能自行提交接收者编号。</p>
     *
     * @param request 发起会话请求
     * @return 发起会话结果
     */
    @PostMapping("/start")
    public Result<ChatStartResponse> start(@Valid @RequestBody ChatStartRequest request) {
        Long buyerId = UserContext.getCurrentUserId();

        // 创建聊天会话（新建聊天记录、会话记录，生成会话 id，组装首条消息）
        ChatStartResponse response = chatService.startConversation(request, buyerId);

        // 取出会话创建后，服务端预生成的第一条消息
        ChatMessageResponse firstMessage = response.getFirstMessage();
        // 判断是否存在这条预置消息
        if (firstMessage != null) {
            sessionManager.sendTo( // 向指定用户`peerId`点对点推送消息
                    response.getPeerId(),
                    ChatSocketResponse.success(
                            "MESSAGE",
                            null,
                            firstMessage
                    )
            );
        }

        return Result.success(response);
    }

    /**
     * 查询当前用户的会话列表
     *
     * @return 会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSessionResponse>> sessions() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(chatService.getSessionList(userId));
    }

    /**
     * 查询与指定用户的聊天历史
     *
     * @param request 历史查询参数
     * @return 聊天历史消息
     */
    @GetMapping("/history")
    public Result<List<ChatMessageResponse>> history(@Valid @ModelAttribute ChatHistoryQueryRequest request) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(chatService.getHistory(request, userId));
    }

    /**
     * 将指定用户发来的消息标记为已读
     *
     * @param peerId 对方用户编号
     * @return 空响应
     */
    @PutMapping("/read/{peerId}")
    public Result<Void> read(@PathVariable Long peerId) {
        Long userId = UserContext.getCurrentUserId();
        chatService.markRead(peerId, userId);
        return Result.success();
    }

    /**
     * 查询当前用户总未读消息数量
     *
     * @return 未读消息数量
     */
    @GetMapping("/unread/count")
    public Result<ChatUnreadResponse> unreadCount() {
        Long userId = UserContext.getCurrentUserId();
        Long count = chatService.getUnreadCount(userId);
        return Result.success(new ChatUnreadResponse(count));
    }
}
