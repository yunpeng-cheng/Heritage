package com.example.common;

import com.example.service.ActivityService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 非遗活动状态自动更新定时任务（纯MyBatis原生版）
 */
@Slf4j
@Component
public class HeritageActivityStatusJob implements Job {

    @Autowired
    private ActivityService activityService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("===== 开始执行非遗活动状态自动更新任务 =====");
        LocalDateTime now = LocalDateTime.now(); // 获取当前时间
        try {
            // 1. 更新未开始状态
            int notStartCount = activityService.updateStatusToNotStart(now);
            log.info("更新为【未开始】状态的活动数量：{}", notStartCount);
            // 2. 更新进行中状态
            int ongoingCount = activityService.updateStatusToOngoing(now);
            log.info("更新为【进行中】状态的活动数量：{}", ongoingCount);
            // 3. 更新已结束状态
            int endedCount = activityService.updateStatusToEnded(now);
            log.info("更新为【已结束】状态的活动数量：{}", endedCount);
            log.info("===== 非遗活动状态自动更新任务执行完成 =====");
        } catch (Exception e) {
            log.error("非遗活动状态自动更新任务执行失败", e);
            throw new JobExecutionException("活动状态更新失败", e);
        }
    }
}