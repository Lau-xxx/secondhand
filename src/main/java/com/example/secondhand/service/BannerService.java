package com.example.secondhand.service;

import com.example.secondhand.dto.request.BannerQueryRequest;
import com.example.secondhand.dto.request.BannerSaveRequest;
import com.example.secondhand.dto.response.BannerResponse;
import com.example.secondhand.dto.response.PageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图业务接口。
 *
 * <p>定义普通用户查看和管理员管理轮播图所需要的业务操作。</p>
 */
@Service
public interface BannerService {
    /**
     * 查询普通用户可以查看的轮播图
     *
     * @return 轮播图列表
     */
    List<BannerResponse> listForUser();

    /**
     * 分页查询轮播图
     *
     * @param request 查询条件
     * @return 分页轮播图数据
     */
    PageResponse<BannerResponse> pageForAdmin(BannerQueryRequest request);

    /**
     * 新增轮播图。
     *
     * @param request 轮播图新增参数
     */
    void create(BannerSaveRequest request);

    /**
     * 修改轮播图
     *
     * @param id 轮播图编号
     * @param request 轮播图修改参数
     */
    void update(Long id, BannerSaveRequest request);

    /**
     * 删除单条轮播图
     *
     * @param id 轮播图编号
     */
    void delete(Long id);

    /**
     * 批量删除轮播图。
     *
     * @param ids 轮播图编号集合
     */
    void batchDelete(List<Long> ids);
}
