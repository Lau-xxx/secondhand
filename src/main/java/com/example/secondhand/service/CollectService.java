package com.example.secondhand.service;

import com.example.secondhand.dto.request.CollectQueryRequest;
import com.example.secondhand.dto.response.CollectResponse;
import com.example.secondhand.dto.response.PageResponse;
import org.springframework.stereotype.Service;

/**
 * 商品收藏业务接口
 *
 * <p>定义商品收藏、取消收藏、收藏状态查询和我的收藏分页查询等业务操作。</p>
 */
@Service
public interface CollectService {
    /**
     * 收藏指定商品
     *
     * <p>只有满足业务条件的商品才能被收藏，
     * 同一个用户不能重复收藏同一个商品。</p>
     *
     * @param goodsId 商品编号
     */
    void add(Long goodsId);

    /**
     * 取消当前用户对指定商品的收藏
     *
     * @param goodsId 商品编号
     */
    void cancel(Long goodsId);

    /**
     * 查询当前登录用户是否已经收藏指定商品
     *
     * @param goodsId 商品编号
     * @return 如果已经收藏则返回 {@code true}，否则返回 {@code false}
     */
    Boolean isCollected(Long goodsId);

    /**
     * 分页查询当前登录用户的收藏记录
     *
     * <p>查询结果按照收藏时间倒序排列，
     * 最近收藏的商品排在前面。</p>
     *
     * @param request 收藏分页查询参数
     * @return 当前用户的收藏分页数据
     */
    PageResponse<CollectResponse> page(CollectQueryRequest request);
}
