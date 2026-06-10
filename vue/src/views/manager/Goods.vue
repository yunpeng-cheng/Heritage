<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input
        v-model="data.name"
        prefix-icon="Search"
        style="width: 240px; margin-right: 10px"
        placeholder="请输入商品名称查询"
      ></el-input>
      <el-input
        v-model="data.goodsCode"
        prefix-icon="Search"
        style="width: 240px; margin-right: 10px"
        placeholder="请输入商品编号查询"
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
        <el-table-column prop="goodsCode" label="商品编号"></el-table-column>
        <el-table-column prop="name" label="名称"></el-table-column>
        <el-table-column prop="heritageId" label="关联非遗ID"></el-table-column>
        <el-table-column label="封面" width="100">
          <template #default="scope">
            <el-image
              style="width: 50px; height: 50px; border-radius: 5px"
              :src="scope.row.coverImg"
              :preview-src-list="[scope.row.coverImg]"
              preview-teleported
            ></el-image>
          </template>
        </el-table-column>

        <el-table-column
          prop="price"
          label="售价（单位：元）"
        ></el-table-column>
        <el-table-column prop="stock" label="库存数量"></el-table-column>
        <el-table-column
          show-overflow-tooltip
          prop="description"
          label="简介"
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
        <el-table-column prop="status" label="商品状态">
          <template #default="scope">
            <el-button
              type="danger"
              v-if="scope.row.status === 0"
              @click="toggleStatus(scope.row)"
              >下架</el-button
            >

            <el-button
              type="warning"
              v-if="scope.row.status === 1"
              @click="toggleStatus(scope.row)"
              >上架</el-button
            >
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间"></el-table-column>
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
      title="分类信息"
      v-model="data.formVisible"
      width="50%"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="data.form"
        :rules="data.rules"
        label-width="100px"
        style="padding: 20px"
      >
        <el-form-item prop="goodsCode" label="商品编号">
          <el-input
            v-model="data.form.goodsCode"
            placeholder="请输入商品编号（如：G20260119001，唯一标识）"
          ></el-input>
        </el-form-item>
        <el-form-item prop="name" label="名称">
          <el-input
            v-model="data.form.name"
            placeholder="请输入名称"
          ></el-input>
        </el-form-item>
        <el-form-item prop="heritageId" label="关联非遗ID">
          <el-input
            v-model="data.form.heritageId"
            placeholder="请输入关联非遗ID"
          ></el-input>
        </el-form-item>
        <el-form-item prop="coverImg" label="图片">
          <el-upload
            :action="baseUrl + '/files/upload'"
            :headers="{ token: data.user.token }"
            :on-success="handleFileUpload"
            list-type="picture"
            :show-file-list="false"
          >
            <img
              v-if="data.form.coverImg"
              style="width: 200px; height: 100px; border-radius: 5px"
              :src="data.form.coverImg"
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
        <el-form-item prop="price" label="售价">
          <el-input
            v-model="data.form.price"
            placeholder="请输入商品售价（单位：元，保留2位小数）"
          ></el-input>
        </el-form-item>
        <el-form-item prop="stock" label="库存">
          <el-input
            v-model="data.form.stock"
            placeholder="请输入库存数"
          ></el-input>
        </el-form-item>
        <el-form-item prop="description" label="商品简介">
          <el-input
            type="textarea"
            :rows="3"
            v-model="data.form.description"
            placeholder="请输入简介"
          ></el-input>
        </el-form-item>
        <el-form-item prop="content" label="商品详情">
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
      title="商品详情"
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

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: null,
  goodsCode: null,
  ids: [],
  viewVisible: false,
  content: null,
  rules: {
    goodsCode: [{ required: true, message: "请输入商品编号", trigger: "blur" }],
    name: [{ required: true, message: "请输入名称", trigger: "blur" }],
    heritageId: [
      { required: true, message: "请输入关联非遗ID", trigger: "change" },
    ],
    coverImg: [
      { required: true, message: "请输入商品封面图URL", trigger: "blur" },
    ],
    price: [{ required: true, message: "请输入售价", trigger: "blur" }],
    stock: [{ required: true, message: "请输入库存", trigger: "blur" }],
    description: [{ required: true, message: "请输入简介", trigger: "blur" }],
    content: [{ required: true, message: "请输入商品详情）", trigger: "blur" }],
  },
});
const view = (content) => {
  data.content = content;
  data.viewVisible = true;
};

const baseUrl = import.meta.env.VITE_BASE_URL;
const handleFileUpload = (res) => {
  data.form.coverImg = res.data;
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
    .get("/goods/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name,
        goodsCode: data.goodsCode,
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
  request.post("/goods/add", data.form).then((res) => {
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
  request.put("/goods/update", data.form).then((res) => {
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
      request.delete("/goods/delete/" + id).then((res) => {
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
      request.delete("/goods/delete/batch", { data: data.ids }).then((res) => {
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
//切换状态
const toggleStatus = (row) => {
  const statusText = row.status === 1 ? "上架" : "下架";
  ElMessageBox.confirm(`您确定要将该商品${statusText}吗？`, "状态切换确认", {
    type: "warning",
  })
    .then(() => {
      // 确认后，调用后端接口（同优化点 1 的接口逻辑）
      request.put("/goods/updateStatus", row).then((res) => {
        if (res.code === "200") {
          row.status = row.status === 1 ? 0 : 1;
          ElMessage.success(`商品${statusText}成功`);
        } else {
          ElMessage.error(res.msg);
        }
      });
    })
    .catch(() => {
      ElMessage.info("已取消状态切换");
    });
};

const reset = () => {
  data.name = null;
  data.goodsCode = null;
  data.pageNum = 1;
  load();
};

load();
</script>