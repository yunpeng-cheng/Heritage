package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Collect {
    /**ID */
    private Integer id;
    /**非遗ID */
    private Integer heritageId;
    /**用户ID */
    private Integer userId;
    /**时间 */
    private String time;
    /**非遗名称 */
    private String heritageName;
    /**非遗图片 */
    private String heritageImg;
    /**用户头像 */
    private String userName;
}
