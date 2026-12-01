<template>
  <div class="fastgpt-page">
    <el-card shadow="never" class="fastgpt-card">
      <template #header>
        <div class="page-header">
          <div>
            <div class="title">AI阅读助手</div>
            <div class="sub-title">用于图书问答、阅读建议、心理成长阅读辅助咨询</div>
          </div>

          <div class="actions">
            <el-button type="primary" plain @click="openFastGpt">
              新窗口打开
            </el-button>
            <el-button @click="reloadFrame">
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <div class="frame-wrap">
        <iframe
          :src="frameUrl"
          class="fastgpt-frame"
          frameborder="0"
        ></iframe>
      </div>

      <div class="tips">
        <el-alert
          title="如果页面空白或浏览器阻止嵌入，请点击右上角“新窗口打开”。"
          type="info"
          :closable="false"
          show-icon
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const FASTGPT_URL = import.meta.env.VITE_FASTGPT_URL || 'http://localhost:3000'
const frameUrl = ref(FASTGPT_URL)

const openFastGpt = () => {
  window.open(FASTGPT_URL, '_blank')
}

const reloadFrame = () => {
  frameUrl.value = ''
  setTimeout(() => {
    frameUrl.value = FASTGPT_URL
  }, 50)
}
</script>

<style scoped>
.fastgpt-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.fastgpt-card {
  border-radius: 12px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.sub-title {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.frame-wrap {
  width: 100%;
  height: calc(100vh - 210px);
  min-height: 700px;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
}

.fastgpt-frame {
  width: 100%;
  height: 100%;
  border: none;
  background: #fff;
}

.tips {
  margin-top: 16px;
}
</style>
