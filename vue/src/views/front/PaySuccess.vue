<template>
  <div
    class="pay-page"
    style="padding: 20px; max-width: 1200px; margin: 0 auto"
  >
    <!-- 返回按钮 -->
    <BackButton to="/front/orderlist" text="返回订单列表" />

    <!-- 加载中：骨架屏 -->
    <el-skeleton v-if="loading" style="margin-top: 20px">
      <el-skeleton-item
        variant="card"
        style="width: 100%; height: 700px"
      ></el-skeleton-item>
    </el-skeleton>

    <!-- 支付成功页面内容 -->
    <div v-else class="pay-content">
      <!-- 步骤条：确认订单 → 支付 → 完成 -->
      <el-steps :active="2" finish-status="success" style="margin-bottom: 30px">
        <el-step title="确认订单信息" status="finish" />
        <el-step title="支付订单" status="finish" />
        <el-step title="订单完成" />
      </el-steps>

      <!-- 核心内容：支付成功信息 + 订单信息 -->
      <el-row :gutter="20">
        <el-col :span="12" :offset="6">
          <!-- 支付成功卡片 -->
          <div class="card pay-card" style="margin-bottom: 20px">
            <div
              class="success-info"
              style="text-align: center; padding: 40px 0"
            >
              <!-- 成功图标 -->
              <el-icon :size="80" style="color: #67c23a; margin-bottom: 30px">
                <CircleCheck />
              </el-icon>

              <!-- 成功信息 -->
              <h2 style="margin: 0 0 20px 0; font-size: 24px; color: #303133">
                支付成功！
              </h2>
              <p style="margin: 0 0 40px 0; font-size: 16px; color: #606266">
                您的订单已支付完成，感谢您的购买！
              </p>
            </div>
          </div>

          <!-- 订单信息卡片 -->
          <div class="card">
            <div class="card-header" style="margin: 20px">
              <h3 style="margin: 0; font-size: 16px; color: #303133">
                订单信息
              </h3>
            </div>

            <div class="amount-list" style="padding: 0 20px 20px 20px">
              <div class="amount-item">
                <span class="label">订单编号：</span>
                <span class="value">{{ orderNo }}</span>
              </div>
              <div class="amount-item">
                <span class="label">支付金额：</span>
                <span class="value">¥{{ amount }}</span>
              </div>
              <div class="amount-item">
                <span class="label">支付时间：</span>
                <span class="value">{{ payTime }}</span>
              </div>
            </div>

            <div class="pay-buttons" style="margin: 0 20px 20px 20px">
              <el-button
                type="primary"
                size="large"
                style="width: 100%; margin-bottom: 10px"
                @click="handleToOrderDetail"
              >
                查看订单详情
              </el-button>
              <el-button
                type="text"
                style="width: 100%; color: #909399"
                @click="handleToIndex"
              >
                返回首页
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import router from "@/router/index.js";
import { ElMessage } from "element-plus";
import BackButton from "@/components/BackButton.vue";

// 订单信息
const orderNo = ref(router.currentRoute.value.query.orderNo || "");
const amount = ref(router.currentRoute.value.query.amount || "0.00");
const payTime = ref(new Date().toLocaleString());
const loading = ref(false); // 加载状态

// 查看订单详情
const handleToOrderDetail = () => {
  if (orderNo.value) {
    // 跳转到订单列表页面
    router.push("/front/orderlist");
  } else {
    ElMessage.warning("订单信息不完整");
  }
};

// 返回首页
const handleToIndex = () => {
  router.push("/front/home");
};

onMounted(() => {
  // 可以在这里调用接口，根据订单号更新订单状态
  console.log("支付成功，订单号：", orderNo.value);
});
</script>

<style scoped>
/* 基础卡片样式（与Pay页面保持一致） */
.card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 20px;
}

.pay-content {
  width: 100%;
}

/* 金额列表样式 */
.amount-list {
  border-bottom: 1px dashed #ebeef5;
  padding-bottom: 20px;
}

.amount-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
}

.amount-item .label {
  color: #606266;
}

.amount-item .value {
  color: #303133;
  font-weight: 500;
}

/* 支付按钮样式 */
.pay-buttons .el-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

/* 成功信息样式 */
.success-info {
  text-align: center;
}
</style>
