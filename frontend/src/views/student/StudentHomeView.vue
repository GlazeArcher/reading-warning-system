<template>
  <div class="student-home">
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div>
          <div class="welcome-title">
            你好，{{ studentInfo.name || currentUserName }}
          </div>
          <div class="welcome-desc">
            这里是你的个人阅读画像、阅读建议和图书推荐中心。
          </div>

          <div class="student-meta">
            <el-tag type="primary" effect="plain">
              {{ studentInfo.studentNo || '学生账号' }}
            </el-tag>
            <el-tag type="success" effect="plain">
              {{ studentInfo.grade || '年级未设置' }}
            </el-tag>
            <el-tag type="warning" effect="plain">
              {{ studentInfo.className || '班级未设置' }}
            </el-tag>
          </div>
        </div>

        <div class="welcome-right">
          <el-button type="primary" @click="loadPageData">
            刷新数据
          </el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-icon blue">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ profileInfo.profileName || '暂无画像' }}</div>
            <div class="stat-label">阅读画像类型</div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-icon green">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatScore(profileInfo.anomalyScore) }}</div>
            <div class="stat-label">异常评分</div>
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
            <div class="stat-label">阅读提醒状态</div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-icon purple">
            <el-icon><Star /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ recommendList.length }}</div>
            <div class="stat-label">推荐图书数量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :md="14">
        <el-card class="panel-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的阅读画像</span>
              <el-tag :type="profileTagType" effect="plain">
                {{ riskText }}
              </el-tag>
            </div>
          </template>

          <el-skeleton v-if="loading" :rows="5" animated />

          <el-empty
            v-else-if="!studentInfo.id"
            description="暂未匹配到学生信息，请确认学生账号是否使用学号登录"
          />

          <div v-else class="profile-section">
            <div class="profile-title">
              {{ profileInfo.profileName || '暂无画像数据' }}
            </div>

            <div class="profile-desc">
              {{ profileInfo.profileDesc || defaultProfileDesc }}
            </div>

            <el-descriptions :column="2" border class="profile-desc-table">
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
                {{ profileInfo.profileName || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="异常评分">
                {{ formatScore(profileInfo.anomalyScore) }}
              </el-descriptions-item>
            </el-descriptions>

            <div class="suggest-box">
              <div class="suggest-title">系统阅读建议</div>
              <div class="suggest-content">
                {{ readingSuggestion }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="10">
        <el-card class="panel-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的阅读偏好</span>
            </div>
          </template>

          <el-empty
            v-if="preferredCategories.length === 0"
            description="暂无阅读偏好数据"
          />

          <div v-else class="category-list">
            <div
              v-for="item in preferredCategories"
              :key="item"
              class="category-item"
            >
              <span>{{ item }}</span>
              <el-tag size="small" effect="plain">偏好类别</el-tag>
            </div>
          </div>
        </el-card>

        <el-card class="panel-card mt-16" shadow="never">
          <template #header>
            <div class="card-header">
              <span>功能入口</span>
            </div>
          </template>

          <div class="quick-actions">
            <el-button type="primary" plain @click="goRecommend">
              查看推荐图书
            </el-button>
            <el-button type="success" plain @click="goProfile">
              查看阅读画像
            </el-button>
            <el-button type="warning" plain @click="goAiAssistant">
              AI阅读助手
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="panel-card mt-16" shadow="never">
      <template #header>
        <div class="card-header">
          <span>个性化推荐图书</span>
          <el-button type="primary" text @click="goRecommend">
            查看更多
          </el-button>
        </div>
      </template>

      <el-empty
        v-if="!loading && recommendList.length === 0"
        description="暂无推荐图书，请先让管理员或教师生成推荐结果"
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
              {{ book.author || '未知作者' }} · {{ book.category || '未分类' }}
            </div>

            <div class="book-reason">
              {{ book.recReason || '根据你的阅读偏好进行推荐' }}
            </div>

            <div class="book-footer">
              <el-tag size="small" type="success" effect="plain">
                {{ book.recType || '个性化推荐' }}
              </el-tag>
              <span class="book-score">
                匹配度 {{ book.score || 0 }}
              </span>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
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
  Warning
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

const currentUserName = computed(() => {
  return currentUser.realName || currentUser.username || '同学'
})

const preferredCategories = computed(() => {
  if (Array.isArray(recommendSummary.preferredCategories)) {
    return recommendSummary.preferredCategories
  }
  return []
})

const riskText = computed(() => {
  if (recommendSummary.riskLevel) {
    return recommendSummary.riskLevel
  }

  if (profileInfo.isAnomaly === 1) {
    return '需要关注'
  }

  if (profileInfo.anomalyScore !== null && Number(profileInfo.anomalyScore) >= 0.7) {
    return '需要关注'
  }

  if (profileInfo.anomalyScore !== null && Number(profileInfo.anomalyScore) >= 0.4) {
    return '轻度提醒'
  }

  return '状态良好'
})

const profileTagType = computed(() => {
  if (riskText.value.includes('关注') || riskText.value.includes('高')) {
    return 'danger'
  }

  if (riskText.value.includes('提醒') || riskText.value.includes('中')) {
    return 'warning'
  }

  return 'success'
})

const defaultProfileDesc = computed(() => {
  return '系统暂未生成详细画像描述。后续可通过 Python 数据分析服务生成阅读聚类画像、异常评分和阅读建议。'
})

const readingSuggestion = computed(() => {
  if (profileInfo.isAnomaly === 1 || Number(profileInfo.anomalyScore || 0) >= 0.7) {
    return '近期阅读活跃度或借阅结构存在异常，建议保持稳定阅读频率，并适当增加专业类、兴趣类图书的阅读。'
  }

  if (Number(profileInfo.anomalyScore || 0) >= 0.4) {
    return '你的阅读情况整体正常，但仍有提升空间。建议每周保持固定阅读时间，形成持续阅读习惯。'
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

  return Number(score).toFixed(2)
}

const getCoverUrl = (url) => {
  if (!url) {
    return ''
  }

  if (url.startsWith('http')) {
    return url
  }

  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return `${baseURL}${url}`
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
    // 获取当前用户失败时，继续使用本地缓存用户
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
    // 没有画像时不弹错误，页面会显示默认提示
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
    // 没有推荐摘要时继续加载列表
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

const goProfile = () => {
  router.push('/my-profile')
}

const goAiAssistant = () => {
  router.push('/fastgpt')
}

onMounted(() => {
  loadPageData()
})
</script>

<style scoped>
.student-home {
  min-height: 100%;
}

.welcome-card {
  border: none;
  border-radius: 16px;
  margin-bottom: 16px;
}

.welcome-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.welcome-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
}

.welcome-desc {
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

.student-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.welcome-right {
  flex-shrink: 0;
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

.profile-section {
  color: #303133;
}

.profile-title {
  font-size: 22px;
  font-weight: 700;
  color: #2f54eb;
  margin-bottom: 10px;
}

.profile-desc {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
  background: #f7f9ff;
  border-radius: 12px;
  padding: 14px 16px;
  margin-bottom: 16px;
}

.profile-desc-table {
  margin-top: 12px;
}

.suggest-box {
  margin-top: 16px;
  padding: 14px 16px;
  background: #f6ffed;
  border: 1px solid #d9f7be;
  border-radius: 12px;
}

.suggest-title {
  font-size: 15px;
  font-weight: 700;
  color: #389e0d;
  margin-bottom: 8px;
}

.suggest-content {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f7f9ff;
  border-radius: 10px;
  padding: 12px 14px;
  color: #303133;
  font-weight: 600;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-actions .el-button {
  width: 100%;
  margin-left: 0;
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
  .welcome-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .welcome-right {
    width: 100%;
  }

  .welcome-right .el-button {
    width: 100%;
  }
}
</style>
