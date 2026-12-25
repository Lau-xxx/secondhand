package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 收货地址新增和修改请求参数
 *
 * <p>该请求对象不包含 id、userId、isDefault 和 delFlag，
 * 这些字段由后端业务控制。</p>
 */
@Data
public class AddressSaveRequest {
    /**
     * 收货人姓名
     */
    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名不能超过50个字符")
    private String receiverName;

    /**
     * 收货人联系电话
     */
    @NotBlank(message = "收货人电话不能为空")
    @Size(max = 20, message = "收货人电话不能超过20个字符")
    @Pattern(regexp = "^[0-9+\\- ]{6,20}$", message = "收货人电话格式不正确")
    private String receiverPhone;

    /**
     * 所在省份
     */
    @Size(max = 50, message = "省份名称不能超过50个字符")
    private String province;

    /**
     * 所在城市
     */
    @Size(max = 50, message = "城市名称不能超过50个字符")
    private String city;

    /**
     * 所在区县
     */
    @Size(max = 50, message = "区县名称不能超过50个字符")
    private String district;

    /**
     * 详细地址
     */
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址不能超过255个字符")
    private String detailAddress;
}
