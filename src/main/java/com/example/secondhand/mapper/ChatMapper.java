package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.dto.response.ChatSessionResponse;
import com.example.secondhand.entity.Chat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天消息数据访问层
 *
 * <p>基础新增操作由 MyBatis-Plus BaseMapper 提供，
 * 历史消息、会话列表和未读统计使用自定义 SQL。</p>
 */
@Mapper
public interface ChatMapper extends BaseMapper<Chat> {
    /**
     * 查询两个用户之间是否已经建立过聊天会话
     *
     * @param userId  当前用户编号
     * @param peerId  对方用户编号
     * @return 存在聊天记录返回1，否则返回0
     */
    int existsConversation(
            @Param("userId") Long userId,
            @Param("peerId") Long peerId
    );

    /**
     * 查询当前用户的会话列表
     *
     * @param userId 当前用户编号
     * @return 会话列表
     */
    List<ChatSessionResponse> selectSessionList(@Param("userId") Long userId);

    /**
     * 查询双方聊天历史
     *
     * @param userId  当前用户编号
     * @param peerId  对方用户编号
     * @param beforeId 查询此编号之前的消息
     * @param size     查询数量
     * @return 历史消息实体列表
     */
    List<Chat> selectHistory(
            @Param("userId") Long userId,
            @Param("peerId") Long peerId,
            @Param("beforeId") Long beforeId,
            @Param("size") Integer size
    );

    /**
     * 将指定用户发来的未读消息标记为已读
     *
     * @param userId 当前用户编号
     * @param peerId 对方用户编号
     * @return 更新的消息数量
     */
    int markRead(
            @Param("userId") Long userId,
            @Param("peerId") Long peerId
    );

    /**
     * 查询当前用户总未读消息数量
     *
     * @param userId 当前用户编号
     * @return 未读消息数量
     */
    Long countUnread(@Param("userId") Long userId);
}
