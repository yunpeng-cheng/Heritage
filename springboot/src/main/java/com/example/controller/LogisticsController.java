package com.example.controller;

import com.example.common.Result;
import com.example.entity.Logistics;
import com.example.entity.LogisticsTrack;
import com.example.service.LogisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 物流信息控制器
 */
@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {

    @Autowired
    private LogisticsService logisticsService;

    /**
     * 添加物流信息
     */
    @PostMapping("/add")
    public Result add(@RequestBody Logistics logistics) {
        logisticsService.insert(logistics);
        return Result.success();
    }

    /**
     * 更新物流信息
     */
    @PutMapping("/update")
    public Result update(@RequestBody Logistics logistics) {
        logisticsService.updateById(logistics);
        return Result.success();
    }

    /**
     * 根据ID查询物流信息
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {
        Logistics logistics = logisticsService.selectById(id);
        return Result.success(logistics);
    }

    /**
     * 根据订单ID查询物流信息
     */
    @GetMapping("/selectByOrderId")
    public Result selectByOrderId(@RequestParam Long orderId) {
        Logistics logistics = logisticsService.selectByOrderId(orderId);
        return Result.success(logistics);
    }

    /**
     * 分页查询物流信息
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String logisticsNo) {
        Map<String, Object> result = logisticsService.selectPage(pageNum, pageSize, orderNo, logisticsNo);
        return Result.success(result);
    }

    /**
     * 根据物流ID获取物流轨迹
     */
    @GetMapping("/track")
    public Result getTrack(@RequestParam Integer logisticsId) {
        List<LogisticsTrack> tracks = logisticsService.getTrackByLogisticsId(logisticsId);
        return Result.success(tracks);
    }

    /**
     * 根据订单ID获取物流轨迹
     */
    @GetMapping("/trackByOrderId")
    public Result getTrackByOrderId(@RequestParam Long orderId) {
        List<LogisticsTrack> tracks = logisticsService.getTrackByOrderId(orderId);
        return Result.success(tracks);
    }

    /**
     * 批量添加物流轨迹
     */
    @PostMapping("/batchAddTracks")
    public Result batchAddTracks(@RequestBody List<LogisticsTrack> tracks) {
        logisticsService.batchAddTracks(tracks);
        return Result.success();
    }
}
