package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.request.AddressSaveRequest;
import com.example.secondhand.dto.response.AddressResponse;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.RequireAccountType;
import com.example.secondhand.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器
 *
 * <p>提供普通用户地址的查询、新增、修改、默认地址设置和删除接口。</p>
 */
@RestController
@RequestMapping("/address")
@RequireAccountType(AccountType.USER)
public class AddressController {
    @Autowired
    private AddressService addressService;

    /**
     * 查询当前登录用户的地址列表
     *
     * @return 当前用户的有效地址列表
     */
    @GetMapping("/list")
    public Result<List<AddressResponse>> list() {
        return Result.success(addressService.listForCurrentUser());
    }

    /**
     * 新增收货地址
     *
     * @param request 地址新增参数
     * @return 空响应
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody AddressSaveRequest request) {
        addressService.create(request);
        return Result.success();
    }

    /**
     * 修改收货地址
     *
     * @param id      地址编号
     * @param request 地址修改参数
     * @return 空响应
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AddressSaveRequest request) {
        addressService.update(id, request);
        return Result.success();
    }

    /**
     * 设置默认收货地址
     *
     * @param id 地址编号
     * @return 空响应
     */
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.success();
    }

    /**
     * 逻辑删除收货地址
     *
     * @param id 地址编号
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.success();
    }
}
