<template>
  <div class="login-container">
    <div class="login-box register-box">
      <div class="logo">
        <div class="logo-text">非遗文化传承系统</div>
        <div class="logo-subtext">Intangible Cultural Heritage System</div>
      </div>
      <div class="title">欢 迎 注 册</div>
      <el-form ref="formRef" :model="data.form" :rules="data.rules">
        <el-form-item prop="phone">
          <el-input
            :prefix-icon="Phone"
            size="large"
            v-model="data.form.phone"
            placeholder="请输入手机号"
          ></el-input>
        </el-form-item>
        <el-form-item prop="code">
          <el-input
            :prefix-icon="Message"
            size="large"
            v-model="data.form.code"
            placeholder="请输入验证码"
          >
            <template #append>
              <el-button
                :disabled="data.countdown > 0"
                @click.prevent="sendCode"
                type="text"
                >{{
                  data.countdown > 0
                    ? `${data.countdown}秒后重新发送`
                    : "发送验证码"
                }}</el-button
              >
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="name">
          <el-input
            :prefix-icon="User"
            size="large"
            v-model="data.form.name"
            placeholder="请输入姓名"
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
        <el-form-item prop="confirmPassword">
          <el-input
            show-password
            :prefix-icon="Lock"
            size="large"
            v-model="data.form.confirmPassword"
            placeholder="请确认密码"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            size="large"
            type="primary"
            style="width: 100%"
            @click="register"
            >注 册</el-button
          >
        </el-form-item>
        <div class="link-container">
          <a href="/login">已有账号？请登录</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { User, Lock, Phone, Message } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";

const validatePass = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请确认密码"));
  } else {
    if (value !== data.form.password) {
      callback(new Error("确认密码跟原密码不一致!"));
    }
    callback();
  }
};

const validatePhone = (rule, value, callback) => {
  const phoneRegex = /^1[3-9]\d{9}$/;
  if (!value) {
    callback(new Error("请输入手机号"));
  } else if (!phoneRegex.test(value)) {
    callback(new Error("请输入正确的手机号格式"));
  } else {
    callback();
  }
};

const validateCode = (rule, value, callback) => {
  const codeRegex = /^\d{6}$/;
  if (!value) {
    callback(new Error("请输入验证码"));
  } else if (!codeRegex.test(value)) {
    callback(new Error("请输入6位数字验证码"));
  } else {
    callback();
  }
};

const data = reactive({
  form: {
    phone: "",
    code: "",
    name: "",
    password: "",
    confirmPassword: "",
  },
  rules: {
    phone: [{ validator: validatePhone, trigger: "blur" }],
    code: [{ validator: validateCode, trigger: "blur" }],
    name: [
      { required: true, message: "请输入姓名", trigger: "blur" },
      { min: 2, max: 20, message: "姓名长度为2-20位", trigger: "blur" },
    ],
    password: [
      { required: true, message: "请输入密码", trigger: "blur" },
      {
        pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/,
        message: "密码长度8-16位，包含字母和数字",
        trigger: "blur",
      },
    ],
    confirmPassword: [{ validator: validatePass, trigger: "blur" }],
  },
  countdown: 0,
});

const formRef = ref();

// 发送验证码
const sendCode = () => {
  formRef.value.validateField("phone", () => {
    request.post(`/sendCode?phone=${data.form.phone}`).then((res) => {
      if (res.code === "200") {
        ElMessage.success("验证码已发送");
        // 开始倒计时
        data.countdown = 60;
        const timer = setInterval(() => {
          data.countdown--;
          if (data.countdown <= 0) {
            clearInterval(timer);
          }
        }, 1000);
      } else {
        ElMessage.error(res.msg);
      }
    });
  });
};
// 注册
const register = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 表示表单校验通过
      const { phone, code, name, password } = data.form;
      const user = {
        phone,
        name,
        password,
      };

      request.post(`/register?code=${code}`, user).then((res) => {
        if (res.code === "200") {
          ElMessage.success("注册成功");
          router.push("/login");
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