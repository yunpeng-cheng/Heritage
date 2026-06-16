package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
    /** 主键ID*/
    private Integer id;

    /** 关联用户ID（外键，关联user表）*/
    private Integer userId;

    /** 关联非遗ID*/
    private Integer heritageId;

    /** 评论内容*/
    private String content;

    /** 评论创建时间（格式化返回给前端）*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    private String heritageName;
    private String userName;
    private String userAvatar;
}
