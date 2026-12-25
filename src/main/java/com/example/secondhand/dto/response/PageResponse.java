package com.example.secondhand.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用分页响应对象
 *
 * @param <T> 分页数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    /**
     * 当前页数据
     */
    private List<T> records;

    /**
     * 数据总数量
     */
    private long total;

    /**
     * 当前页码
     */
    private long page;

    /**
     * 每页数量
     */
    private long size;

    /**
     * 创建分页响应对象
     *
     * @param records 当前页数据
     * @param total 数据总数量
     * @param page 当前页码
     * @param size 每页数量
     * @param <T> 数据类型
     * @return 分页响应对象
     */
    public static <T> PageResponse<T> of(
            List<T> records,
            long total,
            long page,
            long size
    ){
        return new PageResponse<>(
                records,
                total,
                page,
                size);
    }
}
