package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EnrollComment {
    /** 主键ID */
    private Integer id;
    /** 关联报名记录ID */
    private Integer enrollId;
    /** 用户ID */
    private Integer userId;
    /** 活动ID */
    private Integer activityId;
    /** 评价内容 */
    private String content;
    /** 评分（1-5分） */
    private Integer score;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    /** 用户名（冗余） */
    private String userName;
    /** 用户头像（冗余） */
    private String userAvatar;
    /** 活动名称（冗余） */
    private String activityName;
}