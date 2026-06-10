<template>
  <div style="width: 60%; margin: 0 auto; padding: 20px 0; min-height: 100vh">
    <!-- 返回按钮 -->
    <BackButton text="返回上级" />

    <div class="card" style="margin-bottom: 20px">
      <div style="display: flex; grid-gap: 20px">
        <img
          :src="data.activity.img"
          alt=""
          style="width: 300px; height: 300px; border-radius: 5px"
        />
        <div style="flex: 1">
          <div style="font-size: 24px; margin-bottom: 20px">
            {{ data.activity.name }}
          </div>
          <div
            style="
              font-size: 16px;
              color: #666;
              display: flex;
              align-items: center;
              margin-bottom: 20px;
            "
          >
            <span style="margin-right: 20px"
              >时间：{{ data.activity.startTime }} ~
              {{ data.activity.endTime }}</span
            >
            <el-tag type="success" v-if="data.activity.status === 0"
              >报名中</el-tag
            >
            <el-tag type="primary" v-if="data.activity.status === 1"
              >进行中</el-tag
            >
            <el-tag type="danger" v-if="data.activity.status === 2"
              >已结束</el-tag
            >
          </div>
          <div style="margin-bottom: 20px; color: #666">
            报名人数：{{ data.activity.num }}
          </div>
          <div style="line-height: 24px; font-size: 16px; margin-bottom: 40px">
            {{ data.activity.introduce }}
          </div>
          <div>
            <el-button
              @click="handleAdd"
              :disabled="data.activity.status !== 0"
              style="width: 100px; height: 40px"
              type="primary"
              >我要报名</el-button
            >
          </div>
        </div>
      </div>
    </div>

    <div>
      <el-tabs v-model="data.activeName">
        <el-tab-pane label="活动详情" name="活动详情">
          <div v-html="data.activity.content"></div>
        </el-tab-pane>
        <el-tab-pane label="用户评价" name="用户评价">
          <!-- 评价列表 -->
          <div v-if="data.commentList.length > 0" class="comment-list">
            <div
              v-for="comment in data.commentList"
              :key="comment.id"
              class="comment-item"
            >
              <div class="comment-header">
                <img
                  v-if="comment.userAvatar"
                  :src="comment.userAvatar"
                  alt="用户头像"
                  class="user-avatar"
                />
                <img
                  v-else
                  src="@/assets/imgs/avatar.png"
                  alt="默认头像"
                  class="user-avatar"
                />
                <span class="user-name">{{ comment.userName }}</span>
                <span class="comment-time">{{
                  formatDate(comment.createTime)
                }}</span>
                <el-rate
                  v-model="comment.score"
                  :max="5"
                  disabled
                  show-score
                ></el-rate>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无评价"></el-empty>

          <!-- 评价表单 -->
          <div
            v-if="
              data.userEnroll && !data.userComment && data.activity.status === 2
            "
            class="comment-form-container"
          >
            <CommentForm
              :enroll-id="data.userEnroll.id"
              :activity-id="data.activity.id"
              @submit-success="getComments"
            />
          </div>
          <div
            v-else-if="
              data.userEnroll && !data.userComment && data.activity.status !== 2
            "
            class="comment-tip"
          >
            <el-alert
              title="活动结束后才能评价"
              type="info"
              show-icon
              :closable="false"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog
      title="报名信息"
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
        <el-form-item label="报名时间">
          <div>{{ data.activity.startTime }} ~ {{ data.activity.endTime }}</div>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input
            v-model="data.form.name"
            placeholder="请输入姓名"
          ></el-input>
        </el-form-item>
        <el-form-item prop="phone" label="电话">
          <el-input
            v-model="data.form.phone"
            placeholder="请输入电话"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="add">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import { ElMessage } from "element-plus";
import BackButton from "@/components/BackButton.vue";
import CommentForm from "@/components/CommentForm.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  id: router.currentRoute.value.query.id,
  activity: {},
  activeName: "活动详情",
  formVisible: false,
  form: {},
  rules: {
    name: [{ required: true, message: "请输入姓名", trigger: "blur" }],
    phone: [{ required: true, message: "请输入电话", trigger: "blur" }],
  },
  commentList: [],
  userEnroll: null,
  userComment: null,
});

const formRef = ref();

// 格式化日期
const formatDate = (date) => {
  if (!date) return "";
  return new Date(date).toLocaleString();
};

// 获取评价列表
const getComments = () => {
  request
    .get("/api/comment/selectByActivityId", {
      params: { activityId: data.activity.id },
    })
    .then((res) => {
      if (res.code === "200") {
        data.commentList = res.data || [];
        // 检查当前用户是否已评价
        if (data.user.id) {
          data.userComment = data.commentList.find(
            (c) => c.userId === data.user.id
          );
        }
      }
    });
};

// 检查用户是否已报名
const checkUserEnroll = () => {
  if (data.user.id) {
    request
      .get("/enroll/selectByUserId", {
        params: { userId: data.user.id, activityId: data.activity.id },
      })
      .then((res) => {
        if (res.code === "200" && res.data) {
          data.userEnroll = res.data;
          // 检查用户是否已评价
          getComments();
        }
      });
  }
};

request.get("/activity/selectById/" + data.id).then((res) => {
  data.activity = res.data;
  checkUserEnroll();
});

const handleAdd = () => {
  data.form = {};
  data.formVisible = true;
};

const add = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      data.form.userId = data.user.id;
      data.form.activityId = data.activity.id;
      request.post("/enroll/add", data.form).then((res) => {
        if (res.code === "200") {
          ElMessage.success("报名成功");
          data.formVisible = false;
          // 重新检查用户报名状态
          checkUserEnroll();
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  });
};
</script>

<style scoped>
.comment-list {
  margin-top: 20px;
}

.comment-item {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
}

.user-name {
  font-weight: 500;
  margin-right: 15px;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
  margin-right: 15px;
}

.comment-content {
  line-height: 1.5;
  color: #606266;
}

.comment-form-container {
  margin-top: 30px;
}
</style>
