package com.example.secondhand.service.impl;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.ChatConstants;
import com.example.secondhand.constant.GoodsConstants;
import com.example.secondhand.dto.request.ChatHistoryQueryRequest;
import com.example.secondhand.dto.request.ChatSendRequest;
import com.example.secondhand.dto.request.ChatStartRequest;
import com.example.secondhand.dto.response.ChatMessageResponse;
import com.example.secondhand.dto.response.ChatSessionResponse;
import com.example.secondhand.dto.response.ChatStartResponse;
import com.example.secondhand.entity.Chat;
import com.example.secondhand.entity.Goods;
import com.example.secondhand.entity.SysUser;
import com.example.secondhand.mapper.ChatMapper;
import com.example.secondhand.mapper.GoodsMapper;
import com.example.secondhand.mapper.SysUserMapper;
import com.example.secondhand.service.ChatService;
import com.example.secondhand.websocket.WebSocketSessionManager;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 聊天业务实现类
 *
 * <p>负责聊天业务规则校验和聊天记录持久化。</p>
 */
@Service
public class ChatServiceImpl extends ServiceImpl<ChatMapper, Chat> implements ChatService{

    /**
     * 首次发起聊天时使用的默认消息
     */
    private static final String DEFAULT_START_CONTENT =
            "我对这个商品感兴趣，想了解一下。";

    @Autowired
    private ChatMapper chatMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private WebSocketSessionManager sessionManager;

    /**
     * 从商品详情页发起聊天会话
     *
     * <p>如果买家和卖家之间已经存在聊天记录，
     * 则不重复创建首条消息；此时商品在售校验不再作为继续聊天的限制。</p>
     *
     * @param request 发起会话请求
     * @param buyerId 当前登录用户编号
     * @return 发起会话结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatStartResponse startConversation(ChatStartRequest request, Long buyerId) {
        // 参数基础校验
        if (request == null || request.getGoodsId() == null) {
            throw new BusinessException(400, "商品编号不能为空");
        }
        if (buyerId == null) {
            throw new BusinessException(401, "请先登录");
        }

        // 商品有效性校验
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        if (goods == null || Objects.equals(goods.getDelFlag(), 1)) {
            throw new BusinessException(400, "商品不存在");
        }

        // 卖家校验
        Long sellerId = goods.getUserId();
        if (sellerId == null) {
            throw new BusinessException(400, "商品卖家不存在");
        }

        if (Objects.equals(buyerId, sellerId)) {
            throw new BusinessException(400, "不能联系自己发布的商品");
        }
        validateUserAvailable(sellerId);

        // 判断会话是否已存在（关键逻辑）
        boolean exists = chatMapper.existsConversation(buyerId, sellerId) > 0;
        if (exists) {
            return new ChatStartResponse(
                    sellerId,
                    request.getGoodsId(),
                    false,
                    null
            );
        }

        // 首次会话才校验在售状态
        if (!Objects.equals(goods.getStatus(), GoodsConstants.STATUS_ON_SALE)) {
            throw new BusinessException(400, "只能从在售商品发起聊天");
        }

        // 构造并插入首条消息
        String content = normalizeTextContent(request.getContent());
        Chat chat = new Chat();
        chat.setSenderId(buyerId);
        chat.setReceiverId(goods.getUserId());
        chat.setGoodsId(goods.getId());
        chat.setContent(content);
        chat.setMsgType(ChatConstants.MSG_TYPE_TEXT); // 首条消息固定为文本
        chat.setIsRead(0);

        if (chatMapper.insert(chat) != 1) {
            throw new BusinessException(500, "发起聊天失败");
        }

        ChatMessageResponse firstMessage = ChatMessageResponse.from(chat);

        return new ChatStartResponse(
                sellerId,
                request.getGoodsId(),
                true,
                firstMessage
        );
    }

    /**
     * 发送普通聊天消息
     *
     * <p>普通消息不负责第一次建立会话。
     * 如果双方没有任何历史消息，必须先通过商品详情页的发起会话接口建立会话。</p>
     *
     * @param request 发送消息请求
     * @param senderId 当前发送者编号
     * @return 保存后的消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageResponse sendMessage(ChatSendRequest request, Long senderId) {
        // 参数校验
        if (senderId == null) {
            throw new BusinessException(401, "登录状态无效");
        }
        if (request == null || request.getReceiverId() == null) {
            throw new BusinessException(400, "接收者不能为空");
        }
        Long receiverId = request.getReceiverId();
        if (Objects.equals(senderId, receiverId)) {
            throw new BusinessException(400, "不能给自己发送消息");
        }
        validateUserAvailable(senderId);
        validateUserAvailable(receiverId);

        // 会话存在性校验
        boolean exists = chatMapper.existsConversation(senderId, receiverId) > 0;
        if (!exists) {
            throw new BusinessException(400, "请先从商品详情页发起聊天");
        }

        // 消息类型处理
        Integer msgType = request.getMsgType();
        if (msgType == null) {
            msgType = ChatConstants.MSG_TYPE_TEXT; // 默认文本
        }
        validateMessageType(msgType); // 只允许文本或图片

        // 内容校验与规范化
        String content = normalizeMessageContent(request.getContent(), msgType);

        // 可选商品关联校验
        if (request.getGoodsId() != null) {
            validateGoodsExists(request.getGoodsId());
        }

        Chat chat = new Chat();
        chat.setSenderId(senderId);
        chat.setReceiverId(receiverId);
        chat.setGoodsId(request.getGoodsId());
        chat.setContent(content);
        chat.setMsgType(msgType);
        chat.setIsRead(0);

        if (chatMapper.insert(chat) != 1) {
            throw new BusinessException(500, "发送消息失败");
        }

        return ChatMessageResponse.from(chat);
    }

    /**
     * 查询双方聊天历史
     *
     * @param request 查询条件
     * @param userId 当前登录用户编号
     * @return 按时间正序排列的消息列表
     */
    @Override
    public List<ChatMessageResponse> getHistory(ChatHistoryQueryRequest request, Long userId) {
        // 参数校验
        if (request == null || request.getPeerId() == null) {
            throw new BusinessException(400, "对方用户编号不能为空");
        }
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (Objects.equals(userId, request.getPeerId())) {
            throw new BusinessException(400, "不能查询与自己的聊天");
        }

        // 分页参数处理
        Integer size = request.getSize();
        if (size == null) {
            size = 20;
        }
        if (size < 1 || size > 50) {
            throw new BusinessException(400, "查询数量必须在1到50之间");
        }

        // 游标分页查询
        List<Chat> chats = chatMapper.selectHistory(
                userId,
                request.getPeerId(),
                request.getBeforeId(),
                size
        );
        Collections.reverse(chats);

        return chats.stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    /**
     * 查询当前用户的会话列表
     *
     * @param userId 当前登录用户编号
     * @return 会话列表
     */
    @Override
    public List<ChatSessionResponse> getSessionList(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        // 通过 SQL 聚合每个聊天对象的最后一条消息、未读数等
        List<ChatSessionResponse> sessions = chatMapper.selectSessionList(userId);

        for (ChatSessionResponse session : sessions) {
            // 在内存/Redis里查询对方是否在线，把状态注入到 DTO
            session.setOnline(sessionManager.isOnline(session.getPeerId()));
        }

        return sessions;
    }

    /**
     * 将对方发来的消息标记为已读
     *
     * @param peerId 对方用户编号
     * @param userId 当前登录用户编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long peerId, Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (peerId == null) {
            throw new BusinessException(400, "对方用户编号不能为空");
        }
        if (Objects.equals(userId, peerId)) {
            throw new BusinessException(400, "不能标记自己的消息");
        }

        chatMapper.markRead(userId, peerId);
    }

    /**
     * 查询当前用户总未读消息数量
     *
     * @param userId 当前登录用户编号
     * @return 总未读数量
     */
    @Override
    public Long getUnreadCount(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        Long count = chatMapper.countUnread(userId);
        return count == null ? 0L :count;
    }

    /**
     * 校验用户是否存在且处于正常状态
     *
     * @param userId 用户编号
     */
    private void validateUserAvailable(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || Objects.equals(user.getDelFlag(), 1)) {
            throw new BusinessException(400, "用户不存在");
        }
        if (Objects.equals(user.getStatus(), 1)) {
            throw new BusinessException(403, "用户已被禁用");
        }
    }

    /**
     * 校验商品是否存在
     *
     * @param goodsId 商品编号
     */
    private void validateGoodsExists(Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null || Objects.equals(goods.getDelFlag(), 1)) {
            throw new BusinessException(400, "关联商品不存在");
        }
    }

    /**
     * 校验消息类型是否合法
     *
     * @param msgType 消息类型
     */
    private void validateMessageType(Integer msgType) {
        if (!Objects.equals(msgType, ChatConstants.MSG_TYPE_TEXT)
            && !Objects.equals(msgType, ChatConstants.MSG_TYPE_IMAGE)) {
            throw new BusinessException(400, "消息类型不合法");
        }
    }

    /**
     * 规范化首次发起聊天时的文本内容
     *
     * @param content 客户端提交的内容
     * @return 处理后的文本内容
     */
    private String normalizeTextContent(String content) {
        if (!StringUtils.hasText(content)) {
            return DEFAULT_START_CONTENT;
        }

        String normalized = content.trim();
        if (normalized.length() > ChatConstants.MAX_CONTENT_LENGTH) {
            throw new BusinessException(400, "消息内容不能超过1000个字符");
        }

        return normalized;
    }

    /**
     * 校验并规范化普通消息内容
     *
     * @param content 消息内容
     * @param msgType 消息类型
     * @return 规范化后的消息内容
     */
    private String normalizeMessageContent(String content, Integer msgType) {
        if (!StringUtils.hasText(content)) {
            throw new BusinessException(400, "消息内容不能为空");
        }

        String normalized = content.trim();
        if (normalized.length() > ChatConstants.MAX_CONTENT_LENGTH) {
            throw new BusinessException(400, "消息内容不能超过1000个字符");
        }
        if (Objects.equals(msgType, ChatConstants.MSG_TYPE_IMAGE)
            && !normalized.startsWith("/files/")) {
            throw new BusinessException(400, "图片消息必须使用系统上传后的图片地址");
        }

        return normalized;
    }
}
