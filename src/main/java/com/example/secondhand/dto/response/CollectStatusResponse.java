package com.example.secondhand.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品收藏状态响应对象
 *
 * <p>用于返回当前登录用户是否已经收藏指定商品。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectStatusResponse {
    /** 商品 id */
    private Long goodsId;

    /** 当前用户是否已经收藏该商品 */
    private Boolean collected;
}
