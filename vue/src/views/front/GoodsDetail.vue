<template>
  <div
    class="goods-detail"
    style="padding: 20px; max-width: 1200px; margin: 0 auto"
  >
    <!-- 返回按钮 -->
    <BackButton text="返回" />

    <!-- 加载中：骨架屏 -->
    <el-skeleton v-if="loading" style="margin-top: 20px">
      <el-skeleton-item
        variant="card"
        style="width: 100%; height: 600px"
      ></el-skeleton-item>
    </el-skeleton>

    <!-- 商品详情内容：仅当 goods 有效时渲染 -->
    <div
      v-else-if="data.goods && Object.keys(data.goods).length"
      class="detail-content"
    >
      <el-row :gutter="20">
        <el-col :span="14">
          <div class="basic-info">
            <h1 class="goods-title">{{ data.goods.name || "未知商品" }}</h1>
            <p class="goods-code">
              商品编号：{{ data.goods.goodsCode || "无编号" }}
            </p>
            <p class="goods-price">¥ {{ formatPrice(data.goods.price) }}</p>
            <p
              class="goods-stock"
              :style="{ color: data.goods.stock <= 0 ? '#f56c6c' : '#67c23a' }"
            >
              库存状态：{{
                data.goods.stock <= 0
                  ? "库存不足"
                  : `剩余 ${data.goods.stock} 件`
              }}
            </p>
            <p class="goods-desc">
              <span class="label">商品简介：</span>
              {{ data.goods.description || "暂无简介" }}
            </p>

            <!-- 操作按钮：禁用条件优化，更严谨 -->
            <div class="opt-buttons" style="margin-top: 30px">
              <!-- <el-button
                type="primary"
                size="large"
                :disabled="isBtnDisabled"
                icon="ShoppingCart"
                @click="handleAddCart"
              >
                加入购物车
              </el-button> -->
              <el-button
                type="success"
                size="large"
                style="margin-left: 20px"
                @click="handleBuyNow"
              >
                立即购买
              </el-button>
            </div>
          </div>
        </el-col>

        <!-- 新增：商品图片展示（补充详情页核心内容） -->
        <el-col :span="10">
          <div>
            <el-image
              :src="
                data.goods.coverImg ||
                'https://cube.elemecdn.com/6/94/4d3ea53c084bad693452525e48258fcjg.jpeg'
              "
              fit="contain"
              style="width: 100%; height: 400px; border-radius: 8px"
              placeholder="加载图片中..."
            ></el-image>
          </div>
        </el-col>
      </el-row>

      <!-- 商品详情（富文本）：绑定富文本数据，优化样式 -->
      <div
        class="content-detail"
        style="
          margin-top: 40px;
          padding-top: 40px;
          border-top: 1px dashed #ebeef5;
        "
      >
        <h3 style="font-size: 18px; margin-bottom: 20px; color: #303133">
          商品详情
        </h3>
        <div
          class="rich-content"
          v-html="data.goods.content || '<p>暂无详细介绍</p>'"
        ></div>
      </div>
    </div>

    <!-- 加载失败/商品不存在 -->
    <el-empty description="商品不存在或已下架，请返回列表页重试！" v-else>
      <el-button type="primary" @click="handleBackList">返回商品列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage } from "element-plus";
import BackButton from "@/components/BackButton.vue";

// 响应式数据
const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  id: router.currentRoute.value.query.id, // 从路由参数获取商品ID
  goods: {}, // 商品详情数据，初始化为空对象（避免undefined）
  formVisible: false,
  form: {},
  rules: {
    name: [{ required: true, message: "请输入姓名", trigger: "blur" }],
    phone: [{ required: true, message: "请输入电话", trigger: "blur" }],
  },
});
const formRef = ref();
const loading = ref(true); // 加载状态

// 计算属性：按钮禁用条件（抽离出来，提高可读性和可维护性）
const isBtnDisabled = computed(() => {
  const { goods } = data;
  return goods.stock <= 0 || goods.status === 0 || !goods.id;
});

// ========== 工具方法 ==========
/**
 * 格式化商品价格（避免空指针，保留2位小数）
 * @param {Number|String} price 商品价格
 * @returns {String} 格式化后的价格
 */
const formatPrice = (price) => {
  if (!price && price !== 0) return "0.00";
  return Number(price).toFixed(2);
};

// ========== 业务方法 ==========
/**
 * 获取商品详情（核心方法，完善异常处理和兜底）
 */
const getGoodsDetail = async () => {
  // 1. 前置校验：无商品ID时，直接终止请求，更新状态
  if (!data.id) {
    loading.value = false;
    ElMessage.warning("无效的商品ID");
    return;
  }

  try {
    request.get("/goods/selectById/" + data.id).then((res) => {
      data.goods = res.data;
      //   打印goods数据
      console.log(data.goods);
      console.log(data.id);
    });
  } catch (error) {
    // 6. 捕获网络异常（如404、500、断网）
    console.error("商品详情请求异常：", error);
    ElMessage.error("网络异常，无法获取商品详情");
    data.goods = {};
  } finally {
    // 7. 无论成功/失败，最终都关闭加载状态（闭环）
    loading.value = false;
  }
};

/**
 * 加入购物车（占位方法，可后续完善）
 */
const handleAddCart = () => {
  // 可补充登录校验、加入购物车接口请求等逻辑
  if (!data.user.id) {
    ElMessage.warning("请先登录再操作");
    router.push("/login");
    return;
  }
  ElMessage.success("加入购物车成功");
};

/**
 * 立即购买（占位方法，可后续完善）
 */
const handleBuyNow = () => {
  if (!data.user.id) {
    ElMessage.warning("请先登录再操作");
    router.push("/login");
    return;
  }
  ElMessage.info("即将跳转到结算页面");
  // 后续可跳转至订单结算页，携带商品ID等参数
  router.push(`/front/orderconfirm?goodsId=${data.goods.id}`);
};

/**
 * 返回商品列表
 */
const handleBackList = () => {
  router.push("/front/goods");
};

// ========== 初始化 ==========
onMounted(() => {
  // 调用商品详情获取方法（取消注释，正常执行）
  getGoodsDetail();
});
</script>

<style scoped>
/* 商品标题 */
.goods-title {
  font-size: 24px;
  color: #303133;
  margin: 0 0 15px 0;
  line-height: 1.4;
}

/* 商品编号/价格 */
.goods-code {
  font-size: 14px;
  color: #909399;
  margin: 0 0 20px 0;
}

.goods-price {
  font-size: 28px;
  color: #e6a23c;
  font-weight: bold;
  margin: 0 0 15px 0;
}

/* 商品库存/简介 */
.goods-stock {
  font-size: 16px;
  margin: 0 0 15px 0;
}

.goods-desc {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.goods-desc .label {
  font-weight: 500;
  color: #303133;
}

/* 商品图片容器 */
.goods-img {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400px;
  background-color: #fafafa;
  border-radius: 8px;
}

/* 富文本详情 */
.rich-content {
  font-size: 15px;
  color: #606266;
  line-height: 1.8;
  min-height: 200px;
}

.rich-content img {
  max-width: 100%;
  height: auto;
  margin: 10px 0;
  border-radius: 4px;
}

/* 操作按钮 hover 优化 */
.opt-buttons .el-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}
</style>