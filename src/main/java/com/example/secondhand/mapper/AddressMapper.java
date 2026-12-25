package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.Address;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收货地址数据访问层
 *
 * <p>继承 MyBatis-Plus 的 BaseMapper，
 * 提供地址的新增、查询、修改和逻辑删除能力。</p>
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {
}
