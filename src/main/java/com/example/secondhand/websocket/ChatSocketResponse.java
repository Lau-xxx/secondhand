package com.example.secondhand.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket 服务端响应帧
 *
 * <p>WebSocket 不使用项目中的 Result 作为传输格式，
 * 因为 WebSocket 需要额外携带消息类型和请求编号。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatSocketResponse {
    /**
     * 响应类型
     */
    private String type;

    /**
     * 对应的客户端请求编号
     */
    private String requestId;

    /**
     * 业务状态码
     */
    private Integer code;

    /**
     * 响应说明
     */
    private String msg;

    /**
     * 响应数据
     */
    private Object data;

    /**
     * 创建成功响应帧
     *
     * @param type      响应类型
     * @param requestId 客户端请求编号
     * @param data      响应数据
     * @return WebSocket 成功响应帧
     */
    public static ChatSocketResponse success(String type, String requestId, Object data) {
        return new ChatSocketResponse(
                type,
                requestId,
                200,
                "success",
                data
        );
    }

    /**
     * 创建错误响应帧
     *
     * @param requestId 客户端请求编号
     * @param code      错误码
     * @param msg       错误信息
     * @return WebSocket 错误响应帧
     */
    public static ChatSocketResponse error(String requestId, Integer code, String msg) {
        return new ChatSocketResponse(
                "ERROR",
                requestId,
                code,
                msg,
                null
        );
    }
}
