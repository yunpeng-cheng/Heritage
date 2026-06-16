package com.example.service;

import com.example.entity.HeritageVideo;
import com.example.mapper.HeritageVideoMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务层方法
 */
@Service
public class HeritageVideoService {

    @Resource
    private HeritageVideoMapper heritageVideoMapper;

    public void add(HeritageVideo heritageVideo) {

        heritageVideoMapper.insert(heritageVideo);
    }

    public void updateById(HeritageVideo heritageVideo) {
        heritageVideoMapper.updateById(heritageVideo);
    }

    public void deleteById(Integer id) {
        heritageVideoMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            heritageVideoMapper.deleteById(id);
        }
    }

    public HeritageVideo selectById(Integer id) {
        //浏览量加1
        heritageVideoMapper.updatePlayCount(id);
        return heritageVideoMapper.selectById(id);
    }

    public List<HeritageVideo> selectAll(HeritageVideo heritageVideo) {
        return heritageVideoMapper.selectAll(heritageVideo);
    }

    public PageInfo<HeritageVideo> selectPage(HeritageVideo heritageVideo, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HeritageVideo> list = heritageVideoMapper.selectAll(heritageVideo);
        return PageInfo.of(list);
    }

}
