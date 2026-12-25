package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 收货地址响应对象
 *
 * <p>用于向普通用户返回有效地址信息，
 * 不返回 userId 和 delFlag 等内部字段。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    /** 地址编号 */
    private Long id;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 所在省份 */
    private String province;

    /** 所在城市 */
    private String city;

    /** 所在区县 */
    private String district;

    /** 详细地址 */
    private String detailAddress;

    /** 是否为默认地址：0否，1是 */
    private Integer isDefault;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;

    /**
     * 将地址实体转换为地址响应对象
     *
     * @param address 地址实体
     * @return 地址响应对象
     */
    public static AddressResponse from(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getReceiverName(),
                address.getReceiverPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetailAddress(),
                address.getIsDefault(),
                address.getCreateTime(),
                address.getUpdateTime()
        );
    }
}
