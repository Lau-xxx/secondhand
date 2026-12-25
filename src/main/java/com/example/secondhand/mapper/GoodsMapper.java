package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品数据访问层
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    /**
     * 原子增加商品浏览次数
     *
     * <p>只更新未被逻辑删除的商品，
     * 使用数据库自增操作避免并发请求导致数量覆盖。</p>
     *
     * @param id 商品编号
     * @return 受影响的记录数
     */
    @Update("""
            UPDATE goods
            SET view_count = COALESCE(view_count, 0) + 1
            WHERE id = #{id}
            AND del_flag = 0
            """)
    int incrementViewCount(@Param("id") Long id);

    /**
     * 原子增加商品收藏数量
     *
     * <p>只更新未被逻辑删除的商品，
     * 并使用数据库原子加法保证并发场景下收藏数量的准确性。</p>
     *
     * @param id 商品编号
     * @return 受影响的记录数
     */
    @Update("""
            UPDATE goods
            SET want_count = COALESCE(want_count, 0) + 1
            WHERE id = #{id}
            And del_flag = 0
            """)
    int incrementWantCount(@Param("id") Long id);

    /**
     * 原子减少商品收藏数量
     *
     * <p>减少收藏数量时保证结果不会小于0，
     * 防止异常情况下出现负数。</p>
     *
     * @param id 商品编号
     * @return 受影响的记录数
     */
    @Update("""
            UPDATE goods
            SET want_count = GREATEST(COALESCE(want_count, 0) - 1, 0)
            WHERE id = #{id}
              AND del_flag = 0
            """)
    int decrementWantCount(@Param("id") Long id);

    /**
     * 原子将商品改为已售出
     *
     * <p>只有当前商品仍然在售时才允许更新，
     * 用于防止多个买家同时购买同一个商品。</p>
     *
     * @param id 商品编号
     * @return 受影响的记录数
     */
    @Update("""
            UPDATE goods
            SET status = 1, off_shelf_source = 0
            WHERE id = #{id}
              AND status = 0
              AND del_flag = 0
            """)
    int markSoldIfOnSale(@Param("id") Long id);

    /**
     * 取消订单时将商品恢复为在售
     *
     * <p>只有当前商品仍然是已售出状态时才允许恢复。</p>
     *
     * @param id 商品编号
     * @return 受影响的记录数
     */
    @Update("""
            UPDATE goods
            SET status = 0, off_shelf_source = 0
            WHERE id = #{id}
              AND status = 1
              AND del_flag = 0
            """)
    int restoreOnSaleIfSold(@Param("id") Long id);


}
