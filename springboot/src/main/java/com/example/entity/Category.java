package com.example.entity;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * 非遗分类实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Category{

    /**ID */
    private Integer id;
    /**名称 */
    private String name;
    /**图片 */
    private String img;
    /**描述 */
    private String description;
}
