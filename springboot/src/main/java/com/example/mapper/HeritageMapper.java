package com.example.mapper;

import com.example.entity.Heritage;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface HeritageMapper {

    int insert(Heritage heritage);

    void updateById(Heritage heritage);

    void deleteById(Integer id);

    @Select("select * from `heritage` where heritage_name like concat('%', #{heritageName}, '%')")
    List<Heritage> selectByNameLike(String heritageName);

    List<Heritage> selectAll(Heritage heritage);

}
