<template>
  <div
    class="order-detail"
    style="width: 80%; margin: 0 auto; padding: 20px 0; min-height: 100vh"
  >
    <!-- 返回按钮 -->
    <BackButton text="返回订单列表" />

    <!-- 订单状态卡片 -->
    <el-card shadow="never" class="status-card" style="margin-bottom: 20px">
      <div class="status-header">
        <h2>订单详情</h2>
        <el-tag :type="orderStatusType" size="large">{{
          orderStatusText
        }}</el-tag>
      </div>
      <div class="order-basic">
        <div class="order-item">
          <span class="label">订单编号：</span>
          <span class="value">{{ order.orderNo }}</span>
        </div>
        <div class="order-item">
          <span class="label">下单时间：</span>
          <span class="value">{{ formatDate(order.createTime) }}</span>
        </div>
        <div class="order-item">
          <span class="label">支付状态：</span>
          <span class="value">{{ payStatusText }}</span>
        </div>
        <div class="order-item">
          <span class="label">支付时间：</span>
          <span class="value">{{
            order.payTime ? formatDate(order.payTime) : "未支付"
          }}</span>
        </div>
      </div>
    </el-card>

    <!-- 收货信息 -->
    <el-card shadow="never" class="address-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>收货信息</span>
        </div>
      </template>
      <div class="address-info">
        <div class="address-item">
          <span class="value">{{ order.address || "暂无信息" }}</span>
        </div>
      </div>
    </el-card>

    <!-- 商品信息 -->
    <el-card shadow="never" class="goods-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>商品信息</span>
        </div>
      </template>
      <div class="goods-info">
        <div class="goods-item">
          <div class="goods-image">
            <el-image
              :src="order.goodsCover"
              fit="cover"
              style="width: 80px; height: 80px; border-radius: 4px"
            ></el-image>
          </div>
          <div class="goods-details">
            <h3 class="goods-name">{{ order.goodsName }}</h3>
            <div class="goods-price">¥ {{ formatPrice(order.goodsPrice) }}</div>
            <div class="goods-quantity">数量：{{ order.buyNum }}件</div>
          </div>
          <div class="goods-total">¥ {{ formatPrice(order.totalAmount) }}</div>
        </div>
      </div>
    </el-card>

    <!-- 物流信息 -->
    <el-card
      v-if="logistics"
      shadow="never"
      class="logistics-card"
      style="margin-bottom: 20px"
    >
      <template #header>
        <div class="card-header">
          <span>物流信息</span>
        </div>
      </template>
      <div class="logistics-info">
        <div class="logistics-item">
          <span class="label">物流公司：</span>
          <span class="value">{{
            logistics.logisticsCompany || "暂无信息"
          }}</span>
        </div>
        <div class="logistics-item">
          <span class="label">物流单号：</span>
          <span class="value">{{ logistics.logisticsNo || "暂无信息" }}</span>
        </div>
        <div class="logistics-item">
          <span class="label">物流状态：</span>
          <span class="value" :class="['status', logisticsStatusClass]">{{
            logisticsStatusText
          }}</span>
        </div>
      </div>

      <!-- 物流轨迹 -->
      <div v-if="trackList.length > 0" class="logistics-track">
        <h4>物流轨迹</h4>
        <div v-for="track in trackList" :key="track.id" class="track-item">
          <div class="track-time">{{ formatDate(track.time) }}</div>
          <div class="track-content">
            <div class="track-location">{{ track.location }}</div>
            <div class="track-desc">{{ track.description }}</div>
          </div>
        </div>
      </div>
      <div v-else class="no-track">
        <el-empty description="暂无物流轨迹信息"></el-empty>
      </div>
    </el-card>

    <!-- 无物流信息提示 -->
    <el-card
      v-else
      shadow="never"
      class="logistics-card"
      style="margin-bottom: 20px"
    >
      <template #header>
        <div class="card-header">
          <span>物流信息</span>
        </div>
      </template>
      <el-empty description="暂无物流信息" />
    </el-card>

    <!-- 订单操作 -->
    <el-card shadow="never" class="action-card">
      <template #header>
        <div class="card-header">
          <span>订单操作</span>
        </div>
      </template>
      <div class="action-buttons">
        <el-button v-if="order.orderStatus === 0" type="primary" @click="goPay"
          >去支付</el-button
        >
        <el-button
          v-if="order.orderStatus === 2"
          type="primary"
          @click="confirmReceipt"
          >确认收货</el-button
        >
        <el-button v-if="order.orderStatus === 0" @click="cancelOrder"
          >取消订单</el-button
        >
        <el-button @click="contactService">联系客服</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import request from "@/utils/request";
import router from "@/router";
import BackButton from "@/components/BackButton.vue";
import { ElMessage } from "element-plus";

const orderId = ref(0);
const order = ref({
  orderNo: "",
  createTime: "",
  payTime: "",
  orderStatus: 0,
  payStatus: 0,
  goodsName: "",
  goodsCover: "",
  goodsPrice: 0,
  buyNum: 0,
  totalAmount: 0,
  address: "",
  receiverName: "",
  receiverPhone: "",
});
const logistics = ref(null);
const trackList = ref([]);

// 订单状态文本
const orderStatusText = computed(() => {
  const statusMap = {
    0: "待支付",
    1: "待发货",
    2: "待收货",
    3: "已完成",
    4: "已取消",
  };
  return statusMap[order.value.orderStatus] || "未知状态";
});

// 订单状态类型
const orderStatusType = computed(() => {
  const typeMap = {
    0: "warning",
    1: "info",
    2: "success",
    3: "success",
    4: "danger",
  };
  return typeMap[order.value.orderStatus] || "info";
});

// 支付状态文本
const payStatusText = computed(() => {
  const statusMap = {
    0: "未支付",
    1: "已支付",
    2: "支付失败",
  };
  return statusMap[order.value.payStatus] || "未知状态";
});

// 物流状态文本
const logisticsStatusText = computed(() => {
  if (!logistics.value) return "";
  const statusMap = {
    0: "待发货",
    1: "已发货",
    2: "运输中",
    3: "已送达",
  };
  return statusMap[logistics.value.logisticsStatus] || "未知状态";
});

// 物流状态样式
const logisticsStatusClass = computed(() => {
  if (!logistics.value) return "";
  const classMap = {
    0: "status-pending",
    1: "status-shipped",
    2: "status-transporting",
    3: "status-delivered",
  };
  return classMap[logistics.value.logisticsStatus] || "";
});

// 格式化日期
const formatDate = (date) => {
  if (!date) return "";
  const d = new Date(date);
  return d.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
};

// 格式化价格
const formatPrice = (price) => {
  if (!price) return "0.00";
  return parseFloat(price).toFixed(2);
};

// 获取订单详情
const getOrderDetail = () => {
  request
    .get("/heritageOrder/selectById", {
      params: { id: orderId.value },
    })
    .then((res) => {
      if (res.code === "200") {
        order.value = res.data;
        // 获取物流信息
        getLogisticsInfo();
      } else {
        ElMessage.error(res.msg);
      }
    });
};

// 获取物流信息
const getLogisticsInfo = () => {
  request
    .get("/api/logistics/selectByOrderId", {
      params: { orderId: orderId.value },
    })
    .then((res) => {
      if (res.code === "200" && res.data) {
        logistics.value = res.data;
        // 获取物流轨迹
        getLogisticsTrack();
      }
    });
};

// 获取物流轨迹
const getLogisticsTrack = () => {
  if (logistics.value) {
    request
      .get("/api/logistics/track", {
        params: { logisticsId: logistics.value.id },
      })
      .then((res) => {
        if (res.code === "200") {
          trackList.value = res.data || [];
        }
      });
  }
};

// 去支付
const goPay = () => {
  router.push({
    path: "/front/pay",
    query: { orderId: orderId.value },
  });
};

// 确认收货
const confirmReceipt = () => {
  ElMessageBox.confirm("确认收货？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      request
        .put("/heritageOrder/update", {
          id: orderId.value,
          orderStatus: 3,
        })
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("确认收货成功");
            // 更新订单状态
            order.value.orderStatus = 3;
            // 更新物流状态
            if (logistics.value) {
              logistics.value.logisticsStatus = 3;
              // 重新获取物流轨迹
              getLogisticsTrack();
            }
          } else {
            ElMessage.error(res.msg);
          }
        });
    })
    .catch(() => {
      // 取消操作
    });
};

// 取消订单
const cancelOrder = () => {
  ElMessageBox.confirm("确定要取消订单吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      request
        .put("/heritageOrder/update", {
          id: orderId.value,
          orderStatus: 4,
        })
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("订单已取消");
            // 更新订单状态
            order.value.orderStatus = 4;
          } else {
            ElMessage.error(res.msg);
          }
        });
    })
    .catch(() => {
      // 取消操作
    });
};

// 联系客服
const contactService = () => {
  ElMessage.info("请拨打客服电话：400-123-4567");
};

onMounted(() => {
  // 获取订单ID
  const route = router.currentRoute.value;
  orderId.value = parseInt(route.query.id) || 0;
  if (orderId.value > 0) {
    getOrderDetail();
  } else {
    ElMessage.error("订单ID不存在");
    router.push("/front/orderlist");
  }
});
</script>

<style scoped>
.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.status-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.order-basic,
.address-info,
.logistics-info {
  padding: 10px 0;
}

.order-item,
.address-item,
.logistics-item {
  margin-bottom: 10px;
  display: flex;
  align-items: flex-start;
}

.label {
  width: 100px;
  color: #606266;
  flex-shrink: 0;
}

.value {
  flex: 1;
  color: #303133;
  word-break: break-word;
}

.goods-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.goods-image {
  margin-right: 15px;
}

.goods-details {
  flex: 1;
}

.goods-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 10px 0;
  color: #303133;
}

.goods-price {
  font-size: 16px;
  color: #e6a23c;
  font-weight: bold;
  margin-bottom: 5px;
}

.goods-quantity {
  font-size: 14px;
  color: #606266;
}

.goods-total {
  font-size: 18px;
  color: #e6a23c;
  font-weight: bold;
  min-width: 100px;
  text-align: right;
}

.card-header {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: inline-block;
}

.status-pending {
  background-color: #ecf5ff;
  color: #409eff;
}

.status-shipped {
  background-color: #f0f9eb;
  color: #67c23a;
}

.status-transporting {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.status-delivered {
  background-color: #f0f0f0;
  color: #909399;
}

.logistics-track {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.logistics-track h4 {
  margin: 0 0 15px 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.track-item {
  margin-bottom: 15px;
  position: relative;
  padding-left: 20px;
}

.track-item::before {
  content: "";
  position: absolute;
  left: 0;
  top: 5px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #409eff;
}

.track-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.track-location {
  font-weight: 500;
  margin-bottom: 3px;
  color: #303133;
}

.track-desc {
  color: #606266;
  font-size: 14px;
  line-height: 1.4;
}

.no-track {
  padding: 40px 0;
  text-align: center;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 10px 0;
}

@media (max-width: 768px) {
  .order-detail {
    width: 95%;
    padding: 10px 0;
  }

  .label {
    width: 80px;
  }

  .action-buttons {
    flex-wrap: wrap;
  }
}
</style>
