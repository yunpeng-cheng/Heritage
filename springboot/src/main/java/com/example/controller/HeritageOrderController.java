package com.example.controller;

import com.example.common.Result;
import com.example.entity.HeritageOrder;
import com.example.service.HeritageOrderService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

//import jakarta.validation.Valid;
/**
 * 非遗分类Controller
 */

@RestController
@RequestMapping("/heritageOrder")
public class HeritageOrderController {

    @Resource
    private HeritageOrderService heritageOrderService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody HeritageOrder heritageOrder) {
        heritageOrderService.add(heritageOrder);
        return Result.success(heritageOrder);
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody HeritageOrder heritageOrder) {
        heritageOrderService.updateById(heritageOrder);
        return Result.success();
    }

    /**
     * 单个删除
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        heritageOrderService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/delete/batch")
    public Result delete(@RequestBody List<Long> ids) {
        heritageOrderService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 单个查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Long id) {
        HeritageOrder heritageOrder = heritageOrderService.selectById(id);
        return Result.success(heritageOrder);
    }

    /**
     * 单个查询（订单编号）
     */
    @GetMapping("/selectByOrderNo/{orderNo}")
    public Result selectByOrderNo(@PathVariable Long orderNo) {
        HeritageOrder heritageOrder = heritageOrderService.selectByOrderNo(orderNo);
        return Result.success(heritageOrder);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(HeritageOrder heritageOrder) {
        List<HeritageOrder> list = heritageOrderService.selectAll(heritageOrder);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(HeritageOrder heritageOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<HeritageOrder> pageInfo = heritageOrderService.selectPage(heritageOrder, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}