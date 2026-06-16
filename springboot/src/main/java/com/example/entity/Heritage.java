package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 非遗信息实体类
 * 对应数据库表：heritage
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Heritage {
    /**主键ID*/
    private Integer id;

    /**非遗名称*/
    private String heritageName;

    /** 一级分类ID（关联非遗分类表）*/
    private Integer categoryId;

    /** 简介（补充字段）*/
    private String description;

    /** 封面图片URL*/
    private String img;

    /** 内容*/
    private String content;

    /** 浏览量*/
    private Integer readCount;

    /** 状态：1-启用，0-禁用*/
    private Integer status;

    /** 创建时间（自动填充）*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime time;

    private String categoryName;

    private Boolean userCollect;


}
