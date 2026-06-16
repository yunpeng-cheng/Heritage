package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Goods {
    /** 主键ID */
    private Integer id;

    /** 商品编号 */
    private String goodsCode;

    /** 商品名称 */
    private String name;

    /** 关联非遗ID */
    private Integer heritageId;

    /** 非遗名称 */
    private String heritageName;

    /** 商品封面图URL */
    private String coverImg;

    /** 商品售价（元） */
    private BigDecimal price;

    /** 库存数量 */
    private Integer stock;

    /** 商品简介 */
    private String description;

    /** 商品详情（富文本） */
    private String content;

    /** 商品状态：0-下架，1-上架 */
    private Integer status;

    /** 排序字段 */
    private Integer sort;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
