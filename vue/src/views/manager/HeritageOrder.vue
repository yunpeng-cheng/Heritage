<template>
  <div class="order-manage-container" style="padding: 20px">
    <!-- 搜索区域 -->
    <div class="card" style="margin-bottom: 10px; padding: 15px">
      <el-input
        v-model="data.searchKeyword"
        prefix-icon="Search"
        style="width: 280px; margin-right: 15px"
        placeholder="请输入订单号查询"
        clearable
      ></el-input>
      <el-select
        v-model="data.orderStatus"
        placeholder="订单状态"
        style="width: 120px; margin-right: 15px"
        clearable
      >
        <el-option label="待支付" value="0" />
        <el-option label="待发货" value="1" />
        <el-option label="待收货" value="2" />
        <el-option label="已完成" value="3" />
        <el-option label="已取消" value="4" />
      </el-select>

      <el-button type="info" plain @click="search">查询</el-button>
      <el-button type="warning" plain style="margin: 0 10px" @click="reset"
        >重置</el-button
      >
    </div>

    <!-- 批量操作区域 -->
    <div class="card" style="margin-bottom: 10px; padding: 10px">
      <el-button
        type="danger"
        plain
        @click="delBatch"
        :disabled="!data.ids.length"
      >
        批量删除
      </el-button>
      <span style="margin-left: 10px; color: #666"
        >已选择 {{ data.ids.length }} 条数据</span
      >
    </div>

    <!-- 订单表格 -->
    <div class="card" style="margin-bottom: 10px">
      <el-table
        stripe
        tooltip-effect="dark"
        :data="data.tableData"
        @selection-change="handleSelectionChange"
        :empty-text="emptyText"
        border
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="orderNo" label="订单编号" min-width="180" />
        <el-table-column prop="userId" label="关联用户ID" width="120" />
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <!-- 商品封面图：显示图片而非链接 -->
        <el-table-column prop="goodsCover" label="商品封面图" width="120">
          <template #default="scope">
            <el-image
              v-if="scope.row.goodsCover"
              :src="scope.row.goodsCover"
              fit="cover"
              style="width: 80px; height: 60px; border-radius: 4px"
              preview-src-list="[scope.row.goodsCover]"
            >
            </el-image>

            <!-- <span v-else>-</span> -->
          </template>
        </el-table-column>
        <el-table-column prop="goodsPrice" label="商品单价" width="100">
          <template #default="scope">
            ¥{{ scope.row.goodsPrice || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="buyNum" label="购买数量" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.totalAmount || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="payStatus" label="支付状态" width="100">
          <template #default="scope">
            <el-tag type="warning" v-if="scope.row.payStatus === 0"
              >未支付</el-tag
            >
            <el-tag type="success" v-if="scope.row.payStatus === 1"
              >已支付</el-tag
            >
            <el-tag type="danger" v-if="scope.row.payStatus === 2"
              >支付失败</el-tag
            >
          </template>
        </el-table-column>
        <!-- 支付时间：格式化
        <el-table-column prop="payTime" label="支付时间" min-width="180">
          <template #default="scope">
            {{ formatTime(scope.row.payTime) || "-" }}
          </template>
        </el-table-column> -->
        <el-table-column prop="orderStatus" label="订单状态" width="100">
          <template #default="scope">
            <el-tag type="danger" v-if="scope.row.orderStatus === 0"
              >待支付</el-tag
            >
            <el-tag type="warning" v-if="scope.row.orderStatus === 1"
              >待发货</el-tag
            >
            <el-tag type="warning" v-if="scope.row.orderStatus === 2"
              >待收货</el-tag
            >
            <el-tag type="success" v-if="scope.row.orderStatus === 3"
              >已完成</el-tag
            >
            <el-tag type="danger" v-if="scope.row.orderStatus === 4"
              >已取消</el-tag
            >
          </template>
        </el-table-column>
        <!-- 创建时间：格式化 -->
        <el-table-column prop="createTime" label="创建时间" min-width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) || "-" }}
          </template>
        </el-table-column>
        <!-- 更新时间：格式化 -->
        <el-table-column prop="updateTime" label="更新时间" min-width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updateTime) || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template v-slot="scope">
            <el-button
              v-if="scope.row.orderStatus === 1"
              type="success"
              size="small"
              @click="handleShip(scope.row)"
              style="margin-right: 5px"
            >
              发货
            </el-button>
            <el-button
              v-if="scope.row.orderStatus === 0"
              type="danger"
              size="small"
              @click="handleCancel(scope.row)"
              style="margin-right: 5px"
            >
              取消订单
            </el-button>
            <el-button
              type="primary"
              circle
              :icon="Edit"
              @click="handleEdit(scope.row)"
              size="small"
              style="margin-right: 5px"
            ></el-button>
            <el-button
              type="danger"
              circle
              :icon="Delete"
              @click="del(scope.row.id)"
              size="small"
            ></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页区域 -->
    <div
      class="card"
      style="text-align: right; padding: 10px"
      v-if="data.total"
    >
      <el-pagination
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
      />
    </div>

    <!-- 订单详情 -->
    <el-dialog
      title="订单信息"
      v-model="data.formVisible"
      width="60%"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="data.form"
        :rules="data.rules"
        label-width="100px"
        style="padding: 20px"
      >
        <!-- 匹配订单表字段，替换原错误的分类字段 -->
        <el-form-item prop="orderNo" label="订单编号">
          <el-input
            v-model="data.form.orderNo"
            placeholder="请输入订单编号"
            disabled="data.form.id"
          ></el-input>
        </el-form-item>
        <el-form-item prop="userId" label="关联用户ID">
          <el-input
            v-model="data.form.userId"
            placeholder="请输入用户ID"
            type="number"
            disabled="data.form.number"
          ></el-input>
        </el-form-item>
        <el-form-item prop="goodsName" label="商品名称">
          <el-input
            v-model="data.form.goodsName"
            placeholder="请输入商品名称"
            disabled="data.form.goodsName"
          ></el-input>
        </el-form-item>
        <el-form-item prop="goodsCover" label="商品封面图">
          <el-upload
            :action="baseUrl + '/files/upload'"
            :headers="{ token: data.user.token }"
            :on-success="handleFileUpload"
            list-type="picture"
            :show-file-list="false"
            :disabled="!data.user.token"
          >
            <img
              v-if="data.form.goodsCover"
              style="width: 200px; height: 120px; border-radius: 5px"
              :src="data.form.goodsCover"
              alt="商品封面"
            />
            <div
              v-else
              style="
                width: 200px;
                height: 120px;
                border-radius: 5px;
                border: 1px dashed #ccc;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #999;
              "
            >
              点击上传图片
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item prop="goodsPrice" label="商品单价">
          <el-input
            v-model="data.form.goodsPrice"
            disabled="data.form.goodsPrice"
            placeholder="请输入商品单价"
            type="number"
            step="0.01"
            precision="2"
            prefix="¥"
          ></el-input>
        </el-form-item>
        <el-form-item prop="buyNum" label="购买数量">
          <el-input
            v-model="data.form.buyNum"
            disabled="data.form.buyNum"
            placeholder="请输入购买数量"
            type="number"
            min="1"
          ></el-input>
        </el-form-item>
        <el-form-item prop="totalAmount" label="总金额">
          <el-input
            v-model="data.form.totalAmount"
            disabled="data.form.totalAmount"
            placeholder="自动计算或手动输入"
            type="number"
            step="0.01"
            precision="2"
            prefix="¥"
            readonly
          ></el-input>
        </el-form-item>
        <el-form-item prop="payStatus" label="支付状态">
          <el-select
            v-model="data.form.payStatus"
            placeholder="请选择支付状态"
            disabled="data.form.totalAmount"
          >
            <el-option label="未支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="支付失败" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item prop="orderStatus" label="订单状态">
          <el-select
            v-model="data.form.orderStatus"
            placeholder="请选择订单状态"
          >
            <el-option label="待支付" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="待收货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input
            v-model="data.form.userName"
            placeholder="小鹏"
            disabled
          ></el-input>
        </el-form-item>

        <!-- 收货地址信息 -->

        <el-form-item label="收货地址信息">
          <el-input
            v-model="data.form.address"
            placeholder="收货地址信息"
            type="textarea"
            :rows="3"
            disabled
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 物流信息填写对话框 -->
    <el-dialog
      title="填写物流信息"
      v-model="data.logisticsVisible"
      width="500px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form
        ref="logisticsFormRef"
        :model="data.logisticsForm"
        :rules="data.logisticsRules"
        label-width="100px"
        style="padding: 20px"
      >
        <el-form-item label="订单编号" disabled>
          <el-input v-model="data.logisticsForm.orderNo"></el-input>
        </el-form-item>
        <el-form-item prop="logisticsCompany" label="物流公司">
          <el-input
            v-model="data.logisticsForm.logisticsCompany"
            placeholder="请输入物流公司"
          ></el-input>
        </el-form-item>
        <el-form-item prop="logisticsNo" label="物流单号">
          <el-input
            v-model="data.logisticsForm.logisticsNo"
            placeholder="请输入物流单号"
          ></el-input>
        </el-form-item>
        <el-form-item prop="logisticsStatus" label="物流状态">
          <el-select
            v-model="data.logisticsForm.logisticsStatus"
            placeholder="请选择物流状态"
          >
            <el-option label="已发货" value="1" />
            <el-option label="运输中" value="2" />
            <el-option label="已送达" value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.logisticsVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitLogistics">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete, Edit } from "@element-plus/icons-vue";
import dayjs from "dayjs"; // 需安装：npm install dayjs

// 格式化时间工具函数
const formatTime = (time) => {
  if (!time) return "";
  return dayjs(time).format("YYYY-MM-DD HH:mm:ss");
};

// 响应式数据
const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false,
  logisticsVisible: false,
  form: {},
  logisticsForm: {
    orderId: null,
    orderNo: "",
    logisticsCompany: "",
    logisticsNo: "",
    logisticsStatus: 1,
  },
  currentOrder: null,
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchKeyword: "",
  orderStatus: null,
  dateRange: null,
  ids: [],
  // 表单校验规则（匹配订单字段）
  rules: {
    orderStatus: [
      { required: true, message: "请选择订单状态", trigger: "change" },
    ],
  },
  // 物流表单校验规则
  logisticsRules: {
    logisticsCompany: [
      { required: true, message: "请输入物流公司", trigger: "blur" },
    ],
    logisticsNo: [
      { required: true, message: "请输入物流单号", trigger: "blur" },
    ],
    logisticsStatus: [
      { required: true, message: "请选择物流状态", trigger: "change" },
    ],
  },
});

// 基础URL
const baseUrl = import.meta.env.VITE_BASE_URL;
// 表单引用
const formRef = ref();
// 物流表单引用
const logisticsFormRef = ref();

// 空数据提示文本
const emptyText = computed(() => {
  return data.orderID ? "未查询到该订单编号相关数据" : "暂无订单数据";
});

// 图片上传成功回调
const handleFileUpload = (res) => {
  if (res.code === "200" && res.data) {
    data.form.goodsCover = res.data;
    ElMessage.success("图片上传成功");
  } else {
    ElMessage.error("图片上传失败：" + (res.msg || "未知错误"));
  }
};

// 计算总金额（监听单价和数量变化）
const watchForm = () => {
  const { goodsPrice = 0, buyNum = 0 } = data.form;
  data.form.totalAmount = (goodsPrice * buyNum).toFixed(2);
};
// 监听表单的单价和数量变化，自动计算总金额
import { watch } from "vue";
watch([() => data.form.goodsPrice, () => data.form.buyNum], watchForm, {
  immediate: true,
});

// 加载订单列表（封装通用加载逻辑）
const load = (isResetPage = false) => {
  // 重置页码（查询时重置到第1页）
  if (isResetPage) data.pageNum = 1;

  // 请求参数
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    // 搜索关键词 - 传递为orderNo参数
    ...(data.searchKeyword && { orderNo: data.searchKeyword }),
    // 订单状态
    ...(data.orderStatus !== null && { orderStatus: data.orderStatus }),
    // 日期范围
    ...(data.dateRange &&
      data.dateRange[0] && { startDate: data.dateRange[0] }),
    ...(data.dateRange && data.dateRange[1] && { endDate: data.dateRange[1] }),
  };

  request
    .get("/heritageOrder/selectPage", { params })
    .then((res) => {
      if (res.code === "200") {
        data.tableData = res.data?.list || [];
        data.total = res.data?.total || 0;
      } else {
        ElMessage.error("加载订单失败：" + res.msg);
        data.tableData = [];
        data.total = 0;
      }
    })
    .catch((err) => {
      console.error("加载订单异常：", err);
      ElMessage.error("加载订单失败：网络异常");
      data.tableData = [];
      data.total = 0;
    });
};

// 搜索订单
const search = () => {
  load(true); // 重置页码并加载
};

// 处理发货
const handleShip = (row) => {
  // 保存当前订单信息
  data.currentOrder = row;
  // 填充物流表单
  data.logisticsForm = {
    orderId: row.id,
    orderNo: row.orderNo,
    logisticsCompany: "",
    logisticsNo: "",
    logisticsStatus: 2, // 直接设置为运输中，避免生成两条物流轨迹
  };
  // 显示物流信息填写对话框
  data.logisticsVisible = true;
};

// 处理取消订单
const handleCancel = (row) => {
  ElMessageBox.confirm("确定要取消该订单吗？", "取消订单确认", {
    type: "warning",
    confirmButtonText: "确认取消",
    cancelButtonText: "取消",
  })
    .then(() => {
      const updatedOrder = { ...row, orderStatus: 4 }; // 已取消
      request.put("/heritageOrder/update", updatedOrder).then((res) => {
        if (res.code === "200") {
          ElMessage.success("订单取消成功");
          load();
        } else {
          ElMessage.error("取消订单失败：" + res.msg);
        }
      });
    })
    .catch(() => {
      ElMessage.info("已取消操作");
    });
};

// 分页切换
const handlePageChange = (pageNum) => {
  data.pageNum = pageNum;
  load();
};

// 每页条数切换
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize;
  data.pageNum = 1; // 切换条数时重置页码
  load();
};

// 新增订单
const handleAdd = () => {
  // 清空表单
  data.form = {
    payStatus: 0, // 默认未支付
    orderStatus: 0, // 默认待支付
    goodsPrice: 0,
    buyNum: 1,
    totalAmount: 0,
  };
  data.formVisible = true;
};

// 编辑订单
const handleEdit = (row) => {
  // 深拷贝行数据到表单
  data.form = JSON.parse(JSON.stringify(row));
  // 处理数字类型（避免字符串问题）
  data.form.goodsPrice = Number(data.form.goodsPrice) || 0;
  data.form.buyNum = Number(data.form.buyNum) || 1;
  data.form.totalAmount = Number(data.form.totalAmount) || 0;
  data.formVisible = true;
  //打印data.form
  console.log(data.form);
};

// 新增订单请求
const add = () => {
  request
    .post("/heritageOrder/add", data.form)
    .then((res) => {
      if (res.code === "200") {
        ElMessage.success("新增订单成功");
        data.formVisible = false;
        load();
      } else {
        ElMessage.error("新增订单失败：" + res.msg);
      }
    })
    .catch((err) => {
      console.error("新增订单异常：", err);
      ElMessage.error("新增订单失败：网络异常");
    });
};

// 更新订单请求
const update = () => {
  request
    .put("/heritageOrder/update", data.form)
    .then((res) => {
      if (res.code === "200") {
        ElMessage.success("修改订单成功");
        data.formVisible = false;
        load();
      } else {
        ElMessage.error("修改订单失败：" + res.msg);
      }
    })
    .catch((err) => {
      console.error("修改订单异常：", err);
      ElMessage.error("修改订单失败：网络异常");
    });
};

// 保存订单（新增/编辑）
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 确保总金额是数字
      data.form.totalAmount = Number(data.form.totalAmount);
      // 判断新增还是编辑
      data.form.id ? update() : add();
    } else {
      ElMessage.warning("请完善表单必填项");
    }
  });
};

// 提交物流信息
const submitLogistics = () => {
  logisticsFormRef.value.validate((valid) => {
    if (valid) {
      // 1. 先查询订单对应的物流信息
      request
        .get("/api/logistics/selectByOrderId", {
          params: {
            orderId: data.logisticsForm.orderId,
          },
        })
        .then((logisticsRes) => {
          if (logisticsRes.code === "200" && logisticsRes.data) {
            // 2. 更新已有的物流信息
            const logistics = logisticsRes.data;
            logistics.logisticsCompany = data.logisticsForm.logisticsCompany;
            logistics.logisticsNo = data.logisticsForm.logisticsNo;
            logistics.logisticsStatus = data.logisticsForm.logisticsStatus;

            request
              .put("/api/logistics/update", logistics)
              .then((updateRes) => {
                if (updateRes.code === "200") {
                  // 3. 更新订单状态为待收货
                  const updatedOrder = { ...data.currentOrder, orderStatus: 2 };
                  request
                    .put("/heritageOrder/update", updatedOrder)
                    .then((orderRes) => {
                      if (orderRes.code === "200") {
                        ElMessage.success("发货成功");
                        data.logisticsVisible = false;
                        load();
                      } else {
                        ElMessage.error("更新订单状态失败：" + orderRes.msg);
                      }
                    });
                } else {
                  ElMessage.error("更新物流信息失败：" + updateRes.msg);
                }
              });
          } else {
            // 如果没有物流信息，创建新的
            request
              .post("/api/logistics/add", data.logisticsForm)
              .then((res) => {
                if (res.code === "200") {
                  // 更新订单状态为待收货
                  const updatedOrder = { ...data.currentOrder, orderStatus: 2 };
                  request
                    .put("/heritageOrder/update", updatedOrder)
                    .then((orderRes) => {
                      if (orderRes.code === "200") {
                        ElMessage.success("发货成功");
                        data.logisticsVisible = false;
                        load();
                      } else {
                        ElMessage.error("更新订单状态失败：" + orderRes.msg);
                      }
                    });
                } else {
                  ElMessage.error("创建物流信息失败：" + res.msg);
                }
              });
          }
        });
    } else {
      ElMessage.warning("请完善物流信息必填项");
    }
  });
};

// 单个删除
const del = (id) => {
  if (!id) {
    ElMessage.warning("订单ID不存在，无法删除");
    return;
  }
  ElMessageBox.confirm("删除后数据无法恢复，您确定删除吗？", "删除确认", {
    type: "warning",
    confirmButtonText: "确认删除",
    cancelButtonText: "取消",
  })
    .then(() => {
      request.delete("/heritageOrder/delete/" + id).then((res) => {
        if (res.code === "200") {
          ElMessage.success("删除订单成功");
          load();
        } else {
          ElMessage.error("删除订单失败：" + res.msg);
        }
      });
    })
    .catch(() => {
      ElMessage.info("已取消删除");
    });
};

// 批量删除
const delBatch = () => {
  if (!data.ids.length) {
    ElMessage.warning("请选择要删除的订单");
    return;
  }
  ElMessageBox.confirm(
    `确定删除选中的 ${data.ids.length} 条订单吗？删除后数据无法恢复`,
    "批量删除确认",
    {
      type: "warning",
      confirmButtonText: "确认删除",
      cancelButtonText: "取消",
    }
  )
    .then(() => {
      request
        .delete("/heritageOrder/delete/batch", { data: data.ids })
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("批量删除订单成功");
            data.ids = []; // 清空选中ID
            load();
          } else {
            ElMessage.error("批量删除订单失败：" + res.msg);
          }
        });
    })
    .catch(() => {
      ElMessage.info("已取消批量删除");
    });
};

// 表格选中事件
const handleSelectionChange = (rows) => {
  data.ids = rows.map((v) => v.id).filter(Boolean); // 过滤空ID
};

// 重置查询条件
const reset = () => {
  data.searchKeyword = "";
  data.orderStatus = null;
  data.dateRange = null;
  data.ids = [];
  load(true); // 重置页码并加载全部数据
};

// 初始化加载订单列表
load();
</script>

<style scoped>
.card {
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.dialog-footer {
  text-align: right;
}
</style>