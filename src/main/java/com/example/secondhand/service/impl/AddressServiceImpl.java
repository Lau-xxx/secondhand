package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.AddressSaveRequest;
import com.example.secondhand.dto.response.AddressResponse;
import com.example.secondhand.entity.Address;
import com.example.secondhand.mapper.AddressMapper;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 收货地址业务实现类
 */
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 查询当前登录用户的所有有效地址
     *
     * @return 当前用户的地址列表
     */
    @Override
    public List<AddressResponse> listForCurrentUser() {
        Long userId = UserContext.getCurrentUserId();

        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime)
                .orderByDesc(Address::getId);

        return addressMapper.selectList(wrapper)
                .stream()
                .map(AddressResponse::from)
                .toList();
    }

    /**
     * 新增收货地址
     *
     * @param request 地址新增请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(AddressSaveRequest request) {
        // 校验：前端传参不能为null
        if (request == null) {
            throw new BusinessException(400, "地址参数不能为空");
        }
        Long userId = UserContext.getCurrentUserId();

        // 查询当前用户已经有多少条地址
        LambdaQueryWrapper<Address> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(Address::getUserId, userId);
        long addressCount = addressMapper.selectCount(countWrapper);

        // 组装数据库实体
        Address address = new Address();
        address.setUserId(userId);
        addressCopy(request, address);

        /*
         * 当前用户第一条地址自动设置为默认地址，
         * 后续新增地址默认为非默认地址。
         */
        address.setIsDefault(addressCount == 0 ? 1 : 0);
        address.setDelFlag(0);

        if (addressMapper.insert(address) != 1) {
            throw new BusinessException(500, "收货地址新增失败");
        }
    }

    /**
     * 修改当前用户的收货地址
     *
     * @param id      地址编号
     * @param request 地址修改请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, AddressSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "地址参数不能为空");
        }
        Long userId = UserContext.getCurrentUserId();

        Address address = requireOwnedAddress(id, userId);

        addressCopy(request, address);

        if (addressMapper.updateById(address) != 1) {
            throw new BusinessException(500, "收货地址修改失败");
        }
    }

    /**
     * 组装数据库实体
     * @param request
     * @param address
     */
    private void addressCopy(AddressSaveRequest request, Address address) {
        address.setReceiverName(trimRequired(request.getReceiverName()));
        address.setReceiverPhone(trimRequired(request.getReceiverPhone()));
        address.setProvince(trimOptional(request.getProvince()));
        address.setCity(trimOptional(request.getCity()));
        address.setDistrict(trimOptional(request.getDistrict()));
        address.setDetailAddress(trimRequired(request.getDetailAddress()));
    }

    /**
     * 将指定地址设置为默认地址
     *
     * @param id 地址编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        Long userId = UserContext.getCurrentUserId();
        // 校验地址属于当前用户
        Address targetAddress = requireOwnedAddress(id, userId);

        // 第一步：把当前用户所有地址的 is_default 全部改成0（取消全部默认）
        LambdaUpdateWrapper<Address> resetWrapper = new LambdaUpdateWrapper<>();
        resetWrapper.eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0);
        addressMapper.update(null, resetWrapper);

        // 第二步：把选中的这条地址设为默认 is_default=1
        targetAddress.setIsDefault(1);
        if (addressMapper.updateById(targetAddress) != 1) {
            throw new BusinessException(500, "默认地址设置失败");
        }
    }

    /**
     * 逻辑删除当前用户的地址
     *
     * @param id 地址编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long userId = UserContext.getCurrentUserId();
        Address address = requireOwnedAddress(id, userId);

        // 判断：要删除的这条地址，是不是当前的默认地址
        Boolean deletedAddressIsDefault = Objects.equals(address.getIsDefault(), 1);

        // 删除这条地址（MyBatis-Plus逻辑删除，修改del_flag，不是delete物理删）
        if (addressMapper.deleteById(address.getId()) != 1) {
            throw new BusinessException(500, "收货地址删除失败");
        }

        // 如果删掉的是【默认地址】，自动从剩下地址选一条新默认
        if (deletedAddressIsDefault) {
            LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Address::getUserId, userId)
                    .orderByDesc(Address::getCreateTime)
                    .orderByDesc(Address::getId);

            // 查询剩余地址
            List<Address> remainingAddress = addressMapper.selectList(wrapper);
            if (!remainingAddress.isEmpty()) {
                // 取第一条（最新修改的）设为默认
                Address replacement = remainingAddress.get(0);
                replacement.setIsDefault(1);
                if (addressMapper.updateById(replacement) != 1) {
                    throw new BusinessException(500, "默认地址更新失败");
                }
            }
        }
    }

    /**
     * 查询并校验地址是否属于当前用户
     *
     * @param id     地址编号
     * @param userId 当前用户编号
     * @return 当前用户拥有的有效地址
     */
    private Address requireOwnedAddress(Long id, Long userId) {
        if (id == null) {
            throw new BusinessException(400, "地址编号不能为空");
        }

        Address address = addressMapper.selectById(id);
        if (address == null){
            throw new BusinessException(404, "收货地址不存在");
        }

        if (!Objects.equals(address.getUserId(), userId)) {
            throw new BusinessException(403, "无权操作该收货地址");
        }
        return address;
    }

    /**
     * 清理必填字符串参数
     *
     * @param value 原始字符串
     * @return 去除首尾空格后的字符串
     */
    private String trimRequired(String value) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(400, "地址必填参数不能为空");
        }

        return value.trim();
    }

    /**
     * 清理可选字符串参数
     *
     * @param value 原始字符串
     * @return 空字符串转换为 null 后的结果
     */
    private String trimOptional(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
