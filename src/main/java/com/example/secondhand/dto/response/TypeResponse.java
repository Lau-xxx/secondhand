package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Type;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 商品分类响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypeResponse {
    /**
     * 分类编号
     */
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类图标地址
     */
    private String icon;

    /**
     * 分类排序值
     */
    private Integer sort;

    /**
     * 分类显示状态：0显示，1隐藏
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 将商品分类实体转换成响应对象
     *
     * @param type 商品分类实体
     * @return 商品分类响应对象
     */
    public static TypeResponse from(Type type) {
        return new TypeResponse(
                type.getId(),
                type.getName(),
                type.getIcon(),
                type.getSort(),
                type.getStatus(),
                type.getCreateTime(),
                type.getUpdateTime()
        );
    }
}
