package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Banner;
import org.apache.ibatis.annotations.Mapper;

/**
 * 轮播图数据访问层
 */
@Mapper
public interface BannerMapper extends BaseMapper<Banner> {
}
