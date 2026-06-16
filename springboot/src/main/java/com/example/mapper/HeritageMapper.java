package com.example.mapper;

import com.example.entity.Heritage;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface HeritageMapper {

    int insert(Heritage heritage);

    void updateById(Heritage heritage);

    void deleteById(Integer id);

    @Select("select * from `heritage` where heritage_name like concat('%', #{heritageName}, '%')")
    List<Heritage> selectByNameLike(String heritageName);

    List<Heritage> selectAll(Heritage heritage);

    @Select("select * from `heritage` where id = #{id}")
    Heritage selectById(Integer id);

    @Update("update `heritage` set read_count = read_count + 1 where id = #{id}")
    void updateReadCount(Integer id);
}
