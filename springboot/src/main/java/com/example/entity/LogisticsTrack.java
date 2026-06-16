package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 物流轨迹实体类
 */
@Data
public class LogisticsTrack {
    /** 主键 */
    private Integer id;
    /** 关联物流ID */
    private Integer logisticsId;
    /** 状态码 */
    private Integer status;
    /** 状态描述 */
    private String description;
    /** 所在位置 */
    private String location;
    /** 发生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;
}
