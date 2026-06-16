package com.example.controller;

import com.alipay.api.AlipayApiException;
import com.example.common.Result;
import com.example.entity.HeritageOrder;
import com.example.service.HeritageOrderService;
import com.example.utils.PayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/alipay")
public class AlipayController {

    @Autowired
    private PayUtil payUtil;

    @Autowired
    private HeritageOrderService heritageOrderService;

    /**
     * 发起支付宝支付请求
     */
    @PostMapping("/pay")
    public Result pay(@RequestBody Map<String, Object> params) {
        try {
            String orderNo = params.get("orderNo").toString();
            Float totalAmount = Float.parseFloat(params.get("totalAmount").toString());
            String subject = params.get("subject").toString();
            // 调用PayUtil生成支付宝支付表单
            String payForm = payUtil.sendRequestToAlipay(orderNo, totalAmount, subject);
            return Result.success(payForm);
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return Result.error("500", "支付宝支付请求失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "系统异常：" + e.getMessage());
        }
    }

    /**
     * 支付宝异步回调通知
     */
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        // 获取支付宝回调参数
        Map<String, String[]> parameterMap = request.getParameterMap();

        // 打印回调参数用于调试
        System.out.println("========== 支付宝异步回调 ==========");
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            System.out.println(entry.getKey() + " = " + String.join(",", entry.getValue()));
        }

        // 获取关键参数
        String outTradeNo = request.getParameter("out_trade_no");
        String tradeStatus = request.getParameter("trade_status");

        // 处理支付成功逻辑
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            System.out.println("支付成功，订单号：" + outTradeNo);
            // 更新订单状态为已支付
            updateOrderStatus(outTradeNo);
        }

        // 必须返回success，否则支付宝会重复通知
        return "success";
    }

    /**
     * 更新订单状态为已支付
     */
    private void updateOrderStatus(String outTradeNo) {
        try {
            // 根据订单号查询订单
            HeritageOrder order = heritageOrderService.selectByOrderNo(Long.parseLong(outTradeNo));
            if (order != null) {
                // 更新支付状态为已支付
                order.setPayStatus(1);
                // 更新订单状态为待发货
                order.setOrderStatus(1);
                // 设置支付时间
                order.setPayTime(LocalDateTime.now());
                // 更新订单
                heritageOrderService.updateById(order);
                System.out.println("订单状态更新成功，订单号：" + outTradeNo);
            } else {
                System.out.println("订单不存在，订单号：" + outTradeNo);
            }
        } catch (Exception e) {
            System.out.println("更新订单状态失败，订单号：" + outTradeNo);
            e.printStackTrace();
        }
    }

    /**
     * 支付宝同步回调
     */
    @GetMapping("/return")
    public RedirectView returnUrl(HttpServletRequest request) {
        // 获取回调参数
        String outTradeNo = request.getParameter("out_trade_no");
        String tradeNo = request.getParameter("trade_no");
        String totalAmount = request.getParameter("total_amount");

        System.out.println("========== 支付宝同步回调 ==========");
        System.out.println("商户订单号：" + outTradeNo);
        System.out.println("支付宝交易号：" + tradeNo);
        System.out.println("支付金额：" + totalAmount);
        String redirectUrl = "http://localhost:5173/front/paysuccess?orderNo=" + outTradeNo + "&amount=" + totalAmount;
        // 更新订单状态为已支付（同步回调也更新，确保订单状态正确）
        updateOrderStatus(outTradeNo);

        // 重定向到前端支付成功页面
        return new RedirectView(redirectUrl);
    }

    /**
     * 查询订单支付状态
     */
    @GetMapping("/query/{orderNo}")
    public Result query(@PathVariable String orderNo) {
        String result = payUtil.query(orderNo);
        return Result.success(result);
    }
}
