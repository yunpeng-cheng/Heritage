package com.example.service;

import com.example.entity.EnrollComment;
import com.example.mapper.EnrollCommentMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollCommentService {

    @Resource
    private EnrollCommentMapper enrollCommentMapper;
    
    /**
     * 添加评价
     */
    public void add(EnrollComment comment) {
        enrollCommentMapper.insert(comment);
    }
    
    /**
     * 根据活动ID查询评价
     */
    public List<EnrollComment> selectByActivityId(Integer activityId) {
        return enrollCommentMapper.selectByActivityId(activityId);
    }
    
    /**
     * 根据用户ID查询评价
     */
    public List<EnrollComment> selectByUserId(Integer userId) {
        return enrollCommentMapper.selectByUserId(userId);
    }
    
    /**
     * 根据报名ID查询评价
     */
    public EnrollComment selectByEnrollId(Integer enrollId) {
        return enrollCommentMapper.selectByEnrollId(enrollId);
    }
    
    /**
     * 根据活动ID和用户ID查询评价
     */
    public EnrollComment selectByActivityIdAndUserId(Integer activityId, Integer userId) {
        return enrollCommentMapper.selectByActivityIdAndUserId(activityId, userId);
    }
}