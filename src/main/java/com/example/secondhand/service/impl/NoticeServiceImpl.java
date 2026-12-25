package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.NoticeQueryRequest;
import com.example.secondhand.dto.request.NoticeSaveRequest;
import com.example.secondhand.dto.response.NoticeResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.Notice;
import com.example.secondhand.mapper.NoticeMapper;
import com.example.secondhand.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 公告业务实现类
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 查询全部已发布公告
     *
     * @return 已发布公告列表
     */
    @Override
    public List<NoticeResponse> listPublished() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getIsTop)
                .orderByDesc(Notice::getCreateTime)
                .orderByDesc(Notice::getId);

        return noticeMapper.selectList(wrapper)
                .stream()
                .map(NoticeResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 查询已发布公告详情
     *
     * @param id 公告编号
     * @return 公告详情
     */
    @Override
    public NoticeResponse getPublishedById(Long id) {
        Notice notice = requireNotice(id);
        if (!Objects.equals(notice.getStatus(), 1)) {
            throw new BusinessException(404, "公告不存在");
        }
        return NoticeResponse.from(notice);
    }

    /**
     * 分页查询公告
     *
     * @param request 查询条件
     * @return 公告分页数据
     */
    @Override
    public PageResponse<NoticeResponse> pageForAdmin(NoticeQueryRequest request) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();

        if (request != null && StringUtils.hasText(request.getKeyword())) {
            wrapper.like(
                    Notice::getTitle,
                    request.getKeyword().trim()
            );
        }

        if (request != null && request.getStatus() != null) {
            wrapper.eq(Notice::getStatus, request.getStatus());
        }

        wrapper.orderByDesc(Notice::getIsTop)
                .orderByDesc(Notice::getCreateTime)
                .orderByDesc(Notice::getId);

        long pageNumber = request == null ? 1 : request.getPage();
        long pageSize = request == null ? 10 : request.getSize();

        Page<Notice> page = new Page<>(pageNumber, pageSize);
        IPage<Notice> result = noticeMapper.selectPage(page, wrapper);

        List<NoticeResponse> records = result.getRecords()
                .stream()
                .map(NoticeResponse::from)
                .collect(Collectors.toList());

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 新增公告
     *
     * @param request 公告保存参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(NoticeSaveRequest request) {
        // 校验公告参数
        validateRequest(request);

        Notice notice = new Notice();
        notice.setTitle(request.getTitle().trim());
        notice.setContent(request.getContent());
        notice.setIsTop(request.getIsTop());
        notice.setStatus(request.getStatus());

        int affectedRows = noticeMapper.insert(notice);
        if (affectedRows != 1) {
            throw new BusinessException(500, "公告新增失败");
        }
    }

    /**
     * 修改公告
     *
     * @param id 公告编号
     * @param request 公告修改参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, NoticeSaveRequest request) {
        // 校验 id，查询数据库
        Notice notice = requireNotice(id);
        // 校验表单参数
        validateRequest(request);

        notice.setTitle(request.getTitle().trim());
        notice.setContent(request.getContent());
        notice.setIsTop(request.getIsTop());
        notice.setStatus(request.getStatus());

        int affectedRows = noticeMapper.updateById(notice);
        if (affectedRows != 1) {
            throw new BusinessException(500, "公告修改失败");
        }
    }

    /**
     * 删除单条公告
     *
     * @param id 公告编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireNotice(id);

        int affectedRows = noticeMapper.deleteById(id);
        if (affectedRows != 1) {
            throw new BusinessException(500, "公告删除失败");
        }
    }

    /**
     * 批量删除公告
     *
     * @param ids 公告编号集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "至少选择一条公告");
        }

        Set<Long> uniqueIdSet = new LinkedHashSet<>(ids);
        List<Long> uniqueIds = new ArrayList<>(uniqueIdSet);
        // 增强 for 循环语法：for(类型 变量 : 集合)，会把集合里每一个元素依次拿出来赋值给变量
        for (Long id : uniqueIds) {
            requireNotice(id);
        }

        int affectedRows = noticeMapper.deleteByIds(uniqueIds);
        if (affectedRows != uniqueIds.size()) {
            throw new BusinessException(500, "公告批量删除失败");
        }
    }

    /**
     * 修改公告发布状态
     *
     * @param id 公告编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void togglePublishStatus(Long id) {
        Notice notice = requireNotice(id);
        int currentStatus = notice.getStatus() == null ? 0 : notice.getStatus();
        notice.setStatus(currentStatus == 1 ? 0 : 1);

        int affectedRows = noticeMapper.updateById(notice);
        if (affectedRows != 1) {
            throw new BusinessException(500, "公告状态修改失败");
        }
    }

    /**
     * 修改公告置顶状态。
     *
     * @param id 公告编号
     * @param isTop 是否置顶，0否，1是
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTopStatus(Long id, Integer isTop) {
        if (!Objects.equals(isTop, 0) && !Objects.equals(isTop, 1)) {
            throw new BusinessException(400, "置顶状态参数错误");
        }

        Notice notice = requireNotice(id);
        notice.setIsTop(isTop);

        int affectedRows = noticeMapper.updateById(notice);
        if (affectedRows != 1) {
            throw new BusinessException(500, "公告置顶状态修改失败");
        }
    }

    /**
     * 根据公告编号查询公告。
     *
     * @param id 公告编号
     * @return 公告实体
     */
    private Notice requireNotice(Long id) {
        if (id == null || id < 0) {
            throw new BusinessException(400, "公告编号参数错误");
        }

        Notice notice = noticeMapper.selectById(id);

        if (notice == null) {
            throw new BusinessException(404, "公告不存在");
        }

        return notice;
    }

    /**
     * 校验公告保存参数。
     *
     * @param request 公告保存参数
     */
    private void validateRequest(NoticeSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "公告参数不能为空");
        }

        if (!Objects.equals(request.getIsTop(), 0) && !Objects.equals(request.getIsTop(), 1)) {
            throw new BusinessException(400, "置顶状态参数错误");
        }

        if (!Objects.equals(request.getStatus(), 0) && !Objects.equals(request.getStatus(), 1)) {
            throw new BusinessException(400, "公告状态参数错误");
        }

        if (!StringUtils.hasText(request.getTitle())) {
            throw new BusinessException(400, "公告标题不能为空");
        }

        if (!StringUtils.hasText(request.getContent())) {
            throw new BusinessException(400, "公告内容不能为空");
        }
    }
}
