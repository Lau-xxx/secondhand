package com.example.secondhand.dto;

import com.example.secondhand.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单收货地址快照
 *
 * <p>用于保存下单时的地址内容，
 * 防止用户后续修改地址导致历史订单信息变化。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderAddressSnapshot {
    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 详细地址 */
    private String detailAddress;

    /**
     * 根据地址实体创建地址快照
     *
     * @param address 地址实体
     * @return 地址快照
     */
    public static OrderAddressSnapshot from(Address address) {
        return new OrderAddressSnapshot(
                address.getReceiverName(),
                address.getReceiverPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetailAddress()
        );
    }
}
