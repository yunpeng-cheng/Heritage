package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Logistics {
    /** 主键 */
    private Integer id;
    /** 关联订单ID */
    private Long orderId;
    /** 订单编号 */
    private String orderNo;
    /** 物流公司 */
    private String logisticsCompany;
    /** 物流单号 */
    private String logisticsNo;
    /** 物流状态：0-待发货，1-已发货，2-运输中，3-已送达 */
    private Integer logisticsStatus;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
