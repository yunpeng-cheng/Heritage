package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    /** 主键ID */
    private Integer id;

    /** 关联用户ID */
    private Integer userId;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人手机号码 */
    private String receiverPhone;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 详细地址 */
    private String detailAddress;

    /** 邮政编码 */
    private String postalCode;

    /** 是否默认地址：0-否，1-是 */
    private Integer isDefault;
}
