package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enroll {

    /**主键ID */
    private Integer id;
    /**活动ID */
    private Integer activityId;
    /**用户ID */
    private Integer userId;
    /**报名时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime time;
    /**审核状态 */
    private String status;
    /**审核原因 */
    private String reason;
    /**姓名 */
    private String name;
    /**联系方式 */
    private String phone;
    /**活动名称 */
    private String activityName;
    /**用户名称 */
    private String userName;


}