package com.example.service;

import com.example.entity.Account;
import com.example.entity.Collect;
import com.example.entity.Heritage;
import com.example.mapper.CollectMapper;
import com.example.mapper.HeritageMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

    @Service
    public class HeritageService {

        @Resource
        private HeritageMapper heritageMapper;
        @Resource
        private CollectMapper collectMapper;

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

        public Heritage selectById(Integer id) {
            Account currentUser = TokenUtils.getCurrentUser();
            Heritage heritage = heritageMapper.selectById(id);
            // 只有当用户已登录时才检查收藏状态
            if (currentUser != null) {
                Collect collect = collectMapper.selectByHeritageIdAndUserId(id, currentUser.getId());
                heritage.setUserCollect(collect != null);
            } else {
                heritage.setUserCollect(false);
            }
            heritageMapper.updateReadCount(id);
            return heritage;

        }
    }

