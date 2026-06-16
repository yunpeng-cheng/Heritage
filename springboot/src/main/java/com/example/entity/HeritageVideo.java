package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 非遗学习视频实体类（适配LocalDateTime）
 */
@Data
public class HeritageVideo {
    /*** 主键ID*/
    private Integer id;

    /*** 视频标题*/
    private String title;

    /*** 关联非遗ID*/
    private Integer heritageId;

    /**非遗名称*/
    private String heritageName;

    /*** 封面图片URL*/
    private String coverImg;

    /*** 视频文件URL*/
    private String videoUrl;

    /*** 视频简介*/
    private String description;

    /*** 播放量*/
    private Integer playCount;

    /*** 收藏数*/
    private Integer collectCount;

    /*** 创建时间（前端展示格式化）*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}