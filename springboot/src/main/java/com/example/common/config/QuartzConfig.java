package com.example.common.config;

import com.example.common.HeritageActivityStatusJob;
import com.example.common.OrderTimeoutCancelJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz定时任务配置
 */
@Configuration
public class QuartzConfig {

        /**
         * 定义任务详情：绑定执行类 - 非遗活动状态更新
         */
        @Bean
        public JobDetail heritageActivityStatusJobDetail() {
                return JobBuilder.newJob(HeritageActivityStatusJob.class)
                                .withIdentity("heritageActivityStatusJob", "activityGroup")
                                .storeDurably() // 无触发器时保留任务
                                .build();
        }

        /**
         * 触发器：每天早上9点01分执行
         * cron表达式：0 1 9 * * ? （秒 分 时 日 月 周 年）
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

        /**
         * 定义任务详情：绑定执行类 - 订单超时取消
         */
        @Bean
        public JobDetail orderTimeoutCancelJobDetail() {
                return JobBuilder.newJob(OrderTimeoutCancelJob.class)
                                .withIdentity("orderTimeoutCancelJob", "orderGroup")
                                .storeDurably()
                                .build();
        }

        /**
         * 触发器：每5分钟执行一次订单超时检查
         * cron表达式：0 0/5 * * * ? （每5分钟执行一次）
         * 测试用：0/30 * * * * ? （每30秒执行一次）
         */
        @Bean
        public Trigger orderTimeoutCancelTrigger() {
                CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule("0 0/5 * * * ?")
                                .withMisfireHandlingInstructionDoNothing();

                return TriggerBuilder.newTrigger()
                                .forJob(orderTimeoutCancelJobDetail())
                                .withIdentity("orderTimeoutCancelTrigger", "orderGroup")
                                .withSchedule(scheduleBuilder)
                                .build();
        }
}
