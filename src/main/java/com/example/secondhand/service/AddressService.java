package com.example.secondhand.service;

import com.example.secondhand.dto.request.AddressSaveRequest;
import com.example.secondhand.dto.response.AddressResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收货地址业务接口
 *
 * <p>负责当前用户地址的查询、新增、修改、默认地址设置和删除。</p>
 */
@Service
public interface AddressService {
    List<AddressResponse> listForCurrentUser();

    void create(AddressSaveRequest request);

    void update(Long id, AddressSaveRequest request);

    void setDefault(Long id);

    void delete(Long id);
}
