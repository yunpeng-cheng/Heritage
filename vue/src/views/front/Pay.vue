<template>
  <div
    class="pay-page"
    style="padding: 20px; max-width: 1200px; margin: 0 auto"
  >
    <!-- 返回按钮 -->
    <BackButton text="返回" />

    <!-- 加载中：骨架屏 -->
    <el-skeleton v-if="loading" style="margin-top: 20px">
      <el-skeleton-item
        variant="card"
        style="width: 100%; height: 700px"
      ></el-skeleton-item>
    </el-skeleton>

    <!-- 支付页面内容 -->
    <div v-else-if="data.order" class="pay-content">
      <!-- 步骤条：确认订单 → 支付 → 完成 -->
      <el-steps :active="1" finish-status="success" style="margin-bottom: 30px">
        <el-step title="确认订单信息" />
        <el-step title="支付订单" status="finish" />
        <el-step title="订单完成" />
      </el-steps>

      <!-- 核心内容：订单结算 + 支付方式选择 -->
      <el-row :gutter="20">
        <el-col :span="12" :offset="6">
          <!-- 订单结算卡片 -->
          <div class="card pay-card" style="margin-bottom: 20px">
            <h3 style="margin: 0 0 20px 0; font-size: 16px; color: #303133">
              订单结算
            </h3>

            <div class="amount-list">
              <div class="amount-item">
                <span class="label">商品总价：</span>
                <span class="value"
                  >¥
                  {{
                    formatPrice(data.order.goodsPrice * data.order.buyNum)
                  }}</span
                >
              </div>
              <div class="amount-item total">
                <span class="label">实付金额：</span>
                <span class="value"
                  >¥ {{ formatPrice(data.order.totalAmount) }}</span
                >
              </div>
            </div>

            <div class="pay-buttons" style="margin-top: 30px">
              <el-button
                type="primary"
                size="large"
                style="width: 100%"
                :disabled="payLoading"
                @click="submitPay"
                :loading="payLoading"
              >
                立即支付
              </el-button>
              <el-button
                type="text"
                style="width: 100%; margin-top: 10px; color: #909399"
                @click="handleCancelPay"
              >
                取消支付
              </el-button>
            </div>
          </div>

          <!-- 支付方式选择 -->
          <div class="card">
            <div class="card-header" style="margin: 20px">
              <h3 style="margin: 0; font-size: 16px; color: #303133">
                选择支付方式
              </h3>
            </div>

            <div class="pay-method-list">
              <div
                class="pay-method-item"
                :class="{ active: selectedPayMethod === item.value }"
                v-for="item in payMethodOptions"
                :key="item.value"
                @click="selectedPayMethod = item.value"
              >
                <div style="display: flex; align-items: center">
                  <img
                    :src="item.icon"
                    alt="item.label"
                    style="width: 30px; height: 30px; margin-right: 8px"
                  />
                  <span style="font-size: 14px; color: #303133">{{
                    item.label
                  }}</span>
                </div>
                <el-radio
                  v-model="selectedPayMethod"
                  :label="item.value"
                  style="margin-left: auto"
                ></el-radio>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 订单不存在/加载失败 -->
    <!-- <el-empty v-else description="订单信息加载失败或订单不存在，请返回重试！">
      <el-button type="primary" @click="handleBackOrderList">
        返回订单列表
      </el-button>
    </el-empty> -->

    <!-- 支付成功弹窗 -->
    <el-dialog
      title="支付结果"
      v-model="payResultVisible"
      width="40%"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <div style="text-align: center; padding: 20px 0">
        <el-icon :size="60" style="color: #67c23a; margin-bottom: 20px">
          <CircleCheck />
        </el-icon>
        <h3 style="margin: 0; font-size: 18px; color: #303133">支付成功！</h3>
        <p style="margin: 10px 0 0 0; color: #606266">
          您的订单已支付完成，订单编号：{{ data.order.orderNo }}
        </p>
      </div>
      <template #footer>
        <span class="dialog-footer" style="text-align: center; display: block">
          <el-button type="primary" @click="handleToOrderDetail">
            查看订单详情
          </el-button>
          <el-button @click="handleToIndex">返回首页</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage, ElMessageBox } from "element-plus";
import BackButton from "@/components/BackButton.vue";

// 响应式数据
const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  orderId: router.currentRoute.value.query.orderNo, // 从路由获取订单ID
  order: {}, // 订单详情数据
});

// 检查是否是支付成功后的回调
const isPaySuccess =
  router.currentRoute.value.query.paySuccess === "true" ||
  router.currentRoute.value.query.pay_success === "true";

// 基础变量
const loading = ref(true); // 页面加载状态
const payLoading = ref(false); // 支付请求加载状态
const payResultVisible = ref(false); // 支付结果弹窗
const selectedPayMethod = ref("alipay"); // 默认选中支付宝支付

// 支付方式选项（可扩展）
const payMethodOptions = ref([
  { label: "支付宝", value: "alipay", icon: "/src/assets/imgs/zfb.png" },
]);

// ========== 工具方法 ==========
/**
 * 格式化价格（保留2位小数，避免空指针）
 * @param {Number|String} price 价格
 * @returns {String} 格式化后的价格
 */
const formatPrice = (price) => {
  if (!price && price !== 0) return "0.00";
  return Number(price).toFixed(2);
};

/**
 * 登录校验（未登录跳转登录页）
 */
const checkLogin = () => {
  if (!data.user || !data.user.id) {
    ElMessage.warning("请先登录后再进行支付");
    router.push("/login");
    return false;
  }
  return true;
};

// ========== 订单相关方法 ==========
/**
 * 获取订单详情（支付页初始化）
 */
const getOrderDetail = async () => {
  if (!checkLogin()) {
    loading.value = false;
    return Promise.resolve();
  }

  if (!data.orderId) {
    loading.value = false;
    ElMessage.warning("无效的订单ID");
    return Promise.resolve();
  }

  try {
    const res = await request.get(
      `/heritageOrder/selectByOrderNo/${data.orderId}`
    );
    if (res.code === "200") {
      data.order = res.data || {};
      // 校验订单状态（只能支付待支付订单）
      // 如果是支付成功后的回调，不显示无法支付的提示
      if (data.order.orderStatus !== 0 && !isPaySuccess) {
        ElMessage.warning(
          `当前订单状态为：${getOrderStatusText(
            data.order.orderStatus
          )}，无法支付`
        );
        data.order = {};
      }
    } else {
      ElMessage.error(res.msg || "获取订单信息失败");
      data.order = {};
    }
  } catch (error) {
    console.error("获取订单详情失败：", error);
    ElMessage.error("网络异常，无法获取订单信息");
    data.order = {};
  } finally {
    loading.value = false;
  }
  return Promise.resolve();
};

/**
 * 获取订单状态文本
 * @param {Number} status 订单状态码
 * @returns {String} 状态文本
 */
const getOrderStatusText = (status) => {
  const statusMap = {
    0: "待支付",
    1: "待发货",
    2: "待收货",
    3: "已完成",
    4: "已取消",
  };
  return statusMap[status] || "未知状态";
};

// ========== 支付相关方法 ==========
/**
 * 提交支付
 */
const submitPay = async () => {
  try {
    await ElMessageBox.confirm(
      `确认使用支付宝支付¥${formatPrice(data.order.totalAmount)}？`,
      "支付确认",
      {
        type: "warning",
        confirmButtonText: "确认支付",
        cancelButtonText: "取消",
      }
    );

    payLoading.value = true;

    // 支付宝支付
    const res = await request.post("/api/alipay/pay", {
      orderNo: data.order.orderNo,
      totalAmount: data.order.totalAmount,
      subject: data.order.goodsName,
    });

    // 生成支付宝支付页面
    if (res.code === "200" && res.data) {
      // 创建一个div容器来存放支付宝返回的表单HTML
      const div = document.createElement("div");
      div.innerHTML = res.data;
      document.body.appendChild(div);

      // 获取表单并提交
      const form = div.querySelector("form");
      if (form) {
        form.submit();
      } else {
        ElMessage.error("支付表单生成失败");
      }
    } else {
      ElMessage.error(res.msg || "支付请求失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("支付失败：", error);
      ElMessage.error("网络异常，支付请求失败");
    }
  } finally {
    payLoading.value = false;
  }
};

/**
 * 获取支付方式文本
 * @param {String} value 支付方式值
 * @returns {String} 支付方式文本
 */
const getPayMethodText = (value) => {
  const methodMap = {
    wechat: "微信支付",
    alipay: "支付宝",
    bank: "银行卡支付",
    balance: "余额支付",
  };
  return methodMap[value] || "未知支付方式";
};

/**
 * 取消支付
 */
const handleCancelPay = () => {
  ElMessageBox.confirm(
    "确定取消支付吗？未支付的订单将在30分钟后自动关闭",
    "取消支付",
    {
      type: "info",
      confirmButtonText: "确认取消",
      cancelButtonText: "继续支付",
    }
  ).then(() => {
    router.push(`/front/goodsdetail?id=${data.order.goodsId}`);
  });
};

// ========== 页面跳转方法 ==========
/**
 * 返回订单列表
 */
const handleBackOrderList = () => {
  router.push("/front/orderList");
};

/**
 * 查看订单详情
 */
const handleToOrderDetail = () => {
  payResultVisible.value = false;
  router.push(`/front/orderlist`);
};

/**
 * 返回首页
 */
const handleToIndex = () => {
  payResultVisible.value = false;
  router.push("/");
};

// ========== 初始化 ==========
onMounted(() => {
  getOrderDetail().then(() => {
    // 如果是支付成功后的回调，显示支付成功弹窗
    if (isPaySuccess && data.order && data.order.orderNo) {
      payResultVisible.value = true;
    }
  });
});
</script>

<style scoped>
/* 基础卡片样式（与原页面保持一致） */
.card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 20px;
}
.pay-content {
  width: 100%;
}

/* 支付方式选项 */
.pay-method-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.pay-method-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.pay-method-item:hover {
  border-color: #409eff;
}

.pay-method-item.active {
  border-color: #409eff;
  background-color: #f0f7ff;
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
}

.amount-item.total {
  font-size: 18px;
  font-weight: bold;
  margin-top: 10px;
}

.amount-item.total .value {
}
</style>