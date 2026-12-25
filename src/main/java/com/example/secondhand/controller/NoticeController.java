package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.response.NoticeResponse;
import com.example.secondhand.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 普通用户公告接口。
 *
 * <p>普通用户只能查看已经发布的公告。</p>
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 查询全部已发布公告。
     *
     * <p>普通用户查询公告时不使用分页。</p>
     *
     * @return 已发布公告列表
     */
    @GetMapping("/list")
    public Result<List<NoticeResponse>> listPublished() {
        return Result.success(noticeService.listPublished());
    }

    /**
     * 查询已发布公告详情。
     *
     * @param id 公告编号
     * @return 公告详情
     */
    @GetMapping("/{id}")
    public Result<NoticeResponse> getPublishedById(@PathVariable Long id) {
        return Result.success(noticeService.getPublishedById(id));
    }
}
