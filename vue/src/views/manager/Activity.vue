<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input
        v-model="data.name"
        prefix-icon="Search"
        style="width: 240px; margin-right: 10px"
        placeholder="请输入活动名称查询"
      ></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin: 0 10px" @click="reset"
        >重置</el-button
      >
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table
        stripe
        tooltip-effect="dark myEff"
        :data="data.tableData"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column
          prop="name"
          label="名称"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column prop="img" label="图片">
          <template #default="scope">
            <el-image
              style="
                width: 100px;
                height: 80px;
                display: block;
                border-radius: 5px;
              "
              :src="scope.row.img"
              :preview-src-list="[scope.row.img]"
              preview-teleported
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column label="开始时间">
          <template #default="scope">
            <!-- 核心：替换T为空格，兼容ISO格式 → YYYY-MM-DD HH:mm:ss -->
            {{
              scope.row.startTime ? scope.row.startTime.replace("T", " ") : "——"
            }}
          </template>
        </el-table-column>
        <el-table-column label="结束时间">
          <template #default="scope">
            {{ scope.row.endTime ? scope.row.endTime.replace("T", " ") : "——" }}
          </template>
        </el-table-column>
        <el-table-column
          prop="introduce"
          label="简介"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column prop="content" label="详情">
          <template #default="scope">
            <el-button
              size="small"
              type="primary"
              @click="view(scope.row.content)"
              >查看详情</el-button
            >
          </template>
        </el-table-column>
        <el-table-column prop="num" label="报名人数"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template v-slot="scope">
            <el-tag type="primary" v-if="scope.row.status === 0">报名中</el-tag>
            <el-tag type="success" v-if="scope.row.status === 1">进行中</el-tag>
            <el-tag type="danger" v-if="scope.row.status === 2">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template v-slot="scope">
            <el-button
              type="primary"
              circle
              :icon="Edit"
              @click="handleEdit(scope.row)"
            ></el-button>
            <el-button
              type="danger"
              circle
              :icon="Delete"
              @click="del(scope.row.id)"
            ></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination
        @current-change="load"
        background
        layout="total, prev, pager, next"
        :page-size="data.pageSize"
        v-model:current-page="data.pageNum"
        :total="data.total"
      />
    </div>

    <el-dialog
      title="活动信息"
      v-model="data.formVisible"
      width="50%"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="data.form"
        :rules="data.rules"
        label-width="90px"
        style="padding: 20px"
      >
        <el-form-item prop="name" label="名称">
          <el-input
            v-model="data.form.name"
            placeholder="请输入名称"
          ></el-input>
        </el-form-item>
        <el-form-item prop="img" label="图片">
          <el-upload
            :action="baseUrl + '/files/upload'"
            :headers="{ token: data.user.token }"
            :on-success="handleFileUpload"
            list-type="picture"
            :show-file-list="false"
          >
            <img
              v-if="data.form.img"
              style="width: 200px; height: 100px; border-radius: 5px"
              :src="data.form.img"
              alt=""
            />
            <div
              v-else
              style="
                width: 200px;
                height: 150px;
                border-radius: 5px;
                border: 1px dashed #ccc;
                display: flex;
                align-items: center;
                justify-content: center;
              "
            >
              上传图片
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item prop="startTime" label="开始时间">
          <el-date-picker
            style="width: 100%"
            v-model="data.form.startTime"
            type="datetime"
            placeholder="时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item prop="endTime" label="结束时间">
          <el-date-picker
            style="width: 100%"
            v-model="data.form.endTime"
            type="datetime"
            placeholder="时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item prop="introduce" label="简介">
          <el-input
            type="textarea"
            :rows="3"
            v-model="data.form.introduce"
            placeholder="请输入简介"
          ></el-input>
        </el-form-item>
        <el-form-item prop="content" label="内容">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
              style="border-bottom: 1px solid #ccc"
              :editor="editorRef"
              :mode="mode"
            />
            <Editor
              style="height: 500px; overflow-y: hidden"
              v-model="data.form.content"
              :mode="mode"
              :defaultConfig="editorConfig"
              @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      title="内容"
      v-model="data.viewVisible"
      width="50%"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div
        class="editor-content-view"
        style="padding: 20px"
        v-html="data.content"
      ></div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.viewVisible = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete, Edit } from "@element-plus/icons-vue";
import "@wangeditor/editor/dist/css/style.css"; // 引入 css
import { onBeforeUnmount, shallowRef } from "vue";
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";
import dayjs from "dayjs";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: null,
  ids: [],
  viewVisible: false,
  content: null,
  rules: {
    name: [{ required: true, message: "请输入名称", trigger: "blur" }],
    img: [{ required: true, message: "请上传图片", trigger: "blur" }],
    startTime: [{ required: true, message: "请输入开始时间", trigger: "blur" }],
    endTime: [{ required: true, message: "请输入结束时间", trigger: "blur" }],
    description: [{ required: true, message: "请填写简介", trigger: "blur" }],
    content: [{ required: true, message: "请输入内容", trigger: "blur" }],
  },
});

const view = (content) => {
  data.content = content;
  data.viewVisible = true;
};

const baseUrl = import.meta.env.VITE_BASE_URL;
const handleFileUpload = (res) => {
  data.form.img = res.data;
};

/* wangEditor5 初始化开始 */
const editorRef = shallowRef(); // 编辑器实例，必须用 shallowRef
const mode = "default";
const editorConfig = { MENU_CONF: {} };
// 图片上传配置
editorConfig.MENU_CONF["uploadImage"] = {
  headers: {
    token: data.user.token,
  },
  server: baseUrl + "/files/wang/upload", // 服务端图片上传接口
  fieldName: "file", // 服务端图片上传接口参数
};
// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});
// 记录 editor 实例，重要！
const handleCreated = (editor) => {
  editorRef.value = editor;
};
/* wangEditor5 初始化结束 */

const formRef = ref();

const load = () => {
  request
    .get("/activity/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name,
      },
    })
    .then((res) => {
      if (res.code === "200") {
        data.tableData = res.data?.list || [];
        data.total = res.data?.total;
      } else {
        ElMessage.error(res.msg);
      }
    });
};

const handleAdd = () => {
  data.form = {};
  data.formVisible = true;
};

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

const add = () => {
  request.post("/activity/add", data.form).then((res) => {
    if (res.code === "200") {
      ElMessage.success("操作成功");
      data.formVisible = false;
      load();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const update = () => {
  request.put("/activity/update", data.form).then((res) => {
    if (res.code === "200") {
      ElMessage.success("操作成功");
      data.formVisible = false;
      load();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      data.form.id ? update() : add();
    }
  });
};

const del = (id) => {
  ElMessageBox.confirm("删除后数据无法恢复，您确定删除吗？", "删除确认", {
    type: "warning",
  })
    .then((res) => {
      request.delete("/activity/delete/" + id).then((res) => {
        if (res.code === "200") {
          ElMessage.success("删除成功");
          load();
        } else {
          ElMessage.error(res.msg);
        }
      });
    })
    .catch((err) => {
      console.error(err);
    });
};
const delBatch = () => {
  if (!data.ids.length) {
    ElMessage.warning("请选择数据");
    return;
  }
  ElMessageBox.confirm("删除后数据无法恢复，您确定删除吗？", "删除确认", {
    type: "warning",
  })
    .then((res) => {
      request
        .delete("/activity/delete/batch", { data: data.ids })
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("操作成功");
            load();
          } else {
            ElMessage.error(res.msg);
          }
        });
    })
    .catch((err) => {
      console.error(err);
    });
};
const handleSelectionChange = (rows) => {
  data.ids = rows.map((v) => v.id);
};

const reset = () => {
  data.name = null;
  load();
};
const formatDateTime = (row, column) => {
  // 获取当前列对应的时间值（startTime/endTime）
  const timeStr = row[column.prop];
  // 空值处理
  if (!timeStr) return "——";

  try {
    // 兼容前端绑定的ISO格式（YYYY-MM-DDTHH:mm:ss），替换T为空格
    const formatStr = timeStr.replace("T", " ");
    // 解析为Date对象（兼容各种时间格式）
    const date = new Date(formatStr);

    // 格式化：YYYY-MM-DD HH:mm:ss（补零处理）
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    const hours = String(date.getHours()).padStart(2, "0");
    const minutes = String(date.getMinutes()).padStart(2, "0");
    const seconds = String(date.getSeconds()).padStart(2, "0");

    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  } catch (e) {
    // 解析失败时返回原始值（避免页面报错）
    console.warn("时间格式化失败：", timeStr, e);
    return timeStr;
  }
};

load();
</script>