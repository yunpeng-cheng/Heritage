package com.example.service;

import com.example.entity.Activity;
import com.example.mapper.ActivityMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityService {

    @Resource
    private ActivityMapper activityMapper;

    public void add(Activity activity) {
        activity.setNum(0);
        activity.setStatus(0);
        activityMapper.insert(activity);
    }

    public void updateById(Activity activity) {
        activityMapper.updateById(activity);
    }

    public void deleteById(Integer id) {
        activityMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            activityMapper.deleteById(id);
        }
    }

    public List<Activity> selectByName(String activityName) {
        return activityMapper.selectByNameLike( activityName);
    }

    public List<Activity> selectAll(Activity activity) {
        return activityMapper.selectAll(activity);
    }

    public PageInfo<Activity> selectPage(Activity activity, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> list = activityMapper.selectAll(activity);
        return PageInfo.of(list);
    }

    /**
     * 更新活动为未开始状态
     * @param now 当前时间
     * @return 受影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateStatusToNotStart(LocalDateTime now){return activityMapper.updateStatusToNotStart(now);};

    /**
     * 更新活动为进行中状态
     * @param now 当前时间
     * @return 受影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateStatusToOngoing(LocalDateTime now){return activityMapper.updateStatusToOngoing(now);};

    /**
     * 更新活动为已结束状态
     * @param now 当前时间
     * @return 受影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateStatusToEnded(LocalDateTime now){return activityMapper.updateStatusToEnded(now);};

    public Activity selectById(Integer id) {
        return activityMapper.selectById(id);
    }
}

