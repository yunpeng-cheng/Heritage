package com.example.mapper;

import com.example.entity.HeritageOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 非遗分类Mapper接口
 */
@Mapper
public interface HeritageOrderMapper {

    int insert(HeritageOrder heritageOrder);

    void updateById(HeritageOrder heritageOrder);

    void deleteById(Integer id);

    @Select("select * from `heritageOrder` where id = #{id}")
    HeritageOrder selectById(Integer id);

    List<HeritageOrder> selectAll(HeritageOrder heritageOrder);

}
