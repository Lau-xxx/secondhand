package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.response.BannerResponse;
import com.example.secondhand.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 普通用户轮播图接口
 *
 * <p>该控制器只提供查询功能</p>
 */
@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    /**
     * 查询轮播图列表
     *
     * @return 轮播图列表
     */
    @GetMapping("/list")
    public Result<List<BannerResponse>> list() {
        return Result.success(bannerService.listForUser());
    }
}
