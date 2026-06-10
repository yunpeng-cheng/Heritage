<template>
  <div class="comment-form">
    <h3>活动评价</h3>
    <el-form :model="form" :rules="rules" ref="formRef">
      <el-form-item label="评分" prop="score">
        <el-rate v-model="form.score" :max="5" show-score></el-rate>
      </el-form-item>
      <el-form-item label="评价内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          rows="4"
          placeholder="请输入您的评价"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitForm">提交评价</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';

const props = defineProps({
  enrollId: {
    type: Number,
    required: true
  },
  activityId: {
    type: Number,
    required: true
  }
});

const formRef = ref();
const user = JSON.parse(localStorage.getItem('xm-user'));
const form = reactive({
  enrollId: props.enrollId,
  activityId: props.activityId,
  userId: user.id,
  userName: user.name,
  userAvatar: user.avatar,
  score: 5,
  content: ''
});

const rules = {
  score: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请输入评价内容', trigger: 'blur' }]
};

const emit = defineEmits(['submit-success']);

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.post('/api/comment/add', form).then(res => {
        if (res.code === '200') {
          ElMessage.success('评价成功');
          emit('submit-success');
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  });
};
</script>

<style scoped>
.comment-form {
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
  margin-top: 20px;
}

.comment-form h3 {
  margin: 0 0 20px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.el-form {
  max-width: 100%;
}

.el-form-item {
  margin-bottom: 15px;
}

.el-textarea {
  width: 100%;
}
</style>