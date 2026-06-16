package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 非遗订单实体类
 */
@Data
public class HeritageOrder {
    /** 主键ID（bigint对应Java Long） */
    private Long id;

    /** 订单编号 */
    private Long orderNo;

    /** 关联用户ID */
    private Integer userId;

    /** 关联商品ID */
    private Integer goodsId;

    /** 关联地址ID */
    private Integer addressId;

    /** 商品名称（冗余） */
    private String goodsName;

    /** 商品封面（冗余） */
    private String goodsCover;

    /** 下单时商品单价（冗余） */
    private BigDecimal goodsPrice;

    /** 购买数量 */
    private Integer buyNum;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 地址信息 */
    private String address;

    /** 支付状态：0-未支付，1-已支付，2-支付失败 */
    private Integer payStatus;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime payTime;

    /** 订单状态：0-待支付，1-待发货，2-待收货，3-已完成，4-已取消 */
    private Integer orderStatus;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

}
