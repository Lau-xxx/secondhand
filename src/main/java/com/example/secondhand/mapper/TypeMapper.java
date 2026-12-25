package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Type;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类数据访问层
 */
@Mapper
public interface TypeMapper extends BaseMapper<Type> {
}
