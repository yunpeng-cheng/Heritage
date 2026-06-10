<template>
  <div
    class="order-confirm"
    style="padding: 20px; max-width: 1200px; margin: 0 auto"
  >
    <!-- 返回按钮 -->
    <BackButton text="返回上级" />

    <!-- 加载中：骨架屏 -->
    <el-skeleton v-if="loading" style="margin-top: 20px">
      <el-skeleton-item
        variant="card"
        style="width: 100%; height: 800px"
      ></el-skeleton-item>
    </el-skeleton>

    <!-- 结算页面内容：仅当数据加载完成且有效时渲染 -->
    <div v-else-if="isDataValid" class="confirm-content">
      <!-- 步骤条：确认订单 → 支付 → 完成 -->
      <el-steps :active="0" finish-status="success" style="margin-bottom: 30px">
        <el-step title="确认订单信息" />
        <el-step title="支付订单" />
        <el-step title="订单完成" />
      </el-steps>

      <el-row :gutter="20">
        <!-- 左侧：订单信息（地址、商品） -->
        <el-col :span="16">
          <!-- 收货地址模块 -->
          <div class="card" style="margin-bottom: 20px">
            <div class="card-header">
              <h3 style="margin: 0; font-size: 16px; color: #303133">
                收货地址
              </h3>
              <el-button
                type="text"
                @click="handleAddressManage"
                style="color: #409eff"
              >
                管理地址
              </el-button>
            </div>

            <!-- 地址选择：有地址时展示列表，无地址时提示新增 -->
            <div class="address-content" style="margin-top: 15px">
              <div v-if="data.addressList.length" class="address-list">
                <div
                  class="address-item"
                  :class="{ active: selectedAddress.id === item.id }"
                  v-for="item in data.addressList"
                  :key="item.id"
                  @click="selectAddress(item)"
                >
                  <div class="address-info">
                    <p class="receiver">
                      {{ item.receiverName }} {{ item.receiverPhone }}
                    </p>
                    <p class="address-detail">
                      {{ item.addressInfor }} {{ item.detailAddress }}
                    </p>
                    <el-tag
                      v-if="item.isDefault === 1"
                      size="small"
                      type="success"
                      style="margin-top: 5px"
                    >
                      默认地址
                    </el-tag>
                  </div>
                </div>
              </div>

              <div v-else class="no-address">
                <el-empty description="暂无收货地址，请先添加！">
                  <el-button type="primary" @click="handleAddressManage">
                    新增地址
                  </el-button>
                </el-empty>
              </div>
            </div>
          </div>

          <!-- 商品信息模块 -->
          <div class="card" style="margin-bottom: 20px">
            <div class="card-header">
              <h3 style="margin: 0; font-size: 16px; color: #303133">
                商品信息
              </h3>
            </div>

            <div class="goods-content" style="margin-top: 15px">
              <el-table
                :data="[data.goods]"
                border
                style="width: 100%"
                show-header="false"
              >
                <el-table-column width="100">
                  <template v-slot="scope">
                    <el-image
                      :src="
                        scope.row.coverImg ||
                        'https://cube.elemecdn.com/6/94/4d3ea53c084bad693452525e48258fcjg.jpeg'
                      "
                      fit="cover"
                      style="width: 80px; height: 80px; border-radius: 4px"
                    ></el-image>
                  </template>
                </el-table-column>
                <el-table-column>
                  <template v-slot="scope">
                    <p style="margin: 0; font-size: 14px; color: #303133">
                      {{ scope.row.name || "未知商品" }}
                    </p>
                    <p
                      style="margin: 5px 0 0 0; font-size: 12px; color: #909399"
                    >
                      商品编号：{{ scope.row.goodsCode || "无" }}
                    </p>
                  </template>
                </el-table-column>
                <el-table-column width="100" align="center">
                  <template v-slot="scope">
                    ¥ {{ formatPrice(scope.row.price) }}
                  </template>
                </el-table-column>
                <el-table-column width="100" align="center">
                  <template v-slot="scope">
                    <el-input-number
                      v-model="buyCount"
                      :min="1"
                      :max="scope.row.stock || 1"
                      @change="calcTotalAmount"
                      style="width: 80px"
                      >{{ buyCount }}</el-input-number
                    >
                  </template>
                </el-table-column>
                <el-table-column width="100" align="center">
                  <template v-slot="scope">
                    ¥ {{ formatPrice(scope.row.price * buyCount) }}
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-col>

        <!-- 右侧：订单结算 -->
        <el-col :span="8">
          <div class="card pay-card">
            <h3 style="margin: 0 0 20px 0; font-size: 16px; color: #303133">
              订单结算
            </h3>

            <div class="amount-list">
              <div class="amount-item">
                <span class="label">商品总价：</span>
                <span class="value">¥ {{ formatPrice(goodsAmount) }}</span>
              </div>
              <div class="amount-item">
                <span class="label">数量：</span>
                <span class="value">{{ buyCount }} 件</span>
              </div>
              <div class="amount-item total">
                <span class="label">订单总价：</span>
                <span class="value">¥ {{ formatPrice(totalAmount) }}</span>
              </div>
            </div>

            <div class="pay-buttons" style="margin-top: 30px">
              <el-button
                type="primary"
                size="large"
                style="width: 100%"
                :disabled="!selectedAddress.id || data.goods.stock <= 0"
                @click="submitOrder"
                :loading="submitLoading"
              >
                提交订单并支付
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 数据无效/加载失败 -->
    <el-empty v-else description="订单信息加载失败，请返回商品详情页重试！">
      <el-button type="primary" @click="handleBackGoodsDetail">
        返回商品详情页
      </el-button>
    </el-empty>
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
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"), // 当前登录用户
  goodsId: router.currentRoute.value.query.goodsId, // 从路由获取商品ID
  goods: {}, // 商品详情
  addressList: [], // 用户收货地址列表
});

// 基础变量
const loading = ref(true); // 加载状态
const submitLoading = ref(false); // 提交订单加载状态
const buyCount = ref(1); // 购买数量
const selectedAddress = ref({}); // 选中的收货地址

// 计算属性：金额相关（抽离逻辑，提高可维护性）
// 商品金额
const goodsAmount = computed(() => {
  return Number(data.goods.price || 0) * buyCount.value;
});
// 订单总价
const totalAmount = computed(() => {
  return goodsAmount.value;
});

// 计算属性：数据是否有效（控制页面渲染）
const isDataValid = computed(() => {
  return data.goods.id && data.user.id;
});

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
    ElMessage.warning("请先登录后再结算订单");
    router.push("/login");
    return false;
  }
  return true;
};

// ========== 金额计算方法 ==========
/**
 * 重新计算总金额（购买数量变化时调用）
 */
const calcTotalAmount = () => {
  // 自动修正数量（防止超出库存）
  if (buyCount.value > (data.goods.stock || 1)) {
    buyCount.value = data.goods.stock || 1;
    ElMessage.warning(`库存不足，最大可购买${data.goods.stock}件`);
  }
};

// ========== 地址操作方法 ==========
/**
 * 选择收货地址
 * @param {Object} address 地址对象
 */
const selectAddress = (address) => {
  selectedAddress.value = address;
  ElMessage.success(`已选择收货地址：${address.receiverName}`);
};

/**
 * 跳转到地址管理页
 */
const handleAddressManage = () => {
  // 跳转后返回当前页面
  router.push({
    path: "/front/address",
    query: { backUrl: router.currentRoute.value.fullPath },
  });
};

// ========== 订单操作方法 ==========
/**
 * 获取商品详情
 */
const getGoodsDetail = async () => {
  if (!data.goodsId) {
    loading.value = false;
    ElMessage.warning("无效的商品ID");
    return;
  }

  try {
    const res = await request.get(`/goods/selectById/${data.goodsId}`);
    if (res.code === "200") {
      data.goods = res.data || {};
      // 初始化购买数量（默认1，不超过库存）
      buyCount.value = Math.min(1, data.goods.stock || 1);
    } else {
      ElMessage.error(res.msg || "获取商品信息失败");
      data.goods = {};
    }
  } catch (error) {
    console.error("获取商品详情失败：", error);
    ElMessage.error("网络异常，无法获取商品信息");
    data.goods = {};
  }
};

/**
 * 获取用户收货地址列表
 */
const getAddressList = async () => {
  if (!checkLogin()) return;

  try {
    const res = await request.get("/address/selectPage", {
      params: {
        pageNum: 1,
        pageSize: 100, // 一次性获取所有地址
        userId: data.user.id,
      },
    });
    if (res.code === "200") {
      data.addressList = res.data?.list || [];
      // 默认选中第一个地址（优先默认地址）
      const defaultAddress = data.addressList.find(
        (item) => item.isDefault === 1
      );
      selectedAddress.value = defaultAddress || data.addressList[0] || {};
    } else {
      ElMessage.error(res.msg || "获取收货地址失败");
      data.addressList = [];
    }
  } catch (error) {
    console.error("获取地址列表失败：", error);
    ElMessage.error("网络异常，无法获取收货地址");
    data.addressList = [];
  }
};

/**
 * 提交订单
 */
const submitOrder = async () => {
  // 前置校验
  if (!selectedAddress.value.id) {
    ElMessage.warning("请选择收货地址");
    return;
  }
  if (data.goods.stock <= 0) {
    ElMessage.warning("商品库存不足，无法下单");
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确认提交订单？订单总价：¥${formatPrice(totalAmount.value)}`,
      "订单确认",
      {
        type: "warning",
        confirmButtonText: "确认提交",
        cancelButtonText: "取消",
      }
    );

    submitLoading.value = true;
    // 提交订单
    const res = await request.post("/heritageOrder/add", {
      userId: data.user.id,
      goodsId: data.goods.id,
      goodsName: data.goods.name,
      goodsCover: data.goods.coverImg,
      goodsPrice: data.goods.price,
      buyNum: buyCount.value,
      totalAmount: totalAmount.value,
      addressId: selectedAddress.value.id,
      address: `${selectedAddress.value.receiverName} ${selectedAddress.value.receiverPhone}
       ${selectedAddress.value.addressInfor}${selectedAddress.value.detailAddress}`,
    });

    if (res.code === "200") {
      ElMessage.success("订单提交成功，即将跳转到支付页面");
      console.log("订单ID：", res);
      // 跳转到支付页面（携带订单ID）
      setTimeout(() => {
        router.push(`/front/pay?orderNo=${res.data.orderNo}`);
      }, 1500);
    } else {
      ElMessage.error(res.msg || "订单提交失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("提交订单失败：", error);
      ElMessage.error("网络异常，订单提交失败");
    }
  } finally {
    submitLoading.value = false;
  }
};

/**
 * 返回商品详情页
 */
const handleBackGoodsDetail = () => {
  router.push(`/front/goodsdetail?id=${data.goodsId}`);
};

// ========== 初始化 ==========
onMounted(async () => {
  if (!checkLogin()) {
    loading.value = false;
    return;
  }

  // 并行加载商品和地址数据
  await Promise.all([getGoodsDetail(), getAddressList()]);
  loading.value = false;
});
</script>

<style scoped>
/* 基础卡片样式 */
.card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 20px;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 收货地址样式 */
.address-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.address-item {
  width: calc(50% - 7.5px);
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.address-item:hover {
  border-color: #409eff;
}

.address-item.active {
  border-color: #409eff;
  background-color: #f0f7ff;
}

.address-info .receiver {
  font-size: 14px;
  color: #303133;
  margin: 0 0 5px 0;
}

.address-info .address-detail {
  font-size: 13px;
  color: #606266;
  margin: 0;
  line-height: 1.5;
}

.no-address {
  padding: 20px 0;
  text-align: center;
}

/* 结算卡片样式 */
.pay-card {
  position: sticky;
  top: 20px;
}

.amount-list {
  border-bottom: 1px dashed #ebeef5;
  padding-bottom: 20px;
}

.amount-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  font-size: 14px;
}

.amount-item.label {
  color: #606266;
}

.amount-item.value {
  color: #303133;
}

.amount-item.total {
  font-size: 16px;
  font-weight: bold;
  margin-top: 10px;
}

.amount-item.total .value {
  color: #e6a23c;
}

/* 按钮样式优化 */
.pay-buttons .el-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}
</style>