package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Collect;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品收藏数据访问层
 *
 * <p>负责对 {@code collect} 表执行新增、删除、查询和分页操作。
 * 基础数据库操作由 MyBatis-Plus 的 {@code BaseMapper} 提供。</p>
 */
@Mapper
public interface CollectMapper extends BaseMapper<Collect> {
}
