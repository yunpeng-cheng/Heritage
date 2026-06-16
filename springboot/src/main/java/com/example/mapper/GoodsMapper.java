package com.example.mapper;

import com.example.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 非遗商品Mapper接口
 */
@Mapper
public interface GoodsMapper {

    int insert(Goods goods);

    void updateById(Goods goods);

    void deleteById(Integer id);

    @Select("select * from `goods` where id = #{id}")
    Goods selectById(Integer id);

    List<Goods> selectAll(Goods goods);

    @Update("update `goods` set status = #{status} where id = #{id}")
    void updateStatus(Integer id, String status);

    List<Goods> selectPageForUser(Goods goods);
}
