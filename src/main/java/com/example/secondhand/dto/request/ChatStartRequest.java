package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发起聊天会话请求
 *
 * <p>第一次发起聊天时只提交商品编号，
 * 接收者由后端根据商品的发布者自动确定。</p>
 */
@Data
public class ChatStartRequest {
    /**
     * 商品编号
     *
     * <p>第一次发起会话必须关联一个商品。</p>
     */
    @NotNull(message = "商品编号不能为空")
    private Long goodsId;

    /**
     * 首条消息内容
     *
     * <p>为空时由后端使用默认问候语。</p>
     */
    @Size(max = 1000, message = "消息内容不能超过1000个字符")
    private String content;
}
