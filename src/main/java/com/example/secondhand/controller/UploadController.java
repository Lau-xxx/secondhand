package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.response.ImageUploadResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传接口。
 */
@RestController
@RequestMapping("/upload")
public class UploadController {
    @Autowired
    private UploadService uploadService;

    /**
     * 上传轮播图图片
     *
     * @param file 图片文件
     * @return 图片访问地址
     */
    @PostMapping("/image")
    @RequireAccountType({AccountType.ADMIN, AccountType.USER})
    public Result<ImageUploadResponse> uploadImage(@RequestPart("file") MultipartFile file) {
        String url = uploadService.uploadImage(file);
        return Result.success(ImageUploadResponse.of(url));
    }
}
