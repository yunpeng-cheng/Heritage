package com.example.common;

import com.example.entity.Goods;
import com.example.entity.HeritageOrder;
import com.example.mapper.GoodsMapper;
import com.example.mapper.HeritageOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单超时自动取消定时任务（30分钟未支付自动取消）
 */
@Slf4j
@Component
public class OrderTimeoutCancelJob implements Job {

    @Autowired
    private HeritageOrderMapper heritageOrderMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("===== 开始执行订单超时自动取消任务 =====");
        try {
            // 1. 查询超时的未支付订单
            List<HeritageOrder> timeoutOrders = heritageOrderMapper.selectTimeoutOrders();

            if (timeoutOrders.isEmpty()) {
                log.info("没有需要取消的超时订单");
                return;
            }

            log.info("发现 {} 个超时未支付订单需要取消", timeoutOrders.size());

            // 2. 收集需要更新的订单ID和需要恢复库存的商品
            List<Long> orderIds = new ArrayList<>();
            List<Goods> goodsToUpdate = new ArrayList<>();

            for (HeritageOrder order : timeoutOrders) {
                orderIds.add(order.getId());

                // 恢复商品库存
                Goods goods = goodsMapper.selectById(order.getGoodsId());
                if (goods != null) {
                    goods.setStock(goods.getStock() + order.getBuyNum());
                    goodsToUpdate.add(goods);
                    log.info("订单 {} - 恢复商品 {} 库存 {} 件",
                            order.getOrderNo(), goods.getName(), order.getBuyNum());
                }
            }

            // 3. 批量更新订单状态为已取消（状态4）
            if (!orderIds.isEmpty()) {
                heritageOrderMapper.batchUpdateStatus(orderIds, 4);
                log.info("已批量取消 {} 个超时订单", orderIds.size());
            }

            // 4. 恢复商品库存
            for (Goods goods : goodsToUpdate) {
                goodsMapper.updateById(goods);
            }

            log.info("===== 订单超时自动取消任务执行完成 =====");
        } catch (Exception e) {
            log.error("订单超时自动取消任务执行失败", e);
            throw new JobExecutionException("订单超时取消失败", e);
        }
    }
}
