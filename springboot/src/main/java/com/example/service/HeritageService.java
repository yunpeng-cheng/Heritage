package com.example.service;

import com.example.entity.Account;
import com.example.entity.Collect;
import com.example.entity.Heritage;
import com.example.mapper.CollectMapper;
import com.example.mapper.HeritageMapper;
import com.example.utils.RedisUtils;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class HeritageService {

    private static final String CACHE_KEY_LIST = "hot:heritage:list";
    private static final String CACHE_KEY_PAGE_PREFIX = "hot:heritage:page:";
    private static final String CACHE_KEY_NAME_PREFIX = "hot:heritage:name:";
    private static final String CACHE_KEY_DETAIL_PREFIX = "hot:heritage:detail:";
    private static final long CACHE_TTL_HOURS = 1L;

    @Resource
    private HeritageMapper heritageMapper;
    @Resource
    private CollectMapper collectMapper;
    @Resource
    private RedisUtils redisUtils;

    public void add(Heritage heritage) {
        heritage.setTime(java.time.LocalDateTime.now());
        heritage.setReadCount(0);
        heritageMapper.insert(heritage);
        redisUtils.deleteLike("hot:heritage*");
    }

    public void updateById(Heritage heritage) {
        heritageMapper.updateById(heritage);
        redisUtils.deleteLike("hot:heritage*");
    }

    public void deleteById(Integer id) {
        heritageMapper.deleteById(id);
        redisUtils.deleteLike("hot:heritage*");
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            heritageMapper.deleteById(id);
        }
        redisUtils.deleteLike("hot:heritage*");
    }

    public List<Heritage> selectByName(String heritageName) {
        String key = CACHE_KEY_NAME_PREFIX + heritageName;
        Object cached = redisUtils.get(key);
        if (cached != null) {
            @SuppressWarnings("unchecked")
            List<Heritage> list = (List<Heritage>) cached;
            return list;
        }
        List<Heritage> list = heritageMapper.selectByNameLike(heritageName);
        redisUtils.set(key, list, CACHE_TTL_HOURS, TimeUnit.HOURS);
        return list;
    }

    public List<Heritage> selectAll(Heritage heritage) {
        if (heritage == null || (heritage.getId() == null && heritage.getCategoryId() == null)) {
            Object cached = redisUtils.get(CACHE_KEY_LIST);
            if (cached != null) {
                @SuppressWarnings("unchecked")
                List<Heritage> list = (List<Heritage>) cached;
                return list;
            }
            List<Heritage> list = heritageMapper.selectAll(heritage);
            redisUtils.set(CACHE_KEY_LIST, list, CACHE_TTL_HOURS, TimeUnit.HOURS);
            return list;
        }
        return heritageMapper.selectAll(heritage);
    }

    public PageInfo<Heritage> selectPage(Heritage heritage, Integer pageNum, Integer pageSize) {
        String catId = heritage != null && heritage.getCategoryId() != null
                ? String.valueOf(heritage.getCategoryId()) : "all";
        String key = CACHE_KEY_PAGE_PREFIX + pageNum + ":" + pageSize + ":" + catId;

        Object cached = redisUtils.get(key);
        if (cached != null) {
            @SuppressWarnings("unchecked")
            PageInfo<Heritage> result = (PageInfo<Heritage>) cached;
            return result;
        }

        PageHelper.startPage(pageNum, pageSize);
        List<Heritage> list = heritageMapper.selectAll(heritage);
        PageInfo<Heritage> result = PageInfo.of(list);
        redisUtils.set(key, result, CACHE_TTL_HOURS, TimeUnit.HOURS);
        return result;
    }

    public Heritage selectById(Integer id) {
        Account currentUser = TokenUtils.getCurrentUser();

        Object cached = redisUtils.get(CACHE_KEY_DETAIL_PREFIX + id);
        Heritage heritage;
        if (cached != null) {
            heritage = (Heritage) cached;
        } else {
            heritage = heritageMapper.selectById(id);
            if (heritage != null) {
                redisUtils.set(CACHE_KEY_DETAIL_PREFIX + id, heritage, CACHE_TTL_HOURS, TimeUnit.HOURS);
            }
        }

        if (heritage == null) return null;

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
