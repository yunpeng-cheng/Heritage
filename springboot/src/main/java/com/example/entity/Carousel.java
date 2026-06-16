package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Carousel {

    /**ID */
    private Integer id;
    /**非遗 */
    private Integer heritageId;
    /**图片 */
    private String img;
    private String heritageName;


}
