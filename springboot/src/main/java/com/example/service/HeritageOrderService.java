package com.example.service;

import com.example.entity.Goods;
import com.example.entity.HeritageOrder;
import com.example.entity.Logistics;
import com.example.mapper.HeritageOrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 业务层方法
 */
@Service
public class HeritageOrderService {

    @Resource
    private HeritageOrderMapper heritageOrderMapper;

    @Resource
    private GoodsService goodsService;

    @Resource
    private LogisticsService logisticsService;

    @Transactional(rollbackFor = Exception.class)
    public void add(HeritageOrder heritageOrder) {
        // 生成订单号（时间戳+用户ID+随机数）
        heritageOrder.setOrderNo(Long.parseLong(System.currentTimeMillis() + String.valueOf(heritageOrder.getUserId())
                + (int) (Math.random() * 1000)));
        if (heritageOrder == null) {
            throw new RuntimeException("订单参数不能为空");
        }
        if (heritageOrder.getBuyNum() == null || heritageOrder.getBuyNum() <= 0) {
            throw new RuntimeException("购买数量必须大于0");
        }
        if (heritageOrder.getGoodsId() == null) {
            throw new RuntimeException("商品ID不能为空");
        }
        // 2. 安全获取购买数量（避免空指针）
        int buyCount = heritageOrder.getBuyNum(); // 此时已校验非空，可安全拆箱
        // 计算总价
        Integer buyNum = heritageOrder.getBuyNum();
        BigDecimal goodsPrice = heritageOrder.getGoodsPrice();
        // 3. 金额计算：使用 BigDecimal 的 multiply 方法，避免精度丢失
        BigDecimal totalAmount = goodsPrice.multiply(new BigDecimal(buyNum));
        // 4. 金额格式化（可选，确保保留 2 位小数，符合金额展示规范）
        totalAmount = totalAmount.setScale(2, 4); // 四舍五入，保留 2 位小数
        // 5. 赋值给订单总价
        heritageOrder.setTotalAmount(totalAmount);

        // 6. 检查并减少库存
        Goods goods = goodsService.selectById(heritageOrder.getGoodsId());
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        if (goods.getStock() < heritageOrder.getBuyNum()) {
            throw new RuntimeException("库存不足");
        }
        // 减少库存
        goods.setStock(goods.getStock() - heritageOrder.getBuyNum());
        goodsService.updateById(goods);

        // 7. 创建订单
        heritageOrderMapper.insert(heritageOrder);

        // 8. 创建物流信息
        Logistics logistics = new Logistics();
        logistics.setOrderId(heritageOrder.getId());
        logistics.setLogisticsStatus(0); // 初始状态：待发货
        logisticsService.insert(logistics);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateById(HeritageOrder heritageOrder) {
        // 获取原订单信息
        HeritageOrder oldOrder = heritageOrderMapper.selectById(heritageOrder.getId());
        if (oldOrder != null) {
            // 检查订单状态是否变更
            if (heritageOrder.getOrderStatus() != null &&
                    !heritageOrder.getOrderStatus().equals(oldOrder.getOrderStatus())) {
                // 同步更新物流状态
                syncLogisticsStatus(heritageOrder.getId(), heritageOrder.getOrderStatus());
            }
        }
        heritageOrderMapper.updateById(heritageOrder);
    }

    public void deleteById(Long id) {
        heritageOrderMapper.deleteById(id);
    }

    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            heritageOrderMapper.deleteById(id);
        }
    }

    public HeritageOrder selectById(Long id) {
        return heritageOrderMapper.selectById(id);
    }

    public List<HeritageOrder> selectAll(HeritageOrder heritageOrder) {
        return heritageOrderMapper.selectAll(heritageOrder);
    }

    public PageInfo<HeritageOrder> selectPage(HeritageOrder heritageOrder, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HeritageOrder> list = heritageOrderMapper.selectAll(heritageOrder);
        return PageInfo.of(list);
    }

    public HeritageOrder selectByOrderNo(Long orderNo) {
        return heritageOrderMapper.selectByOrderNo(orderNo);
    }

    /**
     * 同步订单状态到物流状态
     */
    private void syncLogisticsStatus(Long orderId, Integer orderStatus) {
        Logistics logistics = logisticsService.selectByOrderId(orderId);
        if (logistics != null) {
            // 只有当物流状态为0（待发货）时，才更新为2（运输中）
            // 避免重复生成物流轨迹
            if (logistics.getLogisticsStatus() == 0 && orderStatus == 2) {
                logistics.setLogisticsStatus(2);
                logisticsService.updateById(logistics);
            } else if (orderStatus == 3) { // 已完成
                logistics.setLogisticsStatus(3);
                logisticsService.updateById(logistics);
            } else if (orderStatus == 4) { // 已取消
                logistics.setLogisticsStatus(0);
                logisticsService.updateById(logistics);
            }
        }
    }

    /**
     * 更新订单状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(Long orderId, Integer orderStatus) {
        HeritageOrder order = heritageOrderMapper.selectById(orderId);
        if (order != null) {
            order.setOrderStatus(orderStatus);
            heritageOrderMapper.updateById(order);
            // 同步物流状态
            syncLogisticsStatus(orderId, orderStatus);
        }
    }
}
