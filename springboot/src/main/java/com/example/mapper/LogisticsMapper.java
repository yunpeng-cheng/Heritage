package com.example.mapper;

import com.example.entity.Logistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物流信息Mapper接口
 */
@Mapper
public interface LogisticsMapper {

    int insert(Logistics logistics);

    void updateById(Logistics logistics);

    @Select("select * from `logistics` where id = #{id}")
    Logistics selectById(Integer id);


    Logistics selectByOrderId(Long orderId);

    List<Logistics> selectAll(Logistics logistics);

    /**
     * 分页查询
     */
    List<Logistics> selectPage(@Param("pageNum") Integer pageNum, 
                             @Param("pageSize") Integer pageSize, 
                             @Param("orderNo") String orderNo, 
                             @Param("logisticsNo") String logisticsNo, 
                             @Param("offset") Integer offset);

    /**
     * 查询总数
     */
    Integer selectCount(@Param("orderNo") String orderNo, 
                      @Param("logisticsNo") String logisticsNo);
}
