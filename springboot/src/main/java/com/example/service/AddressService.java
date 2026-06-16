package com.example.service;

import com.example.entity.Address;
import com.example.mapper.AddressMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 业务层方法
 */
@Service
public class AddressService {

    @Resource
    private AddressMapper addressMapper;

    public void add(Address address) {

        addressMapper.insert(address);
    }

    public void updateById(Address address) {
        addressMapper.updateById(address);
    }

    public void deleteById(Integer id) {
        addressMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            addressMapper.deleteById(id);
        }
    }

    public Address selectById(Integer id) {
        return addressMapper.selectById(id);
    }

    public List<Address> selectAll(Address address) {
        return addressMapper.selectAll(address);
    }

    public PageInfo<Address> selectPage(Address address, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Address> list = addressMapper.selectAll(address);
        return PageInfo.of(list);
    }

    @Transactional
    public int setDefault(Integer id, Integer userId) {
        // 第一步：取消该用户所有默认地址
        addressMapper.cancelAllDefaultByUserId(userId);
        // 第二步：设置指定地址为默认
        return addressMapper.setDefaultById(id);
    }
}
