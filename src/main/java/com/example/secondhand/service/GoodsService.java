package com.example.secondhand.service;

import com.example.secondhand.dto.request.GoodsQueryRequest;
import com.example.secondhand.dto.request.GoodsSaveRequest;
import com.example.secondhand.dto.request.GoodsStatusRequest;
import com.example.secondhand.dto.response.GoodsResponse;
import com.example.secondhand.dto.response.PageResponse;
import org.springframework.stereotype.Service;

/**
 * 商品业务接口
 */
@Service
public interface GoodsService {
    /**
     * 查询前台在售商品
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    PageResponse<GoodsResponse> pageForUser(GoodsQueryRequest request);

    /**
     * 查询前台商品详情
     *
     * @param id 商品编号
     * @return 商品详情
     */
    GoodsResponse getForUser(Long id);

    /**
     * 查询当前用户可编辑的商品信息
     *
     * <p>该方法只用于编辑表单回显，不增加商品浏览次数。</p>
     *
     * @param id 商品编号
     * @return 商品编辑回显数据
     */
    GoodsResponse getForEdit(Long id);

    /**
     * 查询当前用户发布的商品
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    PageResponse<GoodsResponse> pageForOwner(GoodsQueryRequest request);

    /**
     * 发布商品
     *
     * @param request 商品保存参数
     */
    void create(GoodsSaveRequest request);

    /**
     * 修改商品
     *
     * @param id 商品编号
     * @param request 商品保存参数
     */
    void update(Long id, GoodsSaveRequest request);

    /**
     * 修改用户商品的上下架状态
     *
     * @param id 商品编号
     * @param request 商品状态参数
     */
    void updateStatus(Long id, GoodsStatusRequest request);

    /**
     * 逻辑删除商品
     *
     * @param id 商品编号
     */
    void delete(Long id);

    /**
     * 管理员分页查询商品
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    PageResponse<GoodsResponse> pageForAdmin(GoodsQueryRequest request);

    /**
     * 管理员强制下架商品
     *
     * @param id 商品编号
     */
    void offShelfByAdmin(Long id);
}
