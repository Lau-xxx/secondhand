package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.GoodsConstants;
import com.example.secondhand.dto.request.CollectQueryRequest;
import com.example.secondhand.dto.response.CollectResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.Collect;
import com.example.secondhand.entity.Goods;
import com.example.secondhand.mapper.CollectMapper;
import com.example.secondhand.mapper.GoodsMapper;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.CollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品收藏业务实现类
 *
 * <p>负责处理收藏、取消收藏、收藏状态查询和我的收藏分页查询，
 * 同时维护收藏记录与商品收藏数量之间的一致性。</p>
 */
@Service
public class CollectServiceImpl extends ServiceImpl<CollectMapper, Collect> implements CollectService {
    @Autowired
    private CollectMapper collectMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 收藏指定商品
     *
     * <p>执行收藏操作前会检查当前用户身份、商品是否存在、
     * 商品状态以及是否已经收藏。收藏记录插入成功后，
     * 同步增加商品的收藏数量。</p>
     *
     * @param goodsId 商品编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long goodsId) {
        Long userId = UserContext.getCurrentUserId();
        Goods goods = goodsMapper.selectById(goodsId);

        if (goods == null || Objects.equals(goods.getDelFlag(), 1)) {
            throw new BusinessException(400, "商品不存在");
        }

        if (!Objects.equals(goods.getStatus(), GoodsConstants.STATUS_ON_SALE)) {
            throw new BusinessException(400, "只能收藏在售商品");
        }

        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
                .eq(Collect::getGoodsId, goodsId);

        if (collectMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(400, "商品已收藏");
        }

        Collect collect = new Collect();
        collect.setUserId(userId);
        collect.setGoodsId(goodsId);

        if (collectMapper.insert(collect) != 1) {
            throw new BusinessException(500, "收藏失败");
        }

        if (goodsMapper.incrementWantCount(goodsId) != 1) {
            throw new BusinessException(500, "更新收藏数量失败");
        }
    }

    /**
     * 取消当前用户对指定商品的收藏
     *
     * <p>删除收藏记录后同步减少商品收藏数量。
     * 删除条件同时包含用户编号和商品编号，
     * 防止误删其他用户的收藏记录。</p>
     *
     * @param goodsId 商品编号
     */
    @Override
    public void cancel(Long goodsId) {
        Long userId = UserContext.getCurrentUserId();

        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
                .eq(Collect::getGoodsId, goodsId);

        Collect collect = collectMapper.selectOne(wrapper);

        if (collect == null) {
            throw new BusinessException(400, "当前用户没有收藏该商品");
        }

        if (collectMapper.deleteById(collect.getId()) != 1) {
            throw new BusinessException(500, "取消收藏失败");
        }

        goodsMapper.decrementWantCount(goodsId);
    }

    /**
     * 查询当前用户是否收藏指定商品
     *
     * @param goodsId 商品编号
     * @return 已收藏返回 {@code true}，未收藏返回 {@code false}
     */
    @Override
    public Boolean isCollected(Long goodsId) {
        Long userId = UserContext.getCurrentUserId();

        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
                .eq(Collect::getGoodsId, goodsId);

        return collectMapper.selectCount(wrapper) > 0;
    }

    /**
     * 分页查询当前用户的收藏记录
     *
     * <p>先分页查询收藏记录，再批量查询当前页对应的商品信息，
     * 最后组装成收藏响应对象。商品信息采用批量查询方式，
     * 避免循环查询造成额外的数据库访问。</p>
     *
     * @param request 收藏分页查询参数
     * @return 收藏分页响应数据
     */
    @Override
    public PageResponse<CollectResponse> page(CollectQueryRequest request) {
        CollectQueryRequest query = request == null ? new CollectQueryRequest() : request;
        Long userId = UserContext.getCurrentUserId();

        /*
         * 分页查询当前用户的收藏记录，并按照收藏时间倒序排列。
         */
        Page<Collect> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
                .orderByDesc(Collect::getCreateTime)
                .orderByDesc(Collect::getId);

        // 返回IPage<Collect>分页结果对象，包含：总条数 total、当前页 current、每页 size、记录列表 records
        IPage<Collect> result = collectMapper.selectPage(page, wrapper);
        // 从分页结果里取出当前页的收藏数据库记录集合
        List<Collect> collectList = result.getRecords();

        // 当前页没有记录时直接返回，避免多余的 goods 查询
        if (collectList.isEmpty()) {
            return PageResponse.of(
                    Collections.emptyList(),
                    result.getTotal(),
                    result.getCurrent(),
                    result.getSize()
            );
        }

        // 提取当前页所有商品编号，用于批量查询商品信息。
        List<Long> goodsIds = collectList.stream()
                .map(Collect::getGoodsId) // 遍历每一条收藏记录，提取里面的商品 id
                .distinct()
                .toList();

        /*
         * 将商品列表转换为以商品编号为键的 Map，
         * 方便根据商品编号快速获取商品信息。
         */
        Map<Long, Goods> goodsMap = goodsMapper.selectBatchIds(goodsIds).stream()
                .collect(Collectors.toMap(Goods::getId, Function.identity()));

        /*
         * 按收藏记录原来的顺序组装响应，保证最终返回顺序与收藏时间排序一致
         * 商品若已被逻辑删除，selectBatchIds 查不到，map.get() 返回 null，goods 字段置空
         */
        List<CollectResponse> records = collectList.stream()
                .map(collect -> CollectResponse.from(collect, goodsMap.get(collect.getGoodsId())))
                .toList();

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
}
