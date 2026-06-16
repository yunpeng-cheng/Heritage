package com.example.service;

import com.example.entity.Goods;
import com.example.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 业务层方法
 */
@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    public void add(Goods goods) {
        //创建时间赋值当前时间
        goods.setCreateTime(LocalDateTime.now());

        goodsMapper.insert(goods);
    }

    public void updateById(Goods goods) {
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
    }

    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            goodsMapper.deleteById(id);
        }
    }

    public Goods selectById(Integer id) {
        return goodsMapper.selectById(id);
    }

    public List<Goods> selectAll(Goods goods) {
        //只查询状态为1的
        return goodsMapper.selectAll(goods);
    }

    public PageInfo<Goods> selectPage(Goods goods, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectAll(goods);
        return PageInfo.of(list);
    }

    public void updateStatus(Goods goods) {
        //切换状态
        goods.setStatus(goods.getStatus() == 1 ? 0 : 1);
        goodsMapper.updateById(goods);

    }

    public PageInfo<Goods> selectPageForUser(Goods goods, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectPageForUser(goods);
        return PageInfo.of(list);
    }
}
