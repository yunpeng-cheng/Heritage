package com.example.mapper;

import com.example.entity.Collect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 非遗分类Mapper接口
 */
@Mapper
public interface CollectMapper {

    int insert(Collect collect);

    void updateById(Collect collect);

    void deleteById(Integer id);

    @Select("select * from `collect` where id = #{id}")
    Collect selectById(Integer id);

    List<Collect> selectAll(Collect collect);

    @Select("select * from `collect` where heritage_id = #{heritageId} and user_id = #{userId}")
    Collect selectByHeritageIdAndUserId(Integer heritageId, Integer userId);
}
