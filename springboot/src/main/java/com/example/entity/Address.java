package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    /**主键ID */
    private Integer id;
    /**关联用户ID（外键，关联user表id） */
    private Integer userId;
    /**收货人姓名 */
    private String receiverName;
    /**收货人手机号码 */
    private String receiverPhone;
    /**地址信息（如：xx省xx市xx区/县） */
    private String addressInfor;
    /**详细地址（如：XX街道XX小区XX栋XX单元XX室） */
    private String detailAddress;
    /**邮政编码（可选） */
    private String postalCode;
    /**是否默认地址：0-否，1-是（一个用户仅能有一个默认地址） */
    private Integer isDefault;
}
