package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Activity {

    /**主键ID */
    private Integer id;
    /**名称 */
    private String name;
    /**开始时间 */
    private String startTime;
    /**结束时间 */
    private String endTime;
    /**图片 */
    private String img;
    /**简介 */
    private String introduce;
    /**详情 */
    private String content;
    /**报名人数 */
    private Integer num;
    /**状态 */
    private String status;

}