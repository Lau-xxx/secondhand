package com.example.secondhand.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传业务接口
 */
public interface UploadService {
    /**
     * 上传图片并返回访问地址
     *
     * @param file 上传的图片文件
     * @return 图片访问地址
     */
    String uploadImage(MultipartFile file);

    /**
     * 根据图片访问地址删除本地文件
     *
     * @param imageUrl 图片访问地址
     */
    void deleteByUrl(String imageUrl);
}
