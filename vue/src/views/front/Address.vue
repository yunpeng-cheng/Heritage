<template>
  <div class="main-content">
    <!-- 返回按钮 -->
    <BackButton text="返回" />

    <!-- 操作按钮区 -->
    <div class="card" style="margin-bottom: 5px; padding: 10px">
      <el-button type="primary" plain @click="handleAdd">新增地址</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <!-- 地址列表表格 -->
    <div class="card" style="margin-bottom: 5px">
      <!-- 加载状态 -->
      <el-skeleton v-if="loading" style="height: 400px">
        <el-skeleton-item
          variant="table"
          style="width: 100%"
        ></el-skeleton-item>
      </el-skeleton>

      <el-table
        v-else
        stripe
        tooltip-effect="dark"
        :data="data.tableData"
        @selection-change="handleSelectionChange"
        empty-text="暂无地址数据，点击「新增地址」添加吧～"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column
          prop="receiverName"
          label="收货人姓名"
          min-width="100"
        />
        <el-table-column prop="receiverPhone" label="手机号码" min-width="120">
          <template v-slot="scope">
            <!-- 手机号脱敏处理 -->
            {{ formatPhone(scope.row.receiverPhone) }}
          </template>
        </el-table-column>
        <el-table-column prop="addressInfor" label="省市区" min-width="200" />
        <el-table-column
          prop="detailAddress"
          label="详细地址"
          min-width="200"
        />
        <el-table-column prop="postalCode" label="邮政编码" min-width="100" />
        <el-table-column prop="isDefault" label="默认地址" min-width="100">
          <template v-slot="scope">
            <!-- 替换数字为直观的标签 -->
            <el-tag :type="scope.row.isDefault === 1 ? 'success' : 'info'">
              {{ scope.row.isDefault === 1 ? "是" : "否" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template v-slot="scope">
            <el-button
              type="primary"
              circle
              :icon="Edit"
              @click="handleEdit(scope.row)"
              size="small"
              title="编辑"
            ></el-button>
            <el-button
              type="danger"
              circle
              :icon="Delete"
              @click="del(scope.row.id)"
              size="small"
              title="删除"
            ></el-button>
            <!-- 新增：设置默认地址按钮（仅非默认地址显示） -->
            <el-button
              v-if="scope.row.isDefault !== 1"
              type="success"
              text
              size="small"
              @click="setDefaultAddress(scope.row.id)"
            >
              设为默认
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页组件 -->
    <div
      class="card"
      v-if="data.total > 0"
      style="text-align: right; padding: 10px"
    >
      <el-pagination
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
      />
    </div>

    <!-- 地址新增/编辑弹窗 -->
    <el-dialog
      title="地址信息"
      v-model="data.formVisible"
      width="600px"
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
        <el-form-item prop="receiverName" label="收货人姓名">
          <el-input
            v-model="data.form.receiverName"
            placeholder="请输入收货人姓名"
            maxlength="20"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item prop="receiverPhone" label="手机号码">
          <el-input
            v-model="data.form.receiverPhone"
            placeholder="请输入11位手机号码"
            maxlength="11"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item prop="addressInfor" label="省市区">
          <el-input
            v-model="data.form.addressInfor"
            placeholder="请输入省市区（如：广东省深圳市南山区）"
            maxlength="50"
            show-word-limit
          ></el-input>
          <!-- 进阶优化：可替换为省市区选择器，这里保留输入框兼容原有逻辑 -->
          <!-- <el-cascader
            v-model="data.form.addressCascader"
            :options="addressOptions"
            placeholder="请选择省市区"
            @change="handleAddressChange"
          ></el-cascader> -->
        </el-form-item>
        <el-form-item prop="detailAddress" label="详细地址">
          <el-input
            v-model="data.form.detailAddress"
            placeholder="请输入详细地址（如：XX街道XX小区XX栋XX单元XX室）"
            maxlength="100"
            show-word-limit
            type="textarea"
            :rows="2"
          ></el-input>
        </el-form-item>
        <el-form-item prop="postalCode" label="邮政编码">
          <el-input
            v-model="data.form.postalCode"
            placeholder="请输入6位邮政编码（可选）"
            maxlength="6"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item prop="isDefault" label="是否默认地址">
          <!-- 替换输入框为开关，更友好 -->
          <el-switch
            v-model="data.form.isDefault"
            active-value="1"
            inactive-value="0"
            active-text="是"
            inactive-text="否"
            @change="handleDefaultChange"
          ></el-switch>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：一个用户仅能设置一个默认地址
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCancel">取 消</el-button>
          <el-button type="primary" @click="save" :loading="submitLoading"
            >确 定</el-button
          >
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import router from "@/router/index.js";
import { Delete, Edit } from "@element-plus/icons-vue";
import BackButton from "@/components/BackButton.vue";

// 响应式数据
const data = reactive({
  // 当前登录用户信息（核心修正：取登录用户ID，而非路由参数）
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false, // 弹窗显示状态
  form: {
    // 表单默认值，避免undefined
    receiverName: "",
    receiverPhone: "",
    addressInfor: "",
    detailAddress: "",
    postalCode: "",
    isDefault: "0", // 默认非默认地址
  },
  tableData: [], // 地址列表数据
  pageNum: 1, // 当前页码
  pageSize: 10, // 每页条数
  total: 0, // 总条数
  ids: [], // 批量选择的ID集合
  // 表单校验规则（增强版）
  rules: {
    receiverName: [
      { required: true, message: "请输入收货人姓名", trigger: "blur" },
      {
        min: 2,
        max: 20,
        message: "姓名长度在 2 到 20 个字符",
        trigger: "blur",
      },
    ],
    receiverPhone: [
      { required: true, message: "请输入收货人手机号码", trigger: "blur" },
      {
        pattern: /^1[3-9]\d{9}$/,
        message: "请输入正确的11位手机号码",
        trigger: "blur",
      },
    ],
    addressInfor: [
      { required: true, message: "请输入省市区信息", trigger: "blur" },
      {
        min: 5,
        max: 50,
        message: "省市区长度在 5 到 50 个字符",
        trigger: "blur",
      },
    ],
    detailAddress: [
      { required: true, message: "请输入详细地址", trigger: "blur" },
      {
        min: 5,
        max: 100,
        message: "详细地址长度在 5 到 100 个字符",
        trigger: "blur",
      },
    ],
    postalCode: [
      {
        pattern: /^\d{6}$/,
        message: "邮政编码必须是6位数字",
        trigger: "blur",
      },
    ],
    isDefault: [
      { required: true, message: "请选择是否默认地址", trigger: "change" },
    ],
  },
});

// 基础变量
const loading = ref(true); // 加载状态
const submitLoading = ref(false); // 提交按钮加载状态
const formRef = ref(null); // 表单引用

// ========== 生命周期 ==========

// 页面加载时获取地址列表
onMounted(() => {
  load();
});

// ========== 核心方法 ==========

/**
 * 加载地址列表（核心方法，带加载状态）
 */
const load = () => {
  loading.value = true;
  request
    .get("/address/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        userId: data.user.id, // 核心修正：只查询当前登录用户的地址
      },
    })
    .then((res) => {
      if (res.code === "200") {
        data.tableData = res.data.list;
        data.total = res.data.total;
      } else {
        ElMessage.error(res.msg || "获取地址列表失败");
      }
    })
    .catch((err) => {
      console.error("获取地址列表异常:", err);
      ElMessage.error("网络异常，无法获取地址列表");
    })
    .finally(() => {
      loading.value = false;
    });
};

/**
 * 保存地址（新增/编辑，核心修正：自动绑定用户ID）
 */
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      submitLoading.value = true;

      // 核心修正：自动绑定当前登录用户ID，而非从表单获取
      data.form.userId = data.user.id;

      // 判断是新增还是编辑
      const isEdit = !!data.form.id;
      const apiUrl = isEdit ? "/address/update" : "/address/add";
      const successMsg = isEdit ? "编辑成功" : "新增成功";

      request
        .post(apiUrl, data.form)
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success(successMsg);
            handleCancel(); // 关闭弹窗并重置表单
            load(); // 刷新列表
          } else {
            ElMessage.error(res.msg || "操作失败");
          }
        })
        .catch((err) => {
          console.error("保存地址异常:", err);
          ElMessage.error("网络异常，保存失败");
        })
        .finally(() => {
          submitLoading.value = false;
        });
    }
  });
};

/**
 * 删除单个地址
 */
const del = (id) => {
  ElMessageBox.confirm("确定删除该地址吗？", "删除确认", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      request.delete("/address/delete/" + id).then((res) => {
        if (res.code === "200") {
          ElMessage.success("删除成功");
          load(); // 刷新列表
        } else {
          ElMessage.error(res.msg || "删除失败");
        }
      });
    })
    .catch(() => {
      // 用户取消删除，不做任何操作
    });
};

/**
 * 批量删除地址
 */
const delBatch = () => {
  if (!data.ids.length) {
    ElMessage.warning("请选择要删除的地址");
    return;
  }

  ElMessageBox.confirm(
    `确定删除选中的 ${data.ids.length} 个地址吗？`,
    "批量删除确认",
    {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }
  )
    .then(() => {
      request.delete("/address/delete/batch", data.ids).then((res) => {
        if (res.code === "200") {
          ElMessage.success("批量删除成功");
          data.ids = []; // 清空选中
          load(); // 刷新列表
        } else {
          ElMessage.error(res.msg || "批量删除失败");
        }
      });
    })
    .catch(() => {
      // 用户取消删除，不做任何操作
    });
};

/**
 * 设置默认地址
 */
const setDefaultAddress = (id) => {
  request
    .put("/address/setDefault/" + id)
    .then((res) => {
      if (res.code === "200") {
        ElMessage.success("设置默认地址成功");
        load(); // 刷新列表
      } else {
        ElMessage.error(res.msg || "设置失败");
      }
    })
    .catch((err) => {
      console.error("设置默认地址异常:", err);
      ElMessage.error("网络异常，设置失败");
    });
};

// ========== 事件处理 ==========

/**
 * 处理多选框选择事件
 */
const handleSelectionChange = (rows) => {
  data.ids = rows.map((v) => v.id);
};

/**
 * 处理页码变化
 */
const handlePageChange = (newPage) => {
  data.pageNum = newPage;
  load();
};

/**
 * 处理每页条数变化
 */
const handleSizeChange = (newSize) => {
  data.pageSize = newSize;
  data.pageNum = 1; // 重置到第一页
  load();
};

/**
 * 打开新增弹窗
 */
const handleAdd = () => {
  data.form = {
    receiverName: "",
    receiverPhone: "",
    addressInfor: "",
    detailAddress: "",
    postalCode: "",
    isDefault: "0",
  };
  data.formVisible = true;
};

/**
 * 打开编辑弹窗
 */
const handleEdit = (row) => {
  // 深拷贝，避免直接修改表格数据
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

/**
 * 取消操作（关闭弹窗并重置表单）
 */
const handleCancel = () => {
  data.formVisible = false;
  // 重置表单（避免下次打开时显示上次的数据）
  if (formRef.value) {
    formRef.value.resetFields();
  }
};

/**
 * 处理默认地址开关变化
 */
const handleDefaultChange = (val) => {
  console.log("默认地址开关状态:", val);
  // 可以在这里添加额外的逻辑，如提示用户
};

// ========== 工具方法 ==========

/**
 * 手机号脱敏处理（中间4位隐藏）
 */
const formatPhone = (phone) => {
  if (!phone) return "";
  return phone.replace(/(\d{3})\d{4}(\d{4})/, "$1****$2");
};
</script>

<style scoped>
/* 可以添加自定义样式 */
</style>
