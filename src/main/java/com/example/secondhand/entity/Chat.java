package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息
 */
@Data
@TableName("chat")
public class Chat {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发送者 id */
    private Long senderId;

    /** 接收者 id */
    private Long receiverId;

    /** 关联商品 id（可选） */
    private Long goodsId;

    /** 消息内容：文本 或 图片 URL */
    private String content;

    /** 消息类型：0文本 1图片 */
    private Integer msgType;

    /** 是否已读：0未读 1已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createTime;
}
