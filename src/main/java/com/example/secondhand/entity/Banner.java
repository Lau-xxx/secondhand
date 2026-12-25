package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 轮播图实体类
 */
@Data
@TableName("banner")
public class Banner {

    /**
     * 轮播图主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 轮播图名称
     */
    private String name;

    /**
     * 图片访问地址
     *
     * <p>数据库中保存类似 /files/xxx.jpg 的地址，
     * 图片实际文件保存于 D:/IDEA_File/secondhand/files 目录。</p>
     */
    private String image;
}
