package com.example.service;

import com.example.entity.HeritageOrder;
import com.example.mapper.HeritageOrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务层方法
 */
@Service
public class HeritageOrderService {

    @Resource
    private HeritageOrderMapper heritageOrderMapper;

    public void add(HeritageOrder heritageOrder) {

        heritageOrderMapper.insert(heritageOrder);
    }

    public void updateById(HeritageOrder heritageOrder) {
        heritageOrderMapper.updateById(heritageOrder);
    }

    public void deleteById(Integer id) {
        heritageOrderMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            heritageOrderMapper.deleteById(id);
        }
    }

    public HeritageOrder selectById(Integer id) {
        return heritageOrderMapper.selectById(id);
    }

    public List<HeritageOrder> selectAll(HeritageOrder heritageOrder) {
        return heritageOrderMapper.selectAll(heritageOrder);
    }

    public PageInfo<HeritageOrder> selectPage(HeritageOrder heritageOrder, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HeritageOrder> list = heritageOrderMapper.selectAll(heritageOrder);
        return PageInfo.of(list);
    }

}
