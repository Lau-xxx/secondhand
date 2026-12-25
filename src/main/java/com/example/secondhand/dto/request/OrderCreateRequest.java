package com.example.secondhand.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建订单请求参数
 *
 * <p>买家只需要提交商品编号、地址编号和留言。
 * 买家编号、卖家编号、价格、订单号和订单状态由后端生成。</p>
 */
@Data
public class OrderCreateRequest {
    /** 商品编号 */
    @NotNull(message = "商品编号不能为空")
    @Positive(message = "商品编号必须大于0")
    private Long goodsId;

    /** 收货地址编号 */
    @NotNull(message = "收货地址编号不能为空")
    @Positive(message = "收货地址编号必须大于0")
    private Long addressId;

    /** 买家留言 */
    @Size(max = 255, message = "买家留言不能超过255个字符")
    private String remark;
}
