package com.example.mapper;

import com.example.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 非遗分类Mapper接口
 */
@Mapper
public interface AddressMapper {

    int insert(Address address);

    void updateById(Address address);

    void deleteById(Integer id);

    @Select("select * from `address` where id = #{id}")
    Address selectById(Integer id);

    List<Address> selectAll(Address address);

    //使当前地址设为默认，默认地址只能有一个，需先将当前用户的所有地址的默认设为0，再将当前地址的默认设为1
    // 取消用户所有默认地址
    int cancelAllDefaultByUserId(@Param("userId") Integer userId);

    // 设置指定地址为默认
    int setDefaultById(@Param("id") Integer id);
}
