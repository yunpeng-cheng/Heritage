package com.example.mapper;

import com.example.entity.LogisticsTrack;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物流轨迹Mapper接口
 */
@Mapper
public interface LogisticsTrackMapper {

    int insert(LogisticsTrack track);

    @Select("select * from `logistics_track` where logistics_id = #{logisticsId} order by time desc")
    List<LogisticsTrack> selectByLogisticsId(Integer logisticsId);

    /**
     * 批量插入物流轨迹
     */
    void batchInsert(@Param("tracks") List<LogisticsTrack> tracks);
}
