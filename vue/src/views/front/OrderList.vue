<template>
  <div class="main-content" style="width: 80%">
    <!-- 返回按钮 -->
    <BackButton to="/front/person" text="返回" />

    <!-- 导航菜单
    <el-card shadow="never" class="nav-card" style="margin-bottom: 20px">
      <el-menu :default-active="activeMenu" mode="horizontal" router>
        <el-menu-item index="/front/person">个人信息</el-menu-item>
        <el-menu-item index="/front/orderlist">我的订单</el-menu-item>
        <el-menu-item index="/front/usercollect">我的收藏</el-menu-item>
        <el-menu-item index="/front/userenroll">我的报名</el-menu-item>
        <el-menu-item index="/front/userfeedback">我的反馈</el-menu-item>
      </el-menu>
    </el-card> -->

    <div style="font-size: 20px; font-weight: 400; margin-bottom: 20px">
      我的订单（{{ data.total }}）
    </div>

    <!-- 搜索栏 -->
    <div class="card" style="margin-bottom: 5px">
      <el-input
        v-model="searchForm.orderNo"
        prefix-icon="Search"
        style="width: 240px; margin-right: 10px"
        placeholder="请输入订单编号查询"
        clearable
        @clear="resetSearch"
      ></el-input>
      <el-select
        v-model="searchForm.orderStatus"
        placeholder="订单状态"
        style="width: 150px; margin-right: 10px"
      >
        <el-option label="全部" value=""></el-option>
        <el-option label="待支付" value="0"></el-option>
        <el-option label="待发货" value="1"></el-option>
        <el-option label="待收货" value="2"></el-option>
        <el-option label="已完成" value="3"></el-option>
        <el-option label="已取消" value="4"></el-option>
      </el-select>
      <el-button type="info" plain @click="getOrderList">查询</el-button>
      <el-button
        type="warning"
        plain
        style="margin: 0 10px"
        @click="resetSearch"
        >重置</el-button
      >
    </div>

    <!-- 订单列表表格 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table stripe tooltip-effect="dark" :data="data.orderList">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="orderNo" label="订单编号" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip
          ><template v-slot="scope">
            <a
              @click="goToDetail(scope.row)"
              style="cursor: pointer; color: #409eff"
              >{{ scope.row.goodsName }}</a
            >
          </template></el-table-column
        >
        <el-table-column label="商品图片" width="100">
          <template v-slot="scope">
            <el-image
              :src="scope.row.goodsCover"
              style="width: 60px; height: 60px; border-radius: 4px"
              fit="cover"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="goodsPrice" label="单价">
          <template v-slot="scope">
            ¥{{ formatPrice(scope.row.goodsPrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="buyNum" label="数量"></el-table-column>
        <el-table-column prop="totalAmount" label="总金额">
          <template v-slot="scope">
            <span style="color: #e6a23c; font-weight: bold"
              >¥{{ formatPrice(scope.row.totalAmount) }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="订单状态">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row.orderStatus)">{{
              getStatusText(scope.row.orderStatus)
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间">
          <template v-slot="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template v-slot="scope">
            <el-button
              v-if="scope.row.orderStatus === 0"
              type="primary"
              size="small"
              @click="handlePay(scope.row)"
              >支付</el-button
            >
            <el-button
              v-if="scope.row.orderStatus === 2"
              type="success"
              size="small"
              @click="handleConfirm(scope.row)"
              >确认收货</el-button
            >
            <el-button
              v-if="scope.row.orderStatus === 0"
              type="danger"
              size="small"
              @click="handleCancel(scope.row)"
              >取消</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 空列表提示 -->
    <el-empty
      description="暂无订单记录"
      v-if="data.orderList.length === 0"
    ></el-empty>

    <!-- 分页组件 -->
    <div class="card" v-if="data.total">
      <el-pagination
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
        background
        layout="total, prev, pager, next"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage, ElMessageBox } from "element-plus";
import BackButton from "@/components/BackButton.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  total: 0,
  pageNum: 1,
  pageSize: 10,
  orderList: [],
});

// 搜索表单
const searchForm = reactive({
  orderNo: "",
  orderStatus: "",
});

// 计算当前活跃菜单
const activeMenu = computed(() => {
  return router.currentRoute.value.path;
});

// ========== 工具方法 ==========
/**
 * 格式化日期
 */
const formatDate = (date) => {
  if (!date) return "";
  return new Date(date).toLocaleString();
};

/**
 * 格式化价格
 */
const formatPrice = (price) => {
  if (!price && price !== 0) return "0.00";
  return Number(price).toFixed(2);
};

/**
 * 获取订单状态文本
 */
const getStatusText = (status) => {
  const statusMap = {
    0: "待支付",
    1: "待发货",
    2: "待收货",
    3: "已完成",
    4: "已取消",
  };
  return statusMap[status] || "未知状态";
};

/**
 * 获取订单状态标签类型
 */
const getStatusType = (status) => {
  const typeMap = {
    0: "warning",
    1: "info",
    2: "primary",
    3: "success",
    4: "danger",
  };
  return typeMap[status] || "default";
};

// ========== 核心方法 ==========
/**
 * 获取订单列表
 */
const getOrderList = () => {
  if (!data.user.id) {
    ElMessage.warning("请先登录");
    router.push("/login");
    return;
  }

  request
    .get("/heritageOrder/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        userId: data.user.id,
        orderNo: searchForm.orderNo,
        orderStatus: searchForm.orderStatus,
      },
    })
    .then((res) => {
      if (res.code === "200") {
        data.orderList = res.data?.list || [];
        data.total = res.data?.total;
      } else {
        ElMessage.error(res.msg);
      }
    });
};

/**
 * 重置筛选条件
 */
const resetSearch = () => {
  searchForm.orderNo = "";
  searchForm.orderStatus = "";
  data.pageNum = 1;
  getOrderList();
};

/**
 * 分页大小改变
 */
const handleSizeChange = (val) => {
  data.pageSize = val;
  getOrderList();
};

/**
 * 当前页改变
 */
const handleCurrentChange = (val) => {
  data.pageNum = val;
  getOrderList();
};

/**
 * 处理支付
 */
const handlePay = (order) => {
  router.push(`/front/pay?orderNo=${order.orderNo}`);
};

/**
 * 处理确认收货
 */
const handleConfirm = (order) => {
  ElMessageBox.confirm("确认收货吗？", "确认收货", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    request
      .put("/heritageOrder/update", {
        id: order.id,
        orderStatus: 3,
      })
      .then((res) => {
        if (res.code === "200") {
          ElMessage.success("确认收货成功");
          getOrderList();
        } else {
          ElMessage.error(res.msg);
        }
      });
  });
};

/**
 * 处理取消订单
 */
const handleCancel = (order) => {
  ElMessageBox.confirm("确定要取消订单吗？", "取消订单", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "danger",
  }).then(() => {
    request
      .put("/heritageOrder/update", {
        id: order.id,
        orderStatus: 4,
      })
      .then((res) => {
        if (res.code === "200") {
          ElMessage.success("订单已取消");
          getOrderList();
        } else {
          ElMessage.error(res.msg);
        }
      });
  });
};

/**
 * 跳转到订单详情页面
 */
const goToDetail = (order) => {
  router.push(`/front/orderdetail?id=${order.id}`);
};

// ========== 初始化 ==========
onMounted(() => {
  getOrderList();
});
</script>

<style scoped>
</style>
