package com.example.mapper;

import com.example.entity.HeritageVideo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 非遗分类Mapper接口
 */
@Mapper
public interface HeritageVideoMapper {

    int insert(HeritageVideo heritageVideo);

    void updateById(HeritageVideo heritageVideo);

    void deleteById(Integer id);

    @Select("select * from `heritage_video` where id = #{id}")
    HeritageVideo selectById(Integer id);

    List<HeritageVideo> selectAll(HeritageVideo heritageVideo);

    @Select("update `heritage_video` set play_count = play_count + 1 where id = #{id}")
    void updatePlayCount(Integer id);
}
