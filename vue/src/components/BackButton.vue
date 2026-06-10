<template>
  <div class="back-button-container" :style="containerStyle">
    <el-button
      type="text"
      :size="size"
      @click="handleBack"
      class="back-button"
    >
      <el-icon :size="iconSize"><ArrowLeft /></el-icon>
      <span style="margin-left: 5px">{{ text }}</span>
    </el-button>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import { ArrowLeft } from '@element-plus/icons-vue';

const props = defineProps({
  // 返回路径，如果不传则使用默认的返回逻辑
  to: {
    type: String,
    default: ''
  },
  // 按钮文字
  text: {
    type: String,
    default: '返回上级'
  },
  // 按钮尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 图标尺寸
  iconSize: {
    type: Number,
    default: 16
  },
  // 上边距
  top: {
    type: String,
    default: '0'
  },
  // 下边距
  bottom: {
    type: String,
    default: '20px'
  },
  // 左边距
  left: {
    type: String,
    default: '0'
  }
});

const router = useRouter();

// 容器样式
const containerStyle = computed(() => ({
  marginTop: props.top,
  marginBottom: props.bottom,
  marginLeft: props.left
}));

// 返回方法
const handleBack = () => {
  if (props.to) {
    // 如果指定了返回路径，则跳转到指定路径
    router.push(props.to);
  } else {
    // 否则使用浏览器的返回功能
    if (window.history.length > 1) {
      router.back();
    } else {
      // 如果没有历史记录，则返回首页
      router.push('/front/home');
    }
  }
};
</script>

<style scoped>
.back-button-container {
  display: flex;
  align-items: center;
}

.back-button {
  display: flex;
  align-items: center;
  color: #606266;
  transition: color 0.3s;
}

.back-button:hover {
  color: #409eff;
}
</style>
