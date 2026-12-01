<template>
  <div class="student-profile-page">
    <el-card class="top-card" shadow="never">
      <div class="top-content">
        <div>
          <div class="page-title">我的阅读画像</div>
          <div class="page-desc">
            根据借阅记录、阅读类别、异常评分和推荐结果生成个人阅读画像。
          </div>
        </div>

        <el-button type="primary" :icon="Refresh" @click="loadPageData">
          刷新画像
        </el-button>
      </div>
    </el-card>

    <el-skeleton v-if="loading" :rows="8" animated />

    <el-empty
      v-else-if="!studentInfo.id"
      description="暂未匹配到学生信息，请确认学生账号是否使用学号登录"
    />

    <template v-else>
      <el-row :gutter="16" class="stat-row">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon blue">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ studentInfo.name || '-' }}</div>
              <div class="stat-label">学生姓名</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon green">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ profileInfo.profileName || '暂无画像' }}</div>
              <div class="stat-label">画像类型</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon orange">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ riskText }}</div>
              <div class="stat-label">阅读状态</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon purple">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ preferredCategories.length }}</div>
              <div class="stat-label">偏好类别数</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :xs="24" :md="14">
          <el-card class="panel-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>画像详情</span>
                <el-tag :type="riskTagType" effect="plain">
                  {{ riskText }}
                </el-tag>
              </div>
            </template>

            <el-descriptions :column="2" border>
              <el-descriptions-item label="姓名">
                {{ studentInfo.name || '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="学号">
                {{ studentInfo.studentNo || '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="年级">
                {{ studentInfo.grade || '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="班级">
                {{ studentInfo.className || '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="画像类别">
                {{ profileInfo.profileName || '暂无画像' }}
              </el-descriptions-item>

              <el-descriptions-item label="聚类编号">
                {{ profileInfo.clusterId ?? '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="异常评分">
                {{ formatScore(profileInfo.anomalyScore) }}
              </el-descriptions-item>

              <el-descriptions-item label="异常状态">
                <el-tag :type="profileInfo.isAnomaly === 1 ? 'danger' : 'success'">
                  {{ profileInfo.isAnomaly === 1 ? '需要关注' : '正常' }}
                </el-tag>
              </el-descriptions-item>

              <el-descriptions-item label="阅读偏好" :span="2">
                <div class="tag-wrap" v-if="preferredCategories.length">
                  <el-tag
                    v-for="item in preferredCategories"
                    :key="item"
                    type="primary"
                    effect="plain"
                  >
                    {{ item }}
                  </el-tag>
                </div>

                <span v-else>暂无明显阅读偏好</span>
              </el-descriptions-item>

              <el-descriptions-item label="画像说明" :span="2">
                {{ profileInfo.profileDesc || defaultProfileDesc }}
              </el-descriptions-item>
            </el-descriptions>

            <div class="score-section">
              <div class="score-title">异常评分可视化</div>

              <el-progress
                :percentage="anomalyPercent"
                :status="progressStatus"
                :stroke-width="14"
              />

              <div class="score-tip">
                评分越高表示近期阅读行为越需要关注。该分数可由 Python 数据分析服务根据借阅频率、逾期情况、阅读类别变化等特征生成。
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="10">
          <el-card class="panel-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>系统阅读建议</span>
              </div>
            </template>

            <div class="suggest-box" :class="suggestClass">
              <div class="suggest-main">
                {{ readingSuggestion }}
              </div>
            </div>

            <div class="action-list">
              <el-button type="primary" plain @click="goRecommend">
                查看推荐图书
              </el-button>

              <el-button type="success" plain @click="goStudentHome">
                返回学生首页
              </el-button>

              <el-button type="warning" plain @click="goAiAssistant">
                咨询 AI 阅读助手
              </el-button>
            </div>
          </el-card>

          <el-card class="panel-card mt-16" shadow="never">
            <template #header>
              <div class="card-header">
                <span>阅读偏好标签</span>
              </div>
            </template>

            <el-empty
              v-if="preferredCategories.length === 0"
              description="暂无偏好类别"
            />

            <div v-else class="preference-list">
              <div
                v-for="item in preferredCategories"
                :key="item"
                class="preference-item"
              >
                <div class="preference-name">{{ item }}</div>
                <el-tag size="small" type="success" effect="plain">
                  推荐依据
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card class="panel-card mt-16" shadow="never">
        <template #header>
          <div class="card-header">
            <span>推荐图书概览</span>
            <el-button type="primary" text @click="goRecommend">
              查看全部推荐
            </el-button>
          </div>
        </template>

        <el-empty
          v-if="recommendList.length === 0"
          description="暂无推荐图书，请先由管理员或教师生成推荐结果"
        />

        <el-row v-else :gutter="16">
          <el-col
            v-for="book in recommendList.slice(0, 4)"
            :key="`${book.bookId}-${book.bookName}`"
            :xs="24"
            :sm="12"
            :md="6"
          >
            <div class="book-card">
              <div class="book-cover">
                <img
                  v-if="book.coverUrl"
                  :src="getCoverUrl(book.coverUrl)"
                  alt="图书封面"
                />
                <el-icon v-else>
                  <Reading />
                </el-icon>
              </div>

              <div class="book-name">
                {{ book.bookName || '未命名图书' }}
              </div>

              <div class="book-meta">
                {{ book.author || '未知作者' }} / {{ book.category || '未分类' }}
              </div>

              <div class="book-reason">
                {{ book.recReason || '根据你的阅读偏好进行推荐' }}
              </div>

              <div class="book-footer">
                <el-tag size="small" type="primary" effect="plain">
                  {{ book.recType || '个性化推荐' }}
                </el-tag>
                <span class="book-score">
                  {{ book.score || 0 }}分
                </span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User,
  Reading,
  Star,
  DataAnalysis,
  Warning,
  Refresh
} from '@element-plus/icons-vue'

import { getUser } from '@/utils/auth'
import { getCurrentUser } from '@/api/user'
import { getMyStudent } from '@/api/student'
import { getProfileByStudentId } from '@/api/profile'
import { getRecommendSummary, getRecommendList } from '@/api/recommend'

const router = useRouter()
const loading = ref(false)

const currentUser = reactive({
  id: '',
  username: '',
  realName: '',
  role: ''
})

const studentInfo = reactive({
  id: '',
  studentNo: '',
  name: '',
  grade: '',
  className: ''
})

const profileInfo = reactive({
  studentId: '',
  studentName: '',
  grade: '',
  className: '',
  clusterId: '',
  profileName: '',
  profileDesc: '',
  anomalyScore: null,
  isAnomaly: 0
})

const recommendSummary = reactive({
  studentId: '',
  studentName: '',
  grade: '',
  className: '',
  riskLevel: '',
  preferredCategories: []
})

const recommendList = ref([])

const preferredCategories = computed(() => {
  if (Array.isArray(recommendSummary.preferredCategories)) {
    return recommendSummary.preferredCategories
  }

  return []
})

const anomalyPercent = computed(() => {
  const score = Number(profileInfo.anomalyScore)

  if (Number.isNaN(score)) {
    return 0
  }

  if (score <= 1) {
    return Math.round(score * 100)
  }

  return Math.min(100, Math.round(score))
})

const riskText = computed(() => {
  if (recommendSummary.riskLevel) {
    return recommendSummary.riskLevel
  }

  if (profileInfo.isAnomaly === 1) {
    return '需要关注'
  }

  if (anomalyPercent.value >= 70) {
    return '高风险'
  }

  if (anomalyPercent.value >= 40) {
    return '中风险'
  }

  if (anomalyPercent.value > 0) {
    return '低风险'
  }

  return '正常'
})

const riskTagType = computed(() => {
  if (riskText.value.includes('高') || riskText.value.includes('关注')) {
    return 'danger'
  }

  if (riskText.value.includes('中')) {
    return 'warning'
  }

  if (riskText.value.includes('低')) {
    return 'success'
  }

  return 'info'
})

const progressStatus = computed(() => {
  if (anomalyPercent.value >= 70) {
    return 'exception'
  }

  if (anomalyPercent.value >= 40) {
    return 'warning'
  }

  return 'success'
})

const suggestClass = computed(() => {
  if (riskTagType.value === 'danger') {
    return 'danger'
  }

  if (riskTagType.value === 'warning') {
    return 'warning'
  }

  return 'success'
})

const defaultProfileDesc = computed(() => {
  return '系统暂未生成详细画像说明。后续可通过 Python 数据分析服务生成阅读聚类画像、异常评分和阅读建议。'
})

const readingSuggestion = computed(() => {
  if (riskTagType.value === 'danger') {
    return '你的近期阅读行为需要关注，建议保持稳定阅读频率，减少逾期情况，并适当增加专业类与兴趣类图书阅读。'
  }

  if (riskTagType.value === 'warning') {
    return '你的阅读状态整体可控，但仍有提升空间。建议每周保持固定阅读时间，逐步形成稳定的阅读习惯。'
  }

  if (preferredCategories.value.length > 0) {
    return `你的阅读状态较好，可以继续围绕 ${preferredCategories.value.join('、')} 等方向拓展阅读。`
  }

  return '你的阅读状态整体良好，建议继续保持稳定阅读习惯，并尝试拓展不同类别的图书。'
})

const formatScore = (score) => {
  if (score === null || score === undefined || score === '') {
    return '-'
  }

  const num = Number(score)

  if (Number.isNaN(num)) {
    return '-'
  }

  return num.toFixed(2)
}

const getCoverUrl = (url) => {
  if (!url) {
    return ''
  }

  if (url.startsWith('http')) {
    return url
  }

  return `${import.meta.env.VITE_APP_BASE_API}${url}`
}

const resetStudentInfo = () => {
  studentInfo.id = ''
  studentInfo.studentNo = ''
  studentInfo.name = ''
  studentInfo.grade = ''
  studentInfo.className = ''
}

const resetProfileInfo = () => {
  profileInfo.studentId = ''
  profileInfo.studentName = ''
  profileInfo.grade = ''
  profileInfo.className = ''
  profileInfo.clusterId = ''
  profileInfo.profileName = ''
  profileInfo.profileDesc = ''
  profileInfo.anomalyScore = null
  profileInfo.isAnomaly = 0
}

const resetRecommendSummary = () => {
  recommendSummary.studentId = ''
  recommendSummary.studentName = ''
  recommendSummary.grade = ''
  recommendSummary.className = ''
  recommendSummary.riskLevel = ''
  recommendSummary.preferredCategories = []
}

const loadCurrentUser = async () => {
  const localUser = getUser() || {}

  currentUser.id = localUser.id || ''
  currentUser.username = localUser.username || ''
  currentUser.realName = localUser.realName || localUser.name || ''
  currentUser.role = localUser.role || ''

  try {
    const res = await getCurrentUser()
    const data = res.data || {}

    currentUser.id = data.id || currentUser.id
    currentUser.username = data.username || currentUser.username
    currentUser.realName = data.realName || data.name || currentUser.realName
    currentUser.role = data.role || currentUser.role
  } catch {
    // 获取当前登录用户失败时，继续使用 localStorage 中的用户信息
  }
}

const findCurrentStudent = async () => {
  resetStudentInfo()

  const res = await getMyStudent()
  const student = res.data || null

  if (!student) {
    return
  }

  studentInfo.id = student.id || ''
  studentInfo.studentNo = student.studentNo || ''
  studentInfo.name = student.name || ''
  studentInfo.grade = student.grade || ''
  studentInfo.className = student.className || ''
}

const loadProfile = async () => {
  resetProfileInfo()

  if (!studentInfo.id) {
    return
  }

  try {
    const res = await getProfileByStudentId(studentInfo.id)
    const data = res.data || {}

    profileInfo.studentId = data.studentId || ''
    profileInfo.studentName = data.studentName || ''
    profileInfo.grade = data.grade || ''
    profileInfo.className = data.className || ''
    profileInfo.clusterId = data.clusterId ?? ''
    profileInfo.profileName = data.profileName || ''
    profileInfo.profileDesc = data.profileDesc || ''
    profileInfo.anomalyScore = data.anomalyScore ?? null
    profileInfo.isAnomaly = data.isAnomaly || 0
  } catch {
    // 没有画像数据时不打断页面
  }
}

const loadRecommend = async () => {
  resetRecommendSummary()
  recommendList.value = []

  if (!studentInfo.id) {
    return
  }

  try {
    const summaryRes = await getRecommendSummary(studentInfo.id)
    const summary = summaryRes.data || {}

    recommendSummary.studentId = summary.studentId || ''
    recommendSummary.studentName = summary.studentName || ''
    recommendSummary.grade = summary.grade || ''
    recommendSummary.className = summary.className || ''
    recommendSummary.riskLevel = summary.riskLevel || ''
    recommendSummary.preferredCategories = Array.isArray(summary.preferredCategories)
      ? summary.preferredCategories
      : []
  } catch {
    // 没有推荐摘要时不打断页面
  }

  try {
    const listRes = await getRecommendList(studentInfo.id)
    recommendList.value = Array.isArray(listRes.data) ? listRes.data : []
  } catch {
    recommendList.value = []
  }
}

const loadPageData = async () => {
  loading.value = true

  try {
    await loadCurrentUser()
    await findCurrentStudent()

    if (!studentInfo.id) {
      ElMessage.warning('当前账号尚未绑定学生档案，请联系管理员处理')
      return
    }

    await Promise.all([
      loadProfile(),
      loadRecommend()
    ])
  } finally {
    loading.value = false
  }
}

const goRecommend = () => {
  router.push('/recommend')
}

const goStudentHome = () => {
  router.push('/student-home')
}

const goAiAssistant = () => {
  router.push('/fastgpt')
}

onMounted(() => {
  loadPageData()
})
</script>

<style scoped>
.student-profile-page {
  min-height: 100%;
}

.top-card {
  border: none;
  border-radius: 16px;
  margin-bottom: 16px;
}

.top-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
}

.page-desc {
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border: none;
  border-radius: 16px;
  margin-bottom: 16px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 14px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-icon.blue {
  background: #eef4ff;
  color: #2f54eb;
}

.stat-icon.green {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-icon.orange {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-icon.purple {
  background: #f5f0ff;
  color: #722ed1;
}

.stat-info {
  min-width: 0;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-label {
  margin-top: 4px;
  font-size: 13px;
  color: #909399;
}

.panel-card {
  border: none;
  border-radius: 16px;
}

.mt-16 {
  margin-top: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.score-section {
  margin-top: 20px;
  padding: 16px;
  border-radius: 12px;
  background: #f7f9ff;
}

.score-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 12px;
}

.score-tip {
  margin-top: 10px;
  font-size: 13px;
  color: #909399;
  line-height: 1.7;
}

.suggest-box {
  padding: 16px;
  border-radius: 12px;
  line-height: 1.8;
}

.suggest-box.success {
  background: #f6ffed;
  border: 1px solid #d9f7be;
  color: #389e0d;
}

.suggest-box.warning {
  background: #fffbe6;
  border: 1px solid #ffe58f;
  color: #d48806;
}

.suggest-box.danger {
  background: #fff2f0;
  border: 1px solid #ffccc7;
  color: #cf1322;
}

.suggest-main {
  font-size: 14px;
}

.action-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 16px;
}

.action-list .el-button {
  width: 100%;
  margin-left: 0;
}

.preference-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preference-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f7f9ff;
  border-radius: 10px;
  padding: 12px 14px;
}

.preference-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.book-card {
  background: #fff;
  border: 1px solid #eef1f6;
  border-radius: 14px;
  padding: 14px;
  min-height: 260px;
  margin-bottom: 16px;
  transition: all 0.2s ease;
}

.book-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(31, 45, 61, 0.08);
}

.book-cover {
  width: 100%;
  height: 110px;
  border-radius: 12px;
  background: #f5f7fb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2f54eb;
  font-size: 38px;
  overflow: hidden;
  margin-bottom: 12px;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-name {
  font-size: 15px;
  font-weight: 700;
  color: #303133;
  line-height: 1.5;
  min-height: 44px;
}

.book-meta {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.book-reason {
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  height: 42px;
  overflow: hidden;
}

.book-footer {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.book-score {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .top-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .top-content .el-button {
    width: 100%;
  }
}
</style>
