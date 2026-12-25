package com.example.secondhand.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 聊天历史查询请求
 *
 * <p>使用 beforeId 游标分页，
 * 避免聊天过程中新增消息导致传统页码分页出现重复或漏数据。</p>
 */
@Data
public class ChatHistoryQueryRequest {
    /**
     * 对方用户编号
     */
    @NotNull(message = "对方用户编号不能为空")
    private Long peerId;

    /**
     * 游标消息编号
     *
     * <p>为空时从最新消息开始查询；
     * 不为空时查询编号小于该值的更早消息。</p>
     */
    private Long beforeId;

    /**
     * 每次查询数量
     */
    @Min(value = 1, message = "每页至少查询1条信息")
    @Max(value = 50, message = "每页最多查询50条消息")
    private Integer size = 20;
}
