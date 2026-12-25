package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址实体类
 *
 * <p>对应数据库中的 address 表，
 * 用于保存当前用户的收货人、联系电话和收货地址信息。</p>
 */
@Data
@TableName("address")
public class Address {

    /** 地址编号 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户 id */
    private Long userId;

    /** 收货人姓名 */
    private String receiverName;

    /** 联系电话 */
    private String receiverPhone;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区/县 */
    private String district;

    /** 详细地址 */
    private String detailAddress;

    /** 是否默认：0否 1是 */
    private Integer isDefault;

    /** 逻辑删除标识：0未删除 1已删除 */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
