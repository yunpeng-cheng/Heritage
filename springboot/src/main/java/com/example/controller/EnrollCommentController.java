package com.example.controller;

import com.example.common.Result;
import com.example.entity.EnrollComment;
import com.example.service.EnrollCommentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class EnrollCommentController {

    @Resource
    private EnrollCommentService enrollCommentService;
    
    /**
     * 添加评价
     */
    @PostMapping("/add")
    public Result add(@RequestBody EnrollComment comment) {
        enrollCommentService.add(comment);
        return Result.success();
    }
    
    /**
     * 根据活动ID查询评价
     */
    @GetMapping("/selectByActivityId")
    public Result selectByActivityId(@RequestParam Integer activityId) {
        List<EnrollComment> list = enrollCommentService.selectByActivityId(activityId);
        return Result.success(list);
    }
    
    /**
     * 根据用户ID查询评价
     */
    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId) {
        List<EnrollComment> list = enrollCommentService.selectByUserId(userId);
        return Result.success(list);
    }
    
    /**
     * 根据活动ID和用户ID查询评价
     */
    @GetMapping("/selectByActivityIdAndUserId")
    public Result selectByActivityIdAndUserId(
            @RequestParam Integer activityId, 
            @RequestParam Integer userId) {
        EnrollComment comment = enrollCommentService.selectByActivityIdAndUserId(activityId, userId);
        return Result.success(comment);
    }
}