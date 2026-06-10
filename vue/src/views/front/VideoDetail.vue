<template>
  <div class="main-content" style="width: 60%">
    <!-- 返回按钮 -->
    <BackButton text="返回" />

    <div class="card" style="padding: 20px">
      <div
        style="
          text-align: center;
          font-size: 20px;
          font-weight: bold;
          margin-bottom: 10px;
        "
      >
        {{ data.video.title }}
      </div>
      <div style="text-align: center; color: #666; margin-bottom: 40px">
        浏览量：{{ data.video.playCount }}
        <span style="margin-left: 20px"
          >发布时间：{{ data.video.createTime }}</span
        >
      </div>
      <div style="text-align: center">
        <video style="width: 90%" controls :src="data.video.videoUrl"></video>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import BackButton from "@/components/BackButton.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  id: router.currentRoute.value.query.id,
  video: {},
});

request.get("/video/selectById/" + data.id).then((res) => {
  data.video = res.data;
});
</script>

<style>
</style>