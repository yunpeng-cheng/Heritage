<template>
  <div
    class="goods-list"
    style="padding: 20px; max-width: 1200px; margin: 0 auto"
  >
    <!-- 筛选栏 -->
    <el-card shadow="never" class="search-card" style="margin-bottom: 10px">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="data.name" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getGoodsList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 商品列表 -->
    <div v-if="data.goodsList.length > 0" class="goods-card-container">
      <el-card
        v-for="goods in data.goodsList"
        :key="goods.id"
        class="goods-card"
        @click="toGoodsDetail(goods.id)"
      >
        <!-- 商品封面 -->
        <div class="goods-cover">
          <el-image
            :src="goods.coverImg"
            fit="cover"
            style="width: 100%; height: 200px; border-radius: 8px"
          ></el-image>
          <el-tag
            v-if="goods.status === 1"
            type="danger"
            style="position: absolute; top: 10px; left: 10px"
            >已下架</el-tag
          >
        </div>

        <!-- 商品信息 -->
        <div class="goods-info" style="padding: 15px 0">
          <h3 class="goods-name" :title="goods.name">{{ goods.name }}</h3>
          <p class="goods-price">¥ {{ goods.price.toFixed(2) }}</p>
          <p class="goods-stock">库存：{{ goods.stock }} 件</p>
          <p class="goods-desc" :title="goods.description || '暂无简介'">
            {{ goods.description }}
          </p>
        </div>
      </el-card>
    </div>

    <!-- 空列表提示 -->
    <el-empty
      description="暂无符合条件的商品，请更换筛选条件重试！"
      v-else
    ></el-empty>

    <!-- 分页组件 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="data.pageNum"
      :page-sizes="[12, 24, 48]"
      :page-size="data.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="data.total"
      style="margin-top: 30px; text-align: right"
      v-if="data.total > 0"
    >
    </el-pagination>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  tableData: [],
  total: 0,
  pageNum: 1, // 当前的页码
  pageSize: 12, // 每页的个数
  name: null,
  goodsList: [],
  colors: ["red", "orange", "#9600e4"],
});

// ========== 响应式数据 ==========
// 搜索表单
const searchForm = reactive({
  heritageId: "",
});

// ========== 核心方法 ==========
/**
 * 获取商品列表
 */
const getGoodsList = () => {
  request
    .get("/goods/selectPageForUser", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name,
      },
    })
    .then((res) => {
      if (res.code === "200") {
        data.goodsList = res.data?.list || [];
        data.total = res.data?.total;
      } else {
        ElMessage.error(res.msg);
      }
    });
};
getGoodsList();

/**
 * 重置筛选条件
 */
const resetSearch = () => {
  searchForm.heritageId = "";
  pageNum.value = 1;
  getGoodsList();
};

/**
 * 分页大小改变
 */
const handleSizeChange = (val) => {
  pageSize.value = val;
  getGoodsList();
};

/**
 * 当前页改变
 */
const handleCurrentChange = (val) => {
  pageNum.value = val;
  getGoodsList();
};

/**
 * 跳转到商品详情页
 */
const toGoodsDetail = (goodsId) => {
  router.push({
    path: "/front/goodsdetail",
    query: { id: goodsId },
  });
};

// ========== 初始化 ==========
onMounted(() => {
  getGoodsList();
});
</script>

<style scoped>
/* 筛选栏样式调整 */
.search-card {
  padding: 10px 15px;
  margin-bottom: 10px;
}

.search-form {
  margin: 0;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 10px;
}

.search-form :deep(.el-form-item__label) {
  padding-right: 5px;
  line-height: 32px;
}

.search-form :deep(.el-input) {
  width: 200px;
}

.search-form :deep(.el-input__wrapper) {
  height: 32px;
}

.search-form :deep(.el-button) {
  height: 32px;
  padding: 0 15px;
  font-size: 14px;
}

/* 商品卡片容器 - 栅格布局 */
.goods-card-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

/* 商品卡片 */
.goods-card {
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.goods-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-5px);
}

/* 商品名称 */
.goods-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 10px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 商品价格 */
.goods-price {
  font-size: 18px;
  color: #e6a23c;
  font-weight: bold;
  margin: 0 0 8px 0;
}

/* 商品库存/简介 */
.goods-stock,
.goods-desc {
  font-size: 14px;
  color: #606266;
  margin: 0 0 6px 0;
}

.goods-desc {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

/* 操作按钮 */
.goods-opt {
  text-align: right;
}
</style>