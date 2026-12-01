<template>
  <div class="recommend-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span class="title">个性化推荐</span>

          <div class="toolbar">
            <el-select
              v-model="selectedStudentId"
              placeholder="请输入学号或姓名搜索学生"
              filterable
              remote
              reserve-keyword
              clearable
              style="width: 300px"
              :remote-method="handleStudentSearch"
              :disabled="isStudentRole"
              @change="handleStudentChange"
            >
              <el-option
                v-for="item in filteredStudentOptions"
                :key="item.id"
                :label="`${item.studentNo} - ${item.name}`"
                :value="item.id"
              />
            </el-select>

            <el-button type="primary" :disabled="!selectedStudentId" @click="handleGenerate">
              生成推荐
            </el-button>

            <el-button :disabled="!selectedStudentId" @click="handleLoadExisting">
              查看已有推荐
            </el-button>
          </div>
        </div>
      </template>

      <el-card v-if="summary" shadow="never" class="summary-card">
        <el-descriptions :column="4" border>
          <el-descriptions-item label="学生姓名">
            {{ summary.studentName || '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="年级">
            {{ summary.grade || '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="班级">
            {{ summary.className || '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="风险等级">
            <el-tag
              :type="
                summary.riskLevel === '高风险'
                  ? 'danger'
                  : summary.riskLevel === '中风险'
                  ? 'warning'
                  : summary.riskLevel === '低风险'
                  ? 'success'
                  : 'info'
              "
            >
              {{ summary.riskLevel || '正常' }}
            </el-tag>
          </el-descriptions-item>

          <el-descriptions-item label="阅读画像">
            {{ profileData?.profileName || '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="异常状态">
            <el-tag :type="profileData?.isAnomaly === 1 ? 'danger' : 'success'">
              {{ profileData?.isAnomaly === 1 ? '异常' : '正常' }}
            </el-tag>
          </el-descriptions-item>

          <el-descriptions-item label="异常分数">
            {{ formatScore(profileData?.anomalyScore) }}
          </el-descriptions-item>

          <el-descriptions-item label="聚类编号">
            {{ profileData?.clusterId ?? '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="偏好类别" :span="4">
            <div class="tag-wrap">
              <el-tag
                v-for="(item, index) in summary.preferredCategories"
                :key="index"
                type="primary"
                effect="plain"
              >
                {{ item }}
              </el-tag>
              <span v-if="!summary.preferredCategories || !summary.preferredCategories.length">
                暂无明显偏好
              </span>
            </div>
          </el-descriptions-item>

          <el-descriptions-item label="画像说明" :span="4">
            {{ profileData?.profileDesc || '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="summary-actions">
          <el-button
            v-if="!isStudentRole && summary && summary.riskLevel && summary.riskLevel !== '正常'"
            type="warning"
            plain
            @click="handleGoWarning"
          >
            查看预警详情
          </el-button>
        </div>
      </el-card>

      <el-empty
        v-if="selectedStudentId && !recommendList.length"
        description="暂无推荐结果，请点击“生成推荐”"
      />

      <div v-if="interventionList.length">
        <div class="section-title danger">干预推荐</div>
        <el-row :gutter="16">
          <el-col :span="8" v-for="item in interventionList" :key="`intervention-${item.bookId}`">
            <el-card shadow="hover" class="book-card">
              <div class="book-card-body">
                <el-image
                  :src="getImageUrl(item.coverUrl)"
                  fit="cover"
                  class="book-cover"
                />

                <div class="book-info">
                  <div class="book-title">{{ item.bookName }}</div>

                  <div class="book-meta">
                    <el-tag type="danger" effect="plain">{{ item.recType }}</el-tag>
                    <el-tag type="success" effect="plain">{{ item.category }}</el-tag>
                  </div>

                  <div class="book-publisher">
                    {{ item.author || '-' }} / {{ item.publisher || '-' }}
                  </div>

                  <div class="book-score">
                    <span>推荐匹配度</span>
                    <el-progress :percentage="item.score || 0" :stroke-width="10" status="exception" />
                  </div>

                  <div class="book-reason">
                    <strong>推荐理由：</strong>{{ item.recReason || '-' }}
                  </div>

                  <div class="tag-wrap" v-if="splitKeywords(item.keywords).length">
                    <el-tag
                      v-for="(tag, index) in splitKeywords(item.keywords)"
                      :key="index"
                      size="small"
                      type="danger"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-if="preferenceList.length">
        <div class="section-title primary">偏好推荐</div>
        <el-row :gutter="16">
          <el-col :span="8" v-for="item in preferenceList" :key="`preference-${item.bookId}`">
            <el-card shadow="hover" class="book-card">
              <div class="book-card-body">
                <el-image
                  :src="getImageUrl(item.coverUrl)"
                  fit="cover"
                  class="book-cover"
                />

                <div class="book-info">
                  <div class="book-title">{{ item.bookName }}</div>

                  <div class="book-meta">
                    <el-tag type="primary" effect="plain">{{ item.recType }}</el-tag>
                    <el-tag type="success" effect="plain">{{ item.category }}</el-tag>
                  </div>

                  <div class="book-publisher">
                    {{ item.author || '-' }} / {{ item.publisher || '-' }}
                  </div>

                  <div class="book-score">
                    <span>推荐匹配度</span>
                    <el-progress :percentage="item.score || 0" :stroke-width="10" />
                  </div>

                  <div class="book-reason">
                    <strong>推荐理由：</strong>{{ item.recReason || '-' }}
                  </div>

                  <div class="tag-wrap" v-if="splitKeywords(item.keywords).length">
                    <el-tag
                      v-for="(tag, index) in splitKeywords(item.keywords)"
                      :key="index"
                      size="small"
                      type="primary"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-if="hotList.length">
        <div class="section-title success">热门补充推荐</div>
        <el-row :gutter="16">
          <el-col :span="8" v-for="item in hotList" :key="`hot-${item.bookId}`">
            <el-card shadow="hover" class="book-card">
              <div class="book-card-body">
                <el-image
                  :src="getImageUrl(item.coverUrl)"
                  fit="cover"
                  class="book-cover"
                />

                <div class="book-info">
                  <div class="book-title">{{ item.bookName }}</div>

                  <div class="book-meta">
                    <el-tag type="success" effect="plain">{{ item.recType }}</el-tag>
                    <el-tag type="info" effect="plain">{{ item.category }}</el-tag>
                  </div>

                  <div class="book-publisher">
                    {{ item.author || '-' }} / {{ item.publisher || '-' }}
                  </div>

                  <div class="book-score">
                    <span>推荐匹配度</span>
                    <el-progress :percentage="item.score || 0" :stroke-width="10" status="success" />
                  </div>

                  <div class="book-reason">
                    <strong>推荐理由：</strong>{{ item.recReason || '-' }}
                  </div>

                  <div class="tag-wrap" v-if="splitKeywords(item.keywords).length">
                    <el-tag
                      v-for="(tag, index) in splitKeywords(item.keywords)"
                      :key="index"
                      size="small"
                      type="success"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyStudent, getStudentList } from '../../api/student'
import { getUserRole } from '@/utils/auth'
import {
  getRecommendSummary,
  getRecommendList,
  generateRecommend
} from '../../api/recommend'
import { getProfileByStudentId } from '../../api/profile'
import defaultBookCover from '@/assets/default-book.png'

const route = useRoute()
const router = useRouter()

const selectedStudentId = ref(null)
const studentOptions = ref([])
const filteredStudentOptions = ref([])
const summary = ref(null)
const recommendList = ref([])
const profileData = ref(null)
const isStudentRole = computed(() => getUserRole() === 'student')

const interventionList = computed(() =>
  recommendList.value.filter(item => item.recType === '干预推荐')
)

const preferenceList = computed(() =>
  recommendList.value.filter(item => item.recType === '偏好推荐')
)

const hotList = computed(() =>
  recommendList.value.filter(item => item.recType === '热门推荐')
)

const getImageUrl = (url) => {
  if (!url) return defaultBookCover
  if (url.startsWith('http')) return url
  return `${import.meta.env.VITE_APP_BASE_API}${url}`
}

const formatScore = (value) => {
  if (value === null || value === undefined || value === '') return '-'
  const num = Number(value)
  if (Number.isNaN(num)) return '-'
  return num.toFixed(2)
}

const loadStudents = async () => {
  if (isStudentRole.value) {
    const res = await getMyStudent()
    const student = res.data || null
    studentOptions.value = student ? [student] : []
    filteredStudentOptions.value = [...studentOptions.value]
    selectedStudentId.value = student?.id || null
    return
  }

  const res = await getStudentList()
  studentOptions.value = res.data || []
  filteredStudentOptions.value = [...studentOptions.value]
}

const handleStudentSearch = (keyword) => {
  const text = (keyword || '').trim().toLowerCase()

  if (!text) {
    filteredStudentOptions.value = [...studentOptions.value]
    return
  }

  filteredStudentOptions.value = studentOptions.value.filter(item => {
    const studentNo = String(item.studentNo || '').toLowerCase()
    const name = String(item.name || '').toLowerCase()
    return studentNo.includes(text) || name.includes(text)
  })
}

const loadProfile = async (studentId) => {
  try {
    const res = await getProfileByStudentId(studentId)
    profileData.value = res.data || null
  } catch {
    profileData.value = null
  }
}

const loadStudentRecommend = async (studentId) => {
  if (!studentId) return

  selectedStudentId.value = Number(studentId)

  const [summaryRes, listRes] = await Promise.all([
    getRecommendSummary(selectedStudentId.value),
    getRecommendList(selectedStudentId.value)
  ])

  summary.value = summaryRes.data || null
  recommendList.value = listRes.data || []

  await loadProfile(selectedStudentId.value)
}

const handleStudentChange = async (value) => {
  summary.value = null
  recommendList.value = []
  profileData.value = null

  if (!value) return

  await loadStudentRecommend(value)
}

const handleGenerate = async () => {
  if (!selectedStudentId.value) {
    ElMessage.warning('请先选择学生')
    return
  }

  const [summaryRes, listRes] = await Promise.all([
    getRecommendSummary(selectedStudentId.value),
    generateRecommend(selectedStudentId.value)
  ])

  summary.value = summaryRes.data || null
  recommendList.value = listRes.data || []

  await loadProfile(selectedStudentId.value)

  ElMessage.success('推荐生成成功')
}

const handleLoadExisting = async () => {
  if (!selectedStudentId.value) {
    ElMessage.warning('请先选择学生')
    return
  }

  await loadStudentRecommend(selectedStudentId.value)
}

const handleGoWarning = () => {
  if (!selectedStudentId.value) return

  router.push({
    path: '/warning',
    query: {
      studentId: selectedStudentId.value,
      from: 'recommend'
    }
  })
}

const splitKeywords = (keywords) => {
  if (!keywords) return []
  return keywords.split(',').map(item => item.trim()).filter(Boolean)
}

onMounted(async () => {
  await loadStudents()

  const studentId = isStudentRole.value ? selectedStudentId.value : route.query.studentId
  if (studentId) {
    await loadStudentRecommend(studentId)
  }
})
</script>

<style scoped>
.recommend-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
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

.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.summary-card {
  margin-bottom: 16px;
}

.summary-actions {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

.section-title {
  margin: 18px 0 14px;
  font-size: 17px;
  font-weight: 700;
}

.section-title.primary {
  color: #2f54eb;
}

.section-title.danger {
  color: #f56c6c;
}

.section-title.success {
  color: #33c26f;
}

.book-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.book-card-body {
  display: flex;
  gap: 16px;
}

.book-cover {
  width: 90px;
  height: 120px;
  border-radius: 8px;
  flex-shrink: 0;
}

.book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.book-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.book-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.book-publisher {
  color: #909399;
  font-size: 14px;
}

.book-score {
  margin-top: 6px;
}

.book-reason {
  color: #606266;
  line-height: 1.6;
}

.tag-wrap {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
