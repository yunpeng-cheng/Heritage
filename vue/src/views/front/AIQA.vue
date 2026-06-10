<template>
  <div class="ai-qa-container">
    <div class="chat-header">
      <div class="header-title">
        <el-icon class="icon" size="24"><bot /></el-icon>
        <span>AI非遗问答</span>
      </div>
      <div class="header-subtitle">智能解答非遗历史、工艺相关问题</div>
    </div>

    <div class="chat-container" ref="chatContainer">
      <div v-for="(message, index) in messages" :key="index" :class="['message-item', message.type]">
        <div class="avatar">
          <el-icon v-if="message.type === 'user'" size="32"><user /></el-icon>
          <el-icon v-else size="32"><bot /></el-icon>
        </div>
        <div class="message-content">
          <div v-if="message.type === 'ai' && message.isLoading" class="loading-indicator">
            <span class="loading-dots">
              <span></span>
              <span></span>
              <span></span>
            </span>
            <span>正在思考...</span>
          </div>
          <div v-else v-html="formatMessage(message.content)" class="text-content"></div>
          <div v-if="message.type === 'ai' && message.sources && message.sources.length > 0" class="sources-container">
            <div class="sources-title">参考来源:</div>
            <div class="sources-list">
              <div v-for="(source, idx) in message.sources" :key="idx" class="source-item">
                <span class="source-num">{{ idx + 1 }}</span>
                <span class="source-name">{{ getSourceName(source.metadata.source) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="input-container">
      <div class="quick-questions">
        <span class="quick-label">快速提问:</span>
        <el-button
          v-for="question in quickQuestions"
          :key="question"
          size="small"
          @click="sendQuestion(question)"
        >
          {{ question }}
        </el-button>
      </div>
      <div class="input-wrapper">
        <el-input
          v-model="inputMessage"
          placeholder="请输入您关于非遗的问题..."
          @keyup.enter="handleSend"
          :disabled="isLoading"
        />
        <el-button
          type="primary"
          @click="handleSend"
          :disabled="!inputMessage.trim() || isLoading"
          :loading="isLoading"
        >
          <el-icon><send /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from "vue";

const messages = ref([
  {
    type: "ai",
    content: "您好！我是AI非遗问答助手，很高兴为您解答关于非遗历史、工艺的相关问题。请问您想了解什么？",
    isLoading: false,
    sources: []
  }
]);

const inputMessage = ref("");
const isLoading = ref(false);
const chatContainer = ref(null);

const quickQuestions = [
  "梅山剪纸的历史起源",
  "景德镇瓷器有哪些品类",
  "苗族银饰的文化内涵",
  "昆曲的艺术特点"
];

const formatMessage = (content) => {
  return content
    .replace(/。/g, "。<br>")
    .replace(/！/g, "！<br>")
    .replace(/\n/g, "<br>")
    .replace(/一、/g, "<strong>一、</strong>")
    .replace(/二、/g, "<strong>二、</strong>")
    .replace(/三、/g, "<strong>三、</strong>")
    .replace(/四、/g, "<strong>四、</strong>")
    .replace(/五、/g, "<strong>五、</strong>");
};

const getSourceName = (path) => {
  if (!path) return "未知来源";
  const parts = path.split("/");
  const filename = parts[parts.length - 1];
  return filename.replace(".txt", "");
};

const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
    }
  });
};

const sendQuestion = (question) => {
  inputMessage.value = question;
  handleSend();
};

const handleSend = async () => {
  const question = inputMessage.value.trim();
  if (!question || isLoading.value) return;

  messages.value.push({
    type: "user",
    content: question,
    isLoading: false,
    sources: []
  });

  messages.value.push({
    type: "ai",
    content: "",
    isLoading: true,
    sources: []
  });

  inputMessage.value = "";
  isLoading.value = true;

  scrollToBottom();

  try {
    const response = await fetch("http://localhost:8000/api/ai/qa", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ question })
    });

    const result = await response.json();

    if (result.success) {
      messages.value[messages.value.length - 1] = {
        type: "ai",
        content: result.answer,
        isLoading: false,
        sources: result.sources || []
      };
    } else {
      messages.value[messages.value.length - 1] = {
        type: "ai",
        content: `抱歉，未能为您解答：${result.error || "未知错误"}`,
        isLoading: false,
        sources: []
      };
    }
  } catch (error) {
    messages.value[messages.value.length - 1] = {
      type: "ai",
      content: `网络错误，请稍后重试：${error.message}`,
      isLoading: false,
      sources: []
    };
  } finally {
    isLoading.value = false;
    scrollToBottom();
  }
};

onMounted(() => {
  scrollToBottom();
});
</script>

<style scoped>
.ai-qa-container {
  display: flex;
  flex-direction: column;
  height: 600px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.chat-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  color: #fff;
  text-align: center;
}

.header-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 5px;
}

.icon {
  color: #ffd700;
}

.header-subtitle {
  font-size: 14px;
  opacity: 0.9;
}

.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f8f9fa;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-item.user .message-content {
  background: #667eea;
  color: #fff;
  border-radius: 16px 16px 4px 16px;
}

.message-item.ai .message-content {
  background: #fff;
  color: #333;
  border-radius: 16px 16px 16px 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.avatar {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.message-item.user .avatar {
  background: #667eea;
}

.message-item.ai .avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  word-break: break-word;
}

.text-content {
  line-height: 1.8;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #667eea;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  animation: dotPulse 1.4s infinite ease-in-out;
}

.loading-dots span:nth-child(1) { animation-delay: 0s; }
.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotPulse {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.sources-container {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #e0e0e0;
}

.sources-title {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.sources-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.source-item {
  display: flex;
  align-items: center;
  gap: 4px;
  background: #f0f0f0;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  color: #666;
}

.source-num {
  background: #667eea;
  color: #fff;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
}

.source-name {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.input-container {
  padding: 16px;
  background: #fff;
  border-top: 1px solid #e0e0e0;
}

.quick-questions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.quick-label {
  font-size: 13px;
  color: #999;
}

.quick-questions .el-button {
  background: #f5f5f5;
  border: 1px solid #e0e0e0;
  color: #666;
}

.quick-questions .el-button:hover {
  background: #667eea;
  border-color: #667eea;
  color: #fff;
}

.input-wrapper {
  display: flex;
  gap: 10px;
}

.input-wrapper .el-input {
  flex: 1;
}

.input-wrapper .el-button {
  flex-shrink: 0;
  padding: 0 24px;
}

::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #999;
}
</style>