package com.example.mapper;

import com.example.entity.EnrollComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EnrollCommentMapper {
    /**
     * 插入评价
     */
    int insert(EnrollComment comment);
    
    /**
     * 根据活动ID查询评价
     */
    List<EnrollComment> selectByActivityId(@Param("activityId") Integer activityId);
    
    /**
     * 根据用户ID查询评价
     */
    List<EnrollComment> selectByUserId(@Param("userId") Integer userId);
    
    /**
     * 根据报名ID查询评价
     */
    EnrollComment selectByEnrollId(@Param("enrollId") Integer enrollId);
    
    /**
     * 根据活动ID和用户ID查询评价
     */
    EnrollComment selectByActivityIdAndUserId(@Param("activityId") Integer activityId, @Param("userId") Integer userId);
}