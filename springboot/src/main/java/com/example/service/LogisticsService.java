package com.example.service;

import com.example.entity.Logistics;
import com.example.entity.LogisticsTrack;
import com.example.mapper.LogisticsMapper;
import com.example.mapper.LogisticsTrackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 物流信息服务类
 */
@Service
public class LogisticsService {

    @Autowired
    private LogisticsMapper logisticsMapper;

    @Autowired
    private LogisticsTrackMapper logisticsTrackMapper;

    /**
     * 创建物流信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void insert(Logistics logistics) {
        logistics.setCreateTime(new Date());
        logistics.setUpdateTime(new Date());
        logisticsMapper.insert(logistics);

        // 创建初始物流轨迹
        LogisticsTrack track = new LogisticsTrack();
        track.setLogisticsId(logistics.getId());
        track.setStatus(logistics.getLogisticsStatus());
        track.setDescription(getStatusDescription(logistics.getLogisticsStatus()));
        track.setLocation("系统");
        track.setTime(new Date());
        logisticsTrackMapper.insert(track);
    }

    /**
     * 更新物流信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Logistics logistics) {
        // 获取原物流信息
        Logistics oldLogistics = logisticsMapper.selectById(logistics.getId());
        if (oldLogistics != null &&
                logistics.getLogisticsStatus() != null &&
                !logistics.getLogisticsStatus().equals(oldLogistics.getLogisticsStatus())) {
            // 状态发生变化，添加物流轨迹
            LogisticsTrack track = new LogisticsTrack();
            track.setLogisticsId(logistics.getId());
            track.setStatus(logistics.getLogisticsStatus());
            track.setDescription(getStatusDescription(logistics.getLogisticsStatus()));
            track.setLocation("系统");
            track.setTime(new Date());
            logisticsTrackMapper.insert(track);
        }

        logistics.setUpdateTime(new Date());
        logisticsMapper.updateById(logistics);
    }

    /**
     * 根据ID查询物流信息
     */
    public Logistics selectById(Integer id) {
        return logisticsMapper.selectById(id);
    }

    /**
     * 根据订单ID查询物流信息
     */
    public Logistics selectByOrderId(Long orderId) {
        return logisticsMapper.selectByOrderId(orderId);
    }

    /**
     * 查询所有物流信息
     */
    public List<Logistics> selectAll(Logistics logistics) {
        return logisticsMapper.selectAll(logistics);
    }

    /**
     * 分页查询物流信息
     */
    public Map<String, Object> selectPage(Integer pageNum, Integer pageSize, String orderNo, String logisticsNo) {
        // 计算offset值
        Integer offset = (pageNum - 1) * pageSize;
        List<Logistics> list = logisticsMapper.selectPage(pageNum, pageSize, orderNo, logisticsNo, offset);
        Integer total = logisticsMapper.selectCount(orderNo, logisticsNo);
        return Map.of("list", list, "total", total);
    }

    /**
     * 获取物流轨迹
     */
    public List<LogisticsTrack> getTrackByLogisticsId(Integer logisticsId) {
        return logisticsTrackMapper.selectByLogisticsId(logisticsId);
    }

    /**
     * 根据订单ID获取物流轨迹
     */
    public List<LogisticsTrack> getTrackByOrderId(Long orderId) {
        Logistics logistics = selectByOrderId(orderId);
        if (logistics != null) {
            return getTrackByLogisticsId(logistics.getId());
        }
        return null;
    }

    /**
     * 批量添加物流轨迹
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchAddTracks(List<LogisticsTrack> tracks) {
        if (tracks != null && !tracks.isEmpty()) {
            logisticsTrackMapper.batchInsert(tracks);
        }
    }

    /**
     * 获取状态描述
     */
    private String getStatusDescription(Integer status) {
        switch (status) {
            case 0:
                return "订单已创建，等待发货";
            case 1:
                return "商家已发货";
            case 2:
                return "快递正在运输中";
            case 3:
                return "快递已送达";
            default:
                return "未知状态";
        }
    }
}
