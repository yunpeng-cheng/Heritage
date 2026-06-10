<template>
  <div style="width: 60%; margin: 0 auto; padding: 20px 0; min-height: 100vh">
    <!-- 返回按钮 -->
    <BackButton text="返回" />

    <div class="card" style="padding: 20px">
      <div
        style="
          font-size: 28px;
          margin-bottom: 10px;
          text-align: center;
          font-weight: bold;
        "
      >
        【{{ data.heritage.heritageName }}】
      </div>
      <div style="cursor: pointer" @click="addCollect">
        <span v-if="!data.heritage.userCollect" style="font-size: 14px"
          ><el-icon style="position: relative; top: 3px" size="18" color="#666"
            ><Star /></el-icon
          >收藏</span
        >
        <span v-else style="font-size: 14px; color: red"
          ><el-icon style="position: relative; top: 3px" size="18" color="red"
            ><StarFilled /></el-icon
          >取消收藏</span
        >
      </div>
      <div style="margin-bottom: 40px; color: #666; text-align: center">
        发布时间：{{ data.heritage.time }}
        <span style="margin-left: 30px; text-align: center"
          >浏览量：{{ data.heritage.readCount }}</span
        >
      </div>
      <div style="padding: 0 20px" v-html="data.heritage.content"></div>
    </div>
    <div style="padding: 20px">
      <!-- 发布评论区域 -->
      <el-card shadow="never" class="publish-card" style="margin-bottom: 20px">
        <h3 style="margin: 0 0 15px 0; font-size: 16px">发布评价</h3>
        <el-form
          :model="commentForm"
          :rules="data.rules"
          ref="commentFormRef"
          label-width="0px"
          style="padding: 20px"
        >
          <el-form-item prop="content" style="display: flex">
            <el-input
              v-model="commentForm.content"
              type="textarea"
              placeholder="请输入你的非遗评价内容..."
              style="resize: none; width: 80%"
              :autosize="{ minRows: 1, maxRows: 5 }"
            ></el-input>
            <el-button
              type="primary"
              @click="publishComment"
              :loading="publishing"
              style="text-align: right; margin-left: 20px"
              >提交评论</el-button
            >
          </el-form-item>
          <el-form-item style="text-align: right; margin-bottom: 0">
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 评论列表区域 -->
      <el-card shadow="never" class="list-card">
        <h3 style="margin: 0 0 15px 0; font-size: 16px">
          评价列表（{{ data.total }}条）
        </h3>

        <!-- 空列表提示 -->
        <el-empty
          description="暂无评价，快来抢沙发吧！"
          v-if="data.commentList.length === 0"
        >
        </el-empty>

        <!-- 评论列表 -->
        <div class="card">
          <div
            v-for="item in data.commentList"
            :key="item.id"
            style="
              margin-bottom: 20px;
              padding-bottom: 20px;
              border-bottom: 1px solid #eee;
            "
          >
            <div style="display: flex; align-items: flex-start; grid-gap: 20px">
              <img
                style="
                  width: 50px;
                  height: 50px;
                  border-radius: 50%;
                  display: block;
                "
                :src="item.userAvatar"
                alt=""
              />
              <div style="flex: 1">
                <div style="color: #666; margin-bottom: 10px">
                  {{ item.userName }}
                  <span style="margin-left: 10px">{{ item.time }}</span>
                </div>
                <div>{{ item.content }}</div>
              </div>
            </div>
          </div>

          <!-- 分页组件 -->
          <div v-if="data.total">
            <el-pagination
              @current-change="loadCommentList"
              layout="total, prev, pager, next"
              :page-size="data.pageSize"
              v-model:current-page="data.pageNum"
              :total="data.total"
            />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage, ElMessageBox } from "element-plus";
import BackButton from "@/components/BackButton.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  id: router.currentRoute.value.query.id,
  heritage: {},
  commentList: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  rules: {
    content: [
      { required: true, message: "请输入评论内容", trigger: "blur" },
      {
        min: 1,
        max: 500,
        message: "评价内容长度在 1 到 500 个字之间",
        trigger: "blur",
      },
    ],
  },
});
const publishing = ref(false); // 提交加载状态
const commentFormRef = ref(null); // 表单引用
// 发布评论表单
const commentForm = reactive({
  content: "", // 评论内容
  userId: data.user.id || 0, // 当前用户ID
  heritageId: data.id, // 关联非遗ID
});

//收藏
const addCollect = () => {
  request
    .post("/collect/add", { userId: data.user.id, heritageId: data.id })
    .then((res) => {
      if (res.code === "200") {
        ElMessage.success("操作成功");
        loadHeritage();
      } else {
        ElMessage.error(res.msg);
      }
    });
};

const loadCommentList = () => {
  request
    .get("/comment/selectPage", {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        heritageId: data.id,
      },
    })
    .then((res) => {
      if (res.code === "200") {
        data.commentList = res.data?.list || [];
        data.total = res.data?.total;
      } else {
        ElMessage.error(res.msg);
      }
    });
};
loadCommentList();
const publishComment = () => {
  // 1. 表单校验
  commentFormRef.value.validate((valid) => {
    if (!valid) return;

    // 2. 校验用户是否登录（实际项目可通过权限拦截器处理）
    if (!commentForm.userId) {
      ElMessage.warning("请先登录再发布评价");
      return;
    }

    // 3. 提交评论
    publishing.value = true;
    request
      .post("/comment/add", commentForm)
      .then((res) => {
        if (res.code === "200") {
          ElMessage.success("评价发布成功！");
          // 4. 重置表单+刷新列表
          commentForm.content = "";
          data.pageNum = 1; // 回到第一页

          //打印表单数据
          console.log(commentForm);
        } else {
          ElMessage.error(res.msg);
        }
      })
      .finally(() => {
        publishing.value = false;
        loadCommentList();
      });
  });
};
const handleSelectionChange = (rows) => {
  data.ids = rows.map((v) => v.id);
};

const loadHeritage = () => {
  request.get("/heritage/selectById/" + data.id).then((res) => {
    data.heritage = res.data;
  });
};
loadHeritage();
</script>

<style>
</style>