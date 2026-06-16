package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {
    /**ID */
    private Integer id;
    /**用户ID */
    private Integer userId;
    /**反馈标题 */
    private String title;
    /**反馈内容 */
    private String content;
    /**反馈图片 */
    private String img;
    /**发布时间 */
    private String time;
    /**反馈回复 */
    private String answer;
    private String userName;
}
