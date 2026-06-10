<template>
  <div class="logistics-manage-container" style="padding: 20px">
    <!-- 搜索区域 -->
    <div class="card" style="margin-bottom: 10px; padding: 15px">
      <el-input
        v-model="data.searchKeyword"
        prefix-icon="Search"
        style="width: 280px; margin-right: 15px"
        placeholder="请输入订单号"
        clearable
      ></el-input>
      <el-select
        v-model="data.logisticsStatus"
        placeholder="物流状态"
        style="width: 120px; margin-right: 15px"
        clearable
      >
        <el-option label="待发货" value="0" />
        <el-option label="已发货" value="1" />
        <el-option label="运输中" value="2" />
        <el-option label="已送达" value="3" />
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

    <!-- 物流列表 -->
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
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column
          prop="orderNo"
          label="订单编号"
          min-width="180"
          show-overflow-tooltip
        />
        <el-table-column prop="logisticsCompany" label="物流公司" width="120" />
        <el-table-column
          prop="logisticsNo"
          label="物流单号"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column prop="logisticsStatus" label="物流状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.logisticsStatus)">
              {{ getStatusText(scope.row.logisticsStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) || "-" }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" min-width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updateTime) || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template v-slot="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              style="margin-right: 5px"
            >
              编辑
            </el-button>
            <el-button
              size="small"
              @click="viewTrack(scope.row)"
              style="margin-right: 5px"
            >
              查看轨迹
            </el-button>
            <!-- <el-button type="danger" size="small" @click="del(scope.row.id)">
              删除
            </el-button> -->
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

    <!-- 编辑物流对话框 -->
    <el-dialog
      title="物流信息"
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
        <el-form-item prop="orderId" label="订单ID">
          <el-input
            v-model="data.form.orderId"
            placeholder="请输入订单ID"
            disabled
          ></el-input>
        </el-form-item>
        <el-form-item prop="logisticsCompany" label="物流公司">
          <el-input
            v-model="data.form.logisticsCompany"
            placeholder="请输入物流公司"
          ></el-input>
        </el-form-item>
        <el-form-item prop="logisticsNo" label="物流单号">
          <el-input
            v-model="data.form.logisticsNo"
            placeholder="请输入物流单号"
          ></el-input>
        </el-form-item>
        <el-form-item prop="logisticsStatus" label="物流状态">
          <el-select
            v-model="data.form.logisticsStatus"
            placeholder="请选择物流状态"
          >
            <el-option label="待发货" value="0" />
            <el-option label="已发货" value="1" />
            <el-option label="运输中" value="2" />
            <el-option label="已送达" value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 物流轨迹对话框 -->
    <el-dialog title="物流轨迹" v-model="data.trackDialogVisible" width="600px">
      <div v-if="data.trackList.length > 0" class="track-list">
        <div v-for="track in data.trackList" :key="track.id" class="track-item">
          <div class="track-time">{{ formatTime(track.time) }}</div>
          <div class="track-content">
            <div class="track-location">{{ track.location }}</div>
            <div class="track-desc">{{ track.description }}</div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无物流轨迹信息"></el-empty>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.trackDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import dayjs from "dayjs";

// 格式化时间工具函数
const formatTime = (time) => {
  if (!time) return "";
  return dayjs(time).format("YYYY-MM-DD HH:mm:ss");
};

// 响应式数据
const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false,
  trackDialogVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchKeyword: "",
  logisticsStatus: null,
  dateRange: null,
  ids: [],
  trackList: [],
  // 表单校验规则
  rules: {
    logisticsCompany: [
      { required: true, message: "请输入物流公司", trigger: "blur" },
    ],
    logisticsStatus: [
      { required: true, message: "请选择物流状态", trigger: "change" },
    ],
  },
});

// 表单引用
const formRef = ref();

// 空数据提示文本
const emptyText = computed(() => {
  return data.searchKeyword ? "未查询到相关物流数据" : "暂无物流数据";
});

// 物流状态文本
const getStatusText = (status) => {
  // 确保status是字符串类型
  const statusStr = String(status);
  const map = {
    0: "待发货",
    1: "已发货",
    2: "运输中",
    3: "已送达",
  };
  return map[statusStr] || statusStr;
};

// 物流状态类型
const getStatusType = (status) => {
  // 确保status是字符串类型
  const statusStr = String(status);
  const map = {
    0: "info",
    1: "success",
    2: "warning",
    3: "danger",
  };
  return map[statusStr] || "info";
};

// 加载物流列表
const load = (isResetPage = false) => {
  // 重置页码
  if (isResetPage) data.pageNum = 1;

  // 请求参数
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    orderNo: data.searchKeyword,
    logisticsNo: data.searchKeyword,
    ...(data.logisticsStatus !== null && {
      logisticsStatus: data.logisticsStatus,
    }),
  };

  request
    .get("/api/logistics/selectPage", { params })
    .then((res) => {
      if (res.code === "200") {
        data.tableData = res.data?.list || [];
        data.total = res.data?.total || 0;
      } else {
        ElMessage.error("加载物流信息失败：" + res.msg);
        data.tableData = [];
        data.total = 0;
      }
    })
    .catch((err) => {
      console.error("加载物流信息异常：", err);
      ElMessage.error("加载物流信息失败：网络异常");
      data.tableData = [];
      data.total = 0;
    });
};

// 搜索物流
const search = () => {
  load(true);
};

// 重置查询条件
const reset = () => {
  data.searchKeyword = "";
  data.logisticsStatus = null;
  data.dateRange = null;
  data.ids = [];
  load(true);
};

// 分页切换
const handlePageChange = (pageNum) => {
  data.pageNum = pageNum;
  load();
};

// 每页条数切换
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize;
  data.pageNum = 1;
  load();
};

// 编辑物流
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

// 查看物流轨迹
const viewTrack = (row) => {
  request
    .get("/api/logistics/track", {
      params: { logisticsId: row.id },
    })
    .then((res) => {
      if (res.code === "200") {
        data.trackList = res.data || [];
        data.trackDialogVisible = true;
      } else {
        ElMessage.error(res.msg);
      }
    });
};

// 保存物流信息
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.put("/api/logistics/update", data.form).then((res) => {
        if (res.code === "200") {
          ElMessage.success("保存成功");
          data.formVisible = false;
          load();
        } else {
          ElMessage.error(res.msg);
        }
      });
    } else {
      ElMessage.warning("请完善表单必填项");
    }
  });
};

// 单个删除
const del = (id) => {
  if (!id) {
    ElMessage.warning("物流ID不存在，无法删除");
    return;
  }
  ElMessageBox.confirm("删除后数据无法恢复，您确定删除吗？", "删除确认", {
    type: "warning",
    confirmButtonText: "确认删除",
    cancelButtonText: "取消",
  })
    .then(() => {
      request.delete("/api/logistics/delete/" + id).then((res) => {
        if (res.code === "200") {
          ElMessage.success("删除物流信息成功");
          load();
        } else {
          ElMessage.error("删除物流信息失败：" + res.msg);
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
    ElMessage.warning("请选择要删除的物流信息");
    return;
  }
  ElMessageBox.confirm(
    `确定删除选中的 ${data.ids.length} 条物流信息吗？删除后数据无法恢复`,
    "批量删除确认",
    {
      type: "warning",
      confirmButtonText: "确认删除",
      cancelButtonText: "取消",
    }
  )
    .then(() => {
      request
        .delete("/api/logistics/delete/batch", { data: data.ids })
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("批量删除物流信息成功");
            data.ids = [];
            load();
          } else {
            ElMessage.error("批量删除物流信息失败：" + res.msg);
          }
        });
    })
    .catch(() => {
      ElMessage.info("已取消批量删除");
    });
};

// 表格选中事件
const handleSelectionChange = (rows) => {
  data.ids = rows.map((v) => v.id).filter(Boolean);
};

// 初始化加载物流列表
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

.track-list {
  max-height: 400px;
  overflow-y: auto;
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
</style>
