package com.example.secondhand.service.impl;

import com.example.secondhand.common.BusinessException;
import com.example.secondhand.config.UploadProperties;
import com.example.secondhand.service.UploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 图片上传业务实现类
 */
@Service
public class UploadServiceImpl implements UploadService {

    @Autowired
    private UploadProperties uploadProperties;

    /**
     * 日志对象
     */
    private static final Logger log = LoggerFactory.getLogger(UploadServiceImpl.class);

    /**
     * 允许上传的图片扩展名
     */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    /**
     * 上传图片并返回访问地址
     *
     * @param file 上传的图片文件
     * @return 图片访问地址
     */
    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "上传图片不能为空");
        }

        // 校验图片文件格式
        String originalFilename  = file.getOriginalFilename(); // 获取前端上传的原始文件名
        if (!StringUtils.hasText(originalFilename) || !originalFilename.contains(".")) {
            throw new BusinessException(400, "图片文件格式错误");
        }

        // 截取图片文件后缀，并全部转为小写格式
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT);

        // 判断截取出来的后缀是否在允许集合里面
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(400, "只允许上传 JPG、PNG、WEBP 图片");
        }

        // 文件保存核心逻辑
        try {
            /*
              uploadProperties.getPath()：读取配置文件里配置的本地存储根目录
              Paths.get()：Java NIO 创建路径对象
              .toAbsolutePath()：转为绝对路径，消除相对路径 `./` `../` 的影响
              .normalize()：标准化路径，清理路径里的 `..`、`.`，消除路径跳转字符，防御路径穿越第一步
             */
            Path rootPath = Paths.get(uploadProperties.getPath())
                    .toAbsolutePath()
                    .normalize();

            // 创建文件夹
            Files.createDirectories(rootPath);

            // 使用UUID拼接后缀，得到新文件名
            String filename = UUID.randomUUID() + extension;
            // 把文件名拼接在根路径后面，并标准化路径
            Path targetPath = rootPath.resolve(filename)
                    .normalize();

            // 校验生成的目标文件路径是否是以我们规定的根目录开头
            if (!targetPath.startsWith(rootPath)) {
                throw new BusinessException(400, "图片路径非法");
            }

            /*
              file.transferTo()：Spring MultipartFile 方法，把内存里接收的上传文件，写入到磁盘目标文件
              targetPath.toFile()：把 NIO Path 对象转为传统 File 对象
             */
            file.transferTo(targetPath.toFile());

            // 判断图片对外访问地址前缀的末尾是否有斜杠，没有则手动补上
            String baseUrl = uploadProperties.getBaseUrl();
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }

            // 返回对外访问完整地址，这个 URL 存到数据库
            return baseUrl + filename;
        } catch (IOException e) {
            log.error("图片上传失败", e);
            throw new BusinessException(500, "图片上传失败");
        }
    }

    /**
     * 根据图片访问地址删除本地文件
     *
     * @param imageUrl 图片访问地址
     */
    @Override
    public void deleteByUrl(String imageUrl) {
        // 如果传入 url 为空、空白字符串，直接 return，不做操作
        if (!StringUtils.hasText(imageUrl)) {
            return;
        }

        // 和上传方法一样处理访问前缀，保证末尾带 `/`
        String baseUrl = uploadProperties.getBaseUrl();
        if(!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        // 安全校验：如果传入的图片 url 不是我们系统生成的图片地址，直接返回，不删除
        if (!imageUrl.startsWith(baseUrl)) {
            return;
        }

        // 截取 URL，把前缀去掉，拿到文件名
        String filename = imageUrl.substring(baseUrl.length());

        try {
            // 本地根目录 + 文件名拼接得到磁盘真实路径，并且标准化
            Path rootPath = Paths.get(uploadProperties.getPath())
                    .toAbsolutePath()
                    .normalize();
            Path targetPath = rootPath.resolve(filename)
                    .normalize();

            // 再次校验：目标路径必须在上传根目录内，防止路径穿越
            if (targetPath.startsWith(rootPath)) {
                // 文件存在就删除；文件不存在不会抛异常
                Files.deleteIfExists(targetPath);
            }
        } catch (IOException e) {
            log.warn("图片文件删除失败，地址：{}", imageUrl, e);
        }
    }
}
