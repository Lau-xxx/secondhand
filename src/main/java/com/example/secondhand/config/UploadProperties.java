package com.example.secondhand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件上传配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "upload")
public class UploadProperties {

    /**
     * 文件实际保存目录
     */
    private String path = "D:/IDEA_File/secondhand/files/";

    /**
     * 文件对外访问前缀
     */
    private String baseUrl = "/files/";
}
