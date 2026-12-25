package com.example.secondhand.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片上传响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadResponse {
    /**
     * 图片访问地址
     */
    private String url;

    /**
     * 创建图片上传响应对象。
     *
     * @param url 图片访问地址
     * @return 图片上传响应对象
     */
    public static ImageUploadResponse of(String url) {
        return new ImageUploadResponse(url);
    }
}
