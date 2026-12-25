package com.example.secondhand.service;

import com.example.secondhand.dto.request.NoticeQueryRequest;
import com.example.secondhand.dto.request.NoticeSaveRequest;
import com.example.secondhand.dto.response.NoticeResponse;
import com.example.secondhand.dto.response.PageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告业务接口
 */
@Service
public interface NoticeService {

    /**
     * 查询全部已发布公告
     *
     * <p>该方法供普通用户使用，不进行分页。</p>
     *
     * @return 已发布公告列表
     */
    List<NoticeResponse> listPublished();

    /**
     * 查询已发布公告详情
     *
     * @param id 公告编号
     * @return 公告详情
     */
    NoticeResponse getPublishedById(Long id);

    /**
     * 分页查询公告
     *
     * <p>该方法供管理员后台使用，可以查询草稿和已发布公告。</p>
     *
     * @param request 查询条件
     * @return 公告分页数据
     */
    PageResponse<NoticeResponse> pageForAdmin(NoticeQueryRequest request);

    /**
     * 新增公告
     *
     * @param request 公告保存参数
     */
    void create(NoticeSaveRequest request);

    /**
     * 修改公告
     *
     * @param id 公告编号
     * @param request 公告修改参数
     */
    void update(Long id, NoticeSaveRequest request);

    /**
     * 删除单条公告
     *
     * @param id 公告编号
     */
    void delete(Long id);

    /**
     * 批量删除公告
     *
     * @param ids 公告编号集合
     */
    void batchDelete(List<Long> ids);

    /**
     * 修改公告发布状态
     *
     * <p>已发布公告会变为草稿，草稿公告会变为已发布。</p>
     *
     * @param id 公告编号
     */
    void togglePublishStatus(Long id);

    /**
     * 修改公告置顶状态
     *
     * @param id 公告编号
     * @param isTop 是否置顶，0否，1是
     */
    void updateTopStatus(Long id, Integer isTop);
}