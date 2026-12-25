package com.example.secondhand.service;

import com.example.secondhand.dto.request.TypeQueryRequest;
import com.example.secondhand.dto.request.TypeSaveRequest;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.TypeResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类业务接口
 */
@Service
public interface  TypeService {
    /**
     * 查询普通用户可以查看的商品分类
     *
     * <p>只查询未逻辑删除且处于显示状态的分类。</p>
     *
     * @return 商品分类列表
     */
    List<TypeResponse> listForUser();

    /**
     * 管理员分页查询商品分类
     *
     * @param request 查询条件
     * @return 商品分类分页数据
     */
    PageResponse<TypeResponse> pageForAdmin(TypeQueryRequest request);

    /**
     * 新增商品分类
     *
     * @param request 分类新增参数
     */
    void create(TypeSaveRequest request);

    /**
     * 修改商品分类
     *
     * @param id 分类编号
     * @param request 分类修改参数
     */
    void update(Long id, TypeSaveRequest request);

    /**
     * 批量逻辑删除商品分类
     *
     * <p>删除一个分类时，ids 集合中只需要传一个编号。</p>
     *
     * @param ids 分类编号集合
     */
    void batchDelete(List<Long> ids);

    /**
     * 修改商品分类的显示状态
     *
     * @param id 分类编号
     * @param status 显示状态，0表示显示，1表示隐藏
     */
    void updateDisplayStatus(Long id, Integer status);
}
