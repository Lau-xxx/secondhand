package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.NoticeBatchDeleteRequest;
import com.example.secondhand.dto.request.NoticeQueryRequest;
import com.example.secondhand.dto.request.NoticeSaveRequest;
import com.example.secondhand.dto.response.NoticeResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.NoticeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员公告管理接口
 *
 * <p>该控制器只允许管理员账号访问。</p>
 */
@RestController
@RequestMapping("/admin/notice")
public class AdminNoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告
     *
     * @param request 公告查询条件
     * @return 公告分页数据
     */
    @GetMapping("/page")
    @RequireAccountType(AccountType.ADMIN)
    public Result<PageResponse<NoticeResponse>> page(@Valid @ModelAttribute NoticeQueryRequest request) {
        return Result.success(noticeService.pageForAdmin(request));
    }

    /**
     * 新增公告
     *
     * @param request 公告保存参数
     * @return 空响应
     */
    @PostMapping
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> create(@Valid @RequestBody NoticeSaveRequest request) {
        noticeService.create(request);
        return Result.success();
    }

    /**
     * 修改公告
     *
     * @param id 公告编号
     * @param request 公告修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody NoticeSaveRequest request) {
        noticeService.update(id, request);
        return Result.success();
    }

    /**
     * 删除单条公告
     *
     * @param id 公告编号
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }

    /**
     * 批量删除公告
     *
     * @param request 批量删除请求参数
     * @return 空响应
     */
    @DeleteMapping("/batch")
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> batchDelete(@Valid @RequestBody NoticeBatchDeleteRequest request) {
        noticeService.batchDelete(request.getIds());
        return Result.success();
    }

    /**
     * 切换公告发布状态
     *
     * @param id 公告编号
     * @return 空响应
     */
    @PutMapping("/{id}/publish")
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> togglePublishStatus(@PathVariable Long id) {
        noticeService.togglePublishStatus(id);
        return Result.success();
    }

    /**
     * 修改公告置顶状态
     *
     * @param id 公告编号
     * @param isTop 是否置顶，0否，1是
     * @return 空响应
     */
    @PutMapping("/{id}/top")
    @RequireAccountType(AccountType.ADMIN)
    public Result<Void> updateTopStatus(@PathVariable Long id, @RequestParam Integer isTop) {
        noticeService.updateTopStatus(id, isTop);
        return Result.success();
    }
}
