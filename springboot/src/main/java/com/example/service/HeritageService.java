package com.example.service;

import com.example.entity.Heritage;
import com.example.mapper.HeritageMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

    @Service
    public class HeritageService {

        @Resource
        private HeritageMapper heritageMapper;

        public void add(Heritage heritage) {
            heritage.setTime(java.time.LocalDateTime.now());
            heritage.setReadCount(0);
            heritageMapper.insert(heritage);
        }

        public void updateById(Heritage heritage) {
            heritageMapper.updateById(heritage);
        }

        public void deleteById(Integer id) {
            heritageMapper.deleteById(id);
        }

        public void deleteBatch(List<Integer> ids) {
            for (Integer id : ids) {
                heritageMapper.deleteById(id);
            }
        }

        public List<Heritage> selectByName(String heritageName) {
            return heritageMapper.selectByNameLike( heritageName);
        }

        public List<Heritage> selectAll(Heritage heritage) {
            return heritageMapper.selectAll(heritage);
        }

        public PageInfo<Heritage> selectPage(Heritage heritage, Integer pageNum, Integer pageSize) {
            PageHelper.startPage(pageNum, pageSize);
            List<Heritage> list = heritageMapper.selectAll(heritage);
            return PageInfo.of(list);
        }

    }

