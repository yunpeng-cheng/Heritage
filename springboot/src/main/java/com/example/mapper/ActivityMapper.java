package com.example.mapper;

import com.example.entity.Activity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityMapper {

    int insert(Activity activity);

    void updateById(Activity activity);

    void deleteById(Integer id);

    @Select("select * from `activity` where name like concat('%', #{name}, '%')")
    List<Activity> selectByNameLike(String activityName);

    List<Activity> selectAll(Activity activity);

    /**
     * 更新活动为「未开始」状态
     * @param now 当前时间
     * @return 受影响行数
     */
    int updateStatusToNotStart(@Param("now") LocalDateTime now);

    /**
     * 更新活动为「进行中」状态
     * @param now 当前时间
     * @return 受影响行数
     */
    int updateStatusToOngoing(@Param("now") LocalDateTime now);

    /**
     * 更新活动为「已结束」状态
     * @param now 当前时间
     * @return 受影响行数
     */
    int updateStatusToEnded(@Param("now") LocalDateTime now);

    /**
     * 根据id查询活动
     * @param id
     * @return
     */
    @Select("select * from `activity` where id = #{id}")
    Activity selectById(Integer id);
}

