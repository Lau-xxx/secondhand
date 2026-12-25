package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Banner;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轮播图响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerResponse {
    /**
     * 轮播图编号
     */
    private Long id;

    /**
     * 轮播图名称
     */
    private String name;

    /**
     * 图片访问地址
     */
    private String image;

    /**
     * 将轮播图实体转换为响应对象
     *
     * @param banner 轮播图实体
     * @return 轮播图响应对象
     */
    public static BannerResponse from(Banner banner) {
        return new BannerResponse(
                banner.getId(),
                banner.getName(),
                banner.getImage()
        );
    }
}
