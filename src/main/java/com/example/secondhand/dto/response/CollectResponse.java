package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Collect;
import com.example.secondhand.entity.Goods;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 商品收藏记录响应对象
 *
 * <p>除了返回收藏记录本身的信息，
 * 还会返回对应的商品详情，方便前端直接展示我的收藏列表。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectResponse {
    /** 收藏记录 id */
    private Long id;

    /** 被收藏商品 id */
    private Long goodsId;

    /** 商品收藏时间 */
    private LocalDateTime createTime;

    /**
     * 被收藏商品信息
     *
     * <p>如果商品已经被逻辑删除，则该字段可能为空。</p>
     */
    private GoodsResponse goods;

    /**
     * 将收藏实体和商品实体转换为收藏响应对象
     *
     * @param collect 收藏实体
     * @param goods 商品实体，商品不存在时可以为 {@code null}
     * @return 收藏响应对象
     */
    public static CollectResponse from(Collect collect, Goods goods) {
        return new CollectResponse(
                collect.getId(),
                collect.getGoodsId(),
                collect.getCreateTime(),
                goods == null ? null : GoodsResponse.from(goods)
        );
    }
}
