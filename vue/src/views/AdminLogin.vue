<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo">
        <div class="logo-text">非遗文化传承系统</div>
        <div class="logo-subtext">Intangible Cultural Heritage System</div>
      </div>
      <div class="title">管理员登录</div>
      <el-form ref="formRef" :model="data.form" :rules="data.rules">
        <el-form-item prop="username">
          <el-input
            :prefix-icon="User"
            size="large"
            v-model="data.form.username"
            placeholder="请输入管理员账号"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            show-password
            :prefix-icon="Lock"
            size="large"
            v-model="data.form.password"
            placeholder="请输入密码"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            size="large"
            type="primary"
            style="width: 100%"
            @click="login"
            >登 录</el-button
          >
        </el-form-item>
        <div class="link-container">
          <a href="/login">普通用户登录</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { User, Lock } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";

const data = reactive({
  form: { role: "ADMIN" },
  rules: {
    username: [
      { required: true, message: "请输入管理员账号", trigger: "blur" },
    ],
    password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  },
});

const formRef = ref();
const login = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 表示表单校验通过
      request.post("/login", data.form).then((res) => {
        if (res.code === "200") {
          ElMessage.success("登录成功");
          // 存储用户信息到浏览器的缓存
          localStorage.setItem("xm-user", JSON.stringify(res.data));
          // 跳转到管理员页面
          router.push("/manager/home");
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  });
};
</script>

<style scoped>
@import "@/assets/css/auth.css";
</style>
