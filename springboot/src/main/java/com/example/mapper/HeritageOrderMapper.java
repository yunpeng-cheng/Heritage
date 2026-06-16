package com.example.mapper;

import com.example.entity.HeritageOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 非遗订单Mapper接口
 */
@Mapper
public interface HeritageOrderMapper {

    int insert(HeritageOrder heritageOrder);

    void updateById(HeritageOrder heritageOrder);

    void deleteById(Long id);

    @Select("select * from `heritage_order` where id = #{id}")
    HeritageOrder selectById(Long id);

    List<HeritageOrder> selectAll(HeritageOrder heritageOrder);

    @Select("select * from `heritage_order` where order_no = #{orderNo}")
    HeritageOrder selectByOrderNo(Long orderNo);

    /**
     * 查询超时的未支付订单（创建时间超过30分钟且状态为待支付）
     */
    @Select("select * from `heritage_order` where order_status = 0 and create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)")
    List<HeritageOrder> selectTimeoutOrders();

    /**
     * 批量更新订单状态
     */
    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
