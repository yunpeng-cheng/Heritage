package com.example.controller;

import com.example.common.Result;
import com.example.entity.HeritageVideo;
import com.example.service.HeritageVideoService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 非遗视频Controller
 */

@RestController
@RequestMapping("/video")
public class HeritageVideoController {

    @Resource
    private HeritageVideoService heritageVideoService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody HeritageVideo heritageVideo) {
        heritageVideoService.add(heritageVideo);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody HeritageVideo heritageVideo) {
        heritageVideoService.updateById(heritageVideo);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        heritageVideoService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Integer> ids) {
        heritageVideoService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        HeritageVideo heritageVideo = heritageVideoService.selectById(id);
        return Result.success(heritageVideo);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(HeritageVideo heritageVideo) {
        List<HeritageVideo> list = heritageVideoService.selectAll(heritageVideo);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(HeritageVideo heritageVideo,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<HeritageVideo> pageInfo = heritageVideoService.selectPage(heritageVideo, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}