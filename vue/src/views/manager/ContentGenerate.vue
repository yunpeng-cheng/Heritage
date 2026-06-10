<template>
  <div class="content-generate-container">
    <div class="page-header">
      <h2>AI内容自动生成</h2>
      <p>支持展品介绍、资讯文案、活动文案的智能生成</p>
    </div>

    <div class="tabs-container">
      <el-tabs v-model="activeTab" type="card">
        <el-tab-pane label="展品介绍" name="exhibit">
          <div class="form-section">
            <el-form :model="exhibitForm" label-width="120px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="展品名称">
                    <el-input v-model="exhibitForm.name" placeholder="请输入展品名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="类别">
                    <el-input v-model="exhibitForm.category" placeholder="如：传统技艺" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="级别">
                    <el-select v-model="exhibitForm.level" placeholder="请选择级别">
                      <el-option label="国家级" value="国家级" />
                      <el-option label="省级" value="省级" />
                      <el-option label="市级" value="市级" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="所属地区">
                    <el-input v-model="exhibitForm.region" placeholder="如：湖南省益阳市" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="历史渊源">
                <el-input
                  v-model="exhibitForm.history"
                  type="textarea"
                  :rows="3"
                  placeholder="请简要描述展品的历史背景"
                />
              </el-form-item>
              <el-form-item label="工艺特点">
                <el-input
                  v-model="exhibitForm.craftsmanship"
                  type="textarea"
                  :rows="3"
                  placeholder="请描述展品的工艺特色"
                />
              </el-form-item>
              <el-form-item label="文化内涵">
                <el-input
                  v-model="exhibitForm.cultural_significance"
                  type="textarea"
                  :rows="3"
                  placeholder="请描述展品的文化意义"
                />
              </el-form-item>
              <el-form-item label="传承现状">
                <el-input
                  v-model="exhibitForm.inheritance_status"
                  type="textarea"
                  :rows="3"
                  placeholder="请描述展品的传承情况"
                />
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="资讯文案" name="news">
          <div class="form-section">
            <el-form :model="newsForm" label-width="120px">
              <el-form-item label="文章主题">
                <el-input v-model="newsForm.topic" placeholder="请输入文章主题" />
              </el-form-item>
              <el-form-item label="关键词">
                <el-input v-model="newsForm.keywords" placeholder="请输入关键词，用逗号分隔" />
              </el-form-item>
              <el-form-item label="新闻角度">
                <el-input
                  v-model="newsForm.angle"
                  type="textarea"
                  :rows="2"
                  placeholder="请描述新闻报道的角度"
                />
              </el-form-item>
              <el-form-item label="相关背景">
                <el-input
                  v-model="newsForm.background"
                  type="textarea"
                  :rows="4"
                  placeholder="请提供相关背景信息"
                />
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="活动文案" name="activity">
          <div class="form-section">
            <el-form :model="activityForm" label-width="120px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="活动名称">
                    <el-input v-model="activityForm.name" placeholder="请输入活动名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="活动主题">
                    <el-input v-model="activityForm.theme" placeholder="请输入活动主题" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="活动时间">
                    <el-input v-model="activityForm.time" placeholder="如：2024年1月1日" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="活动地点">
                    <el-input v-model="activityForm.location" placeholder="请输入活动地点" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="活动内容">
                <el-input
                  v-model="activityForm.content"
                  type="textarea"
                  :rows="3"
                  placeholder="请描述活动的主要内容"
                />
              </el-form-item>
              <el-form-item label="亮点特色">
                <el-input
                  v-model="activityForm.highlights"
                  type="textarea"
                  :rows="3"
                  placeholder="请描述活动的亮点和特色"
                />
              </el-form-item>
              <el-form-item label="参与方式">
                <el-input
                  v-model="activityForm.participation"
                  type="textarea"
                  :rows="2"
                  placeholder="请描述如何参与活动"
                />
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <div class="action-bar">
      <el-button type="primary" @click="generateContent" :loading="isGenerating">
        <el-icon><Sparkles /></el-icon>
        {{ isGenerating ? "生成中..." : "生成内容" }}
      </el-button>
      <el-button @click="resetForm">重置</el-button>
      <el-button @click="copyContent" :disabled="!generatedContent">复制内容</el-button>
    </div>

    <div v-if="generatedContent" class="result-section">
      <div class="result-header">
        <h3>生成结果</h3>
        <span class="word-count">字数：{{ wordCount }} 字</span>
      </div>
      <div class="result-content">
        <pre class="content-text">{{ generatedContent }}</pre>
      </div>
      <div class="review-section">
        <el-divider content-position="left">人工审核</el-divider>
        <el-row :gutter="20">
          <el-col :span="16">
            <el-input
              v-model="reviewComment"
              type="textarea"
              :rows="3"
              placeholder="请输入审核意见（可选）"
            />
          </el-col>
          <el-col :span="8" class="review-actions">
            <el-button type="success" @click="submitApproval">
              <el-icon><Check /></el-icon>
              审核通过
            </el-button>
            <el-button type="warning" @click="rejectContent">
              <el-icon><X /></el-icon>
              退回修改
            </el-button>
          </el-col>
        </el-row>
      </div>
    </div>

    <div class="history-section">
      <el-divider content-position="left">生成历史</el-divider>
      <el-table :data="historyList" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="wordCount" label="字数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="生成时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="viewHistory(scope.row)">查看</el-button>
            <el-button size="small" @click="regenerate(scope.row)">重新生成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from "vue";
import { Sparkles, Check, X } from "@element-plus/icons-vue";

const activeTab = ref("exhibit");
const isGenerating = ref(false);
const generatedContent = ref("");
const reviewComment = ref("");

const exhibitForm = reactive({
  name: "",
  category: "",
  level: "国家级",
  region: "",
  history: "",
  craftsmanship: "",
  cultural_significance: "",
  inheritance_status: "",
});

const newsForm = reactive({
  topic: "",
  keywords: "",
  angle: "",
  background: "",
});

const activityForm = reactive({
  name: "",
  theme: "",
  time: "",
  location: "",
  content: "",
  highlights: "",
  participation: "",
});

const historyList = ref([
  {
    id: 1,
    type: "展品介绍",
    title: "梅山剪纸",
    wordCount: 680,
    status: "已发布",
    createTime: "2024-01-15 10:30",
    content: "生成的内容...",
  },
  {
    id: 2,
    type: "活动文案",
    title: "非遗文化节",
    wordCount: 450,
    status: "待审核",
    createTime: "2024-01-14 15:20",
    content: "生成的内容...",
  },
  {
    id: 3,
    type: "资讯文章",
    title: "非遗传承新趋势",
    wordCount: 820,
    status: "已通过",
    createTime: "2024-01-13 09:45",
    content: "生成的内容...",
  },
]);

const wordCount = computed(() => {
  return generatedContent.value.length;
});

const getStatusType = (status) => {
  const types = {
    "待审核": "warning",
    "已通过": "success",
    "已发布": "primary",
    "已退回": "danger",
  };
  return types[status] || "info";
};

const generateContent = async () => {
  isGenerating.value = true;
  generatedContent.value = "";

  let url = "";
  let data = {};

  try {
    switch (activeTab.value) {
      case "exhibit":
        url = "http://localhost:8000/api/generate/exhibit/enhanced";
        data = { ...exhibitForm };
        break;
      case "news":
        url = "http://localhost:8000/api/generate/news/enhanced";
        data = { ...newsForm };
        break;
      case "activity":
        url = "http://localhost:8000/api/generate/activity/enhanced";
        data = { ...activityForm };
        break;
      default:
        break;
    }

    const response = await fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    const result = await response.json();

    if (result.success) {
      generatedContent.value = result.content;
    } else {
      throw new Error(result.message || "生成失败");
    }
  } catch (error) {
    console.error("生成失败:", error);
    alert("生成失败，请稍后重试：" + error.message);
  } finally {
    isGenerating.value = false;
  }
};

const resetForm = () => {
  switch (activeTab.value) {
    case "exhibit":
      Object.keys(exhibitForm).forEach((key) => {
        exhibitForm[key] = key === "level" ? "国家级" : "";
      });
      break;
    case "news":
      Object.keys(newsForm).forEach((key) => {
        newsForm[key] = "";
      });
      break;
    case "activity":
      Object.keys(activityForm).forEach((key) => {
        activityForm[key] = "";
      });
      break;
    default:
      break;
  }
  generatedContent.value = "";
  reviewComment.value = "";
};

const copyContent = async () => {
  try {
    await navigator.clipboard.writeText(generatedContent.value);
    alert("内容已复制到剪贴板");
  } catch (error) {
    console.error("复制失败:", error);
    alert("复制失败，请手动复制");
  }
};

const submitApproval = () => {
  alert("审核通过，内容已提交发布！");
  reviewComment.value = "";
};

const rejectContent = () => {
  alert("已退回修改，请重新生成或编辑内容");
  reviewComment.value = "";
};

const viewHistory = (row) => {
  alert(`查看历史记录：${row.title}\n\n${row.content.substring(0, 100)}...`);
};

const regenerate = (row) => {
  alert(`正在重新生成：${row.title}`);
};
</script>

<style scoped>
.content-generate-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.page-header h2 {
  margin: 0 0 5px 0;
  font-size: 24px;
  color: #333;
}

.page-header p {
  margin: 0;
  color: #999;
}

.tabs-container {
  margin-bottom: 20px;
}

.form-section {
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
}

.action-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.result-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eee;
}

.result-header h3 {
  margin: 0;
  font-size: 18px;
}

.word-count {
  color: #667eea;
  font-size: 14px;
}

.result-content {
  background: #f8f9fa;
  border-radius: 6px;
  padding: 15px;
  max-height: 400px;
  overflow-y: auto;
}

.content-text {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: "Microsoft YaHei", sans-serif;
  line-height: 1.8;
  color: #333;
}

.review-section {
  margin-top: 20px;
}

.review-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.history-section {
  margin-top: 30px;
}

.el-table {
  margin-top: 10px;
}
</style>