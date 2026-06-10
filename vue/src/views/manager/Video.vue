<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input
        v-model="data.title"
        prefix-icon="Search"
        style="width: 240px; margin-right: 10px"
        placeholder="请输入宣传视频标题查询"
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
        <el-table-column prop="title" label="标题" width="80"></el-table-column>
        <el-table-column
          prop="heritageName"
          label="关联非遗"
          width="80"
        ></el-table-column>
        <el-table-column prop="coverImg" label="图片" width="150">
          <template #default="scope">
            <el-image
              style="
                width: 80px;
                height: 80px;
                display: block;
                border-radius: 5px;
              "
              :src="scope.row.coverImg"
              :preview-src-list="[scope.row.coverImg]"
              preview-teleported
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="videoUrl" label="视频">
          <template #default="scope">
            <video
              controls
              :src="scope.row.videoUrl"
              style="width: 200px; height: 150px"
            ></video>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间"></el-table-column>
        <el-table-column prop="description" label="视频简介"></el-table-column>
        <el-table-column
          prop="playCount"
          label="播放量"
          width="55"
        ></el-table-column>
        <el-table-column
          prop="collectCount"
          label="收藏数"
          width="55"
        ></el-table-column>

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
      title="宣传视频信息"
      v-model="data.formVisible"
      width="40%"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="data.form"
        :rules="data.rules"
        label-width="70px"
        style="padding: 20px"
      >
        <el-form-item prop="title" label="标题">
          <el-input
            v-model="data.form.title"
            placeholder="请输入标题"
          ></el-input>
        </el-form-item>
        <el-form-item prop="heritageId" label="非遗ID"
          ><el-input
            v-model="data.form.heritageId"
            placeholder="请输入ID"
          ></el-input>
        </el-form-item>
        <el-form-item prop="coverImg" label="封面图片">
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
        <el-form-item prop="videoUrl" label="视频">
          <el-upload
            :action="baseUrl + '/files/upload'"
            :headers="{ token: data.user.token }"
            :on-success="handleVideoUpload"
          >
            <el-button type="primary" plain>上传视频</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="description" label="视频简介">
          <el-input
            type="textarea"
            :rows="3"
            v-model="data.form.description"
            placeholder="请输入简介"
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
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete, Edit } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  formVisible: false,
  form: {},
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  title: null,
  ids: [],
  rules: {
    title: [{ required: true, message: "请输入标题", trigger: "blur" }],
    heritageId: [{ required: true, message: "请输入非遗ID", trigger: "blur" }],
    coverImg: [{ required: true, message: "请上传封面图片", trigger: "blur" }],
    videoUrl: [{ required: true, message: "请上传视频文件", trigger: "blur" }],
    description: [
      { required: true, message: "请输入视频简介", trigger: "blur" },
    ],
  },
});

const baseUrl = import.meta.env.VITE_BASE_URL;
const handleFileUpload = (res) => {
  data.form.coverImg = res.data;
};
const handleVideoUpload = (res) => {
  data.form.videoUrl = res.data;
};

const formRef = ref();

const load = () => {
  request
    .get("/video/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        title: data.title,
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
  request.post("/video/add", data.form).then((res) => {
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
  request.put("/video/update", data.form).then((res) => {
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
      request.delete("/video/delete/" + id).then((res) => {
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
      request.delete("/video/delete/batch", { data: data.ids }).then((res) => {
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
  data.title = null;
  load();
};

load();
</script>