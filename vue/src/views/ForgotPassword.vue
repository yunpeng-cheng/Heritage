<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo">
        <div class="logo-text">非遗文化传承系统</div>
        <div class="logo-subtext">Intangible Cultural Heritage System</div>
      </div>
      <div class="title">忘 记 密 码</div>
      <el-form
        ref="formRef"
        :model="forgotPasswordForm"
        :rules="rules"
        @submit.prevent="handleResetPassword"
      >
        <el-form-item prop="phone">
          <el-input
            v-model="forgotPasswordForm.phone"
            placeholder="请输入手机号码"
            prefix-icon="Phone"
            size="large"
          ></el-input>
        </el-form-item>

        <el-form-item prop="code">
          <el-input
            v-model="forgotPasswordForm.code"
            placeholder="请输入验证码"
            prefix-icon="Key"
            size="large"
          >
            <template #append>
              <el-button
                :disabled="countdown > 0"
                @click="sendCode"
                type="text"
              >
                {{ countdown > 0 ? `${countdown}s后重新发送` : "发送验证码" }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="newPassword">
          <el-input
            v-model="forgotPasswordForm.newPassword"
            show-password
            placeholder="请输入新密码"
            prefix-icon="Lock"
            size="large"
          ></el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="forgotPasswordForm.confirmPassword"
            show-password
            placeholder="请确认新密码"
            prefix-icon="Lock"
            size="large"
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            native-type="submit"
            class="reset-btn"
            :loading="loading"
          >
            重置密码
          </el-button>
        </el-form-item>
      </el-form>
      <div class="link-container">
        <a href="/login">返回登录</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";
import request from "@/utils/request.js";

// 验证手机号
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

// 验证验证码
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

// 验证密码
const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入密码"));
  } else if (value.length < 8 || value.length > 16) {
    callback(new Error("密码长度8-16位"));
  } else if (!/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/.test(value)) {
    callback(new Error("密码必须包含字母和数字"));
  } else {
    callback();
  }
};

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请确认密码"));
  } else if (value !== forgotPasswordForm.newPassword) {
    callback(new Error("两次输入的密码不一致"));
  } else {
    callback();
  }
};

// 忘记密码表单
const forgotPasswordForm = reactive({
  phone: "",
  code: "",
  newPassword: "",
  confirmPassword: "",
});

// 表单验证规则
const rules = {
  phone: [{ validator: validatePhone, trigger: "blur" }],
  code: [{ validator: validateCode, trigger: "blur" }],
  newPassword: [{ validator: validatePassword, trigger: "blur" }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: "blur" }],
};

// 加载状态
const loading = ref(false);

// 倒计时
const countdown = ref(0);

// 表单引用
const formRef = ref();

// 处理密码重置
const handleResetPassword = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 表示表单校验通过
      const { phone, code, newPassword } = forgotPasswordForm;

      loading.value = true;
      request
        .put(
          `/resetPassword?code=${code}&phone=${phone}&newPassword=${newPassword}`
        )
        .then((res) => {
          if (res.code === "200") {
            ElMessage.success("密码重置成功");
            // 密码重置成功后跳转到登录页面
            setTimeout(() => {
              router.push("/login");
            }, 1500);
          } else {
            ElMessage.error(res.msg);
          }
        })
        .finally(() => {
          loading.value = false;
        });
    }
  });
};

// 发送验证码
const sendCode = () => {
  formRef.value.validateField("phone", () => {
    request.post(`/sendCode?phone=${forgotPasswordForm.phone}`).then((res) => {
      if (res.code === "200") {
        ElMessage.success("验证码已发送");
        // 开始倒计时
        countdown.value = 60;
        const timer = setInterval(() => {
          countdown.value--;
          if (countdown.value <= 0) {
            clearInterval(timer);
          }
        }, 1000);
      } else {
        ElMessage.error(res.msg);
      }
    });
  });
};
</script>

<style scoped>
@import "@/assets/css/auth.css";

.login-box {
  max-width: 420px;
}

.link-container {
  justify-content: center;
  margin-top: 20px;
}

.reset-btn {
  width: 100%;
}
</style>