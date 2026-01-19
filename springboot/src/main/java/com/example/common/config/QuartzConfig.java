package com.example.common.config;

import com.example.common.HeritageActivityStatusJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz定时任务配置
 */
@Configuration
public class QuartzConfig {

    /**
     * 定义任务详情：绑定定时任务执行类
     */
    @Bean
    public JobDetail heritageActivityStatusJobDetail() {
        return JobBuilder.newJob(HeritageActivityStatusJob.class)
                .withIdentity("heritageActivityStatusJob", "activityGroup")
                .storeDurably() // 无触发器关联时保留任务
                .build();
    }

    /**
     * 定义触发器：每天凌晨1点执行
     * cron表达式：0 0 1 * * ? （秒 分 时 日 月 周 年）
     * 测试用：0/30 * * * * ? （每30秒执行一次）
     */
    @Bean
    public Trigger heritageActivityStatusTrigger() {
        CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule("0 1 9 * * ?")
                .withMisfireHandlingInstructionDoNothing(); // 错过执行则忽略

        return TriggerBuilder.newTrigger()
                .forJob(heritageActivityStatusJobDetail())
                .withIdentity("heritageActivityStatusTrigger", "activityGroup")
                .withSchedule(scheduleBuilder)
                .build();
    }
}