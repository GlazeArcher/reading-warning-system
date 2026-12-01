<template>
  <div class="warning-page">
    <el-row :gutter="16" class="top-cards">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon red">
              <el-icon><Warning /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.highRiskCount }}</div>
              <div class="stat-label">高风险人数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon orange">
              <el-icon><Bell /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.midRiskCount }}</div>
              <div class="stat-label">中风险人数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.lowRiskCount }}</div>
              <div class="stat-label">低风险人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-alert
      title="预警结果仅基于阅读行为进行辅助筛查，不构成心理诊断；涉及学生时应由教师结合访谈和规范量表复核。"
      type="warning"
      :closable="false"
      show-icon
    />

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="page-header">
          <span class="title">预警中心</span>

          <div class="toolbar">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索学生姓名"
              clearable
              style="width: 180px"
              @keyup.enter="handleSearch"
            />

            <el-select
              v-model="queryParams.grade"
              placeholder="全部年级"
              clearable
              style="width: 140px"
            >
              <el-option
                v-for="item in gradeOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>

            <el-select
              v-model="queryParams.className"
              placeholder="全部班级"
              clearable
              style="width: 140px"
            >
              <el-option
                v-for="item in classOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>

            <el-select
              v-model="queryParams.riskLevel"
              placeholder="风险等级"
              clearable
              style="width: 140px"
            >
              <el-option label="高风险" value="高风险" />
              <el-option label="中风险" value="中风险" />
              <el-option label="低风险" value="低风险" />
            </el-select>

            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>

            <el-button type="primary" plain @click="handleExportWarnings">
              导出预警
            </el-button>

            <el-button
              type="warning"
              :loading="pipelineRunning"
              @click="handleRunPipeline"
            >
              运行智能分析
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="grade" label="年级" min-width="100" />
        <el-table-column prop="className" label="班级" min-width="100" />

        <el-table-column prop="profileName" label="阅读画像" min-width="150">
          <template #default="scope">
            {{ safeText(scope.row.profileName) }}
          </template>
        </el-table-column>

        <el-table-column label="异常状态" min-width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isAnomaly === 1 ? 'danger' : 'success'">
              {{ scope.row.isAnomaly === 1 ? '异常' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="anomalyScore" label="异常分数" min-width="110">
          <template #default="scope">
            {{ formatScore(scope.row.anomalyScore) }}
          </template>
        </el-table-column>

        <el-table-column prop="riskLevel" label="风险等级" min-width="100">
          <template #default="scope">
            <el-tag
              :type="
                scope.row.riskLevel === '高风险'
                  ? 'danger'
                  : scope.row.riskLevel === '中风险'
                  ? 'warning'
                  : 'success'
              "
            >
              {{ scope.row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="warningScore" label="预警分数" min-width="100" />
        <el-table-column prop="warningReason" label="预警原因" min-width="300" show-overflow-tooltip />

        <el-table-column prop="updateTime" label="更新时间" min-width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.updateTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">查看详情</el-button>
            <el-button link type="success" @click="handleGoRecommend(scope.row)">查看推荐</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-box">
        <span>共 {{ total }} 条记录</span>
        <el-pagination
          background
          layout="sizes, prev, pager, next"
          :total="total"
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="预警详情" width="1180px">
      <div v-if="detailData" class="detail-layout">
        <div class="detail-left">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="学生姓名">
              {{ safeText(detailData.studentName) }}
            </el-descriptions-item>

            <el-descriptions-item label="年级">
              {{ safeText(detailData.grade) }}
            </el-descriptions-item>

            <el-descriptions-item label="班级">
              {{ safeText(detailData.className) }}
            </el-descriptions-item>

            <el-descriptions-item label="阅读画像">
              {{ safeText(detailData.profileName) }}
            </el-descriptions-item>

            <el-descriptions-item label="异常状态">
              <el-tag :type="detailData.isAnomaly === 1 ? 'danger' : 'success'">
                {{ detailData.isAnomaly === 1 ? '异常' : '正常' }}
              </el-tag>
            </el-descriptions-item>

            <el-descriptions-item label="异常分数">
              {{ formatScore(detailData.anomalyScore) }}
            </el-descriptions-item>

            <el-descriptions-item label="画像说明">
              {{ safeText(detailData.profileDesc) }}
            </el-descriptions-item>

            <el-descriptions-item label="风险等级">
              <el-tag
                :type="
                  detailData.riskLevel === '高风险'
                    ? 'danger'
                    : detailData.riskLevel === '中风险'
                    ? 'warning'
                    : 'success'
                "
              >
                {{ detailData.riskLevel }}
              </el-tag>
            </el-descriptions-item>

            <el-descriptions-item label="预警分数">
              {{ detailData.warningScore }}
            </el-descriptions-item>

            <el-descriptions-item label="预警原因">
              {{ safeText(detailData.warningReason) }}
            </el-descriptions-item>

            <el-descriptions-item label="建议措施">
              {{ safeText(detailData.suggestion) }}
            </el-descriptions-item>

            <el-descriptions-item label="最近借阅时间">
              {{ formatDateTime(detailData.lastBorrowTime) || '-' }}
            </el-descriptions-item>

            <el-descriptions-item label="逾期次数">
              {{ detailData.overdueCount ?? 0 }}
            </el-descriptions-item>

            <el-descriptions-item label="最大借阅时长">
              {{ detailData.maxDurationDays ?? 0 }} 天
            </el-descriptions-item>

            <el-descriptions-item label="主类别集中度">
              {{ formatScore(detailData.mainCategoryRatio) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-right">
          <el-card shadow="never" class="detail-chart-card">
            <template #header>
              <span>风险评分拆解</span>
            </template>
            <div ref="scoreChartRef" class="detail-chart-box"></div>
          </el-card>

          <el-card shadow="never" class="detail-chart-card">
            <template #header>
              <span>最近 6 个月借阅趋势</span>
            </template>
            <div ref="trendChartRef" class="detail-chart-box"></div>
          </el-card>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Warning, Bell, CircleCheck } from '@element-plus/icons-vue'
import {
  getWarningOverview,
  getWarningPage,
  getWarningDetail,
  getWarningTrend
} from '../../api/warning'
import { runPipeline } from '../../api/pipeline'
import { getStudentGrades, getStudentClasses } from '../../api/student'
import { exportWarnings } from '../../api/export'
import { downloadBlob, getNowDateString } from '../../utils/download'
const router = useRouter()
const route = useRoute()

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const pipelineRunning = ref(false)

const overview = ref({
  highRiskCount: 0,
  midRiskCount: 0,
  lowRiskCount: 0
})

const gradeOptions = ref([])
const classOptions = ref([])

const detailVisible = ref(false)
const detailData = ref(null)
const trendData = ref([])

const scoreChartRef = ref(null)
const trendChartRef = ref(null)

let scoreChart = null
let trendChart = null

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  grade: '',
  className: '',
  riskLevel: ''
})

const safeText = (value, fallback = '-') => {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  return value
}

const handleExportWarnings = async () => {
  try {
    const blob = await exportWarnings({
      keyword: queryParams.keyword,
      grade: queryParams.grade,
      className: queryParams.className,
      riskLevel: queryParams.riskLevel
    })

    downloadBlob(blob, `预警结果_${getNowDateString()}.xlsx`)
    ElMessage.success('预警结果导出成功')
  } catch (error) {
    console.error('预警结果导出失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '预警结果导出失败')
  }
}
const formatScore = (value) => {
  if (value === null || value === undefined || value === '') return '-'
  const num = Number(value)
  if (Number.isNaN(num)) return '-'
  return num.toFixed(2)
}

const loadFilterOptions = async () => {
  const [gradeRes, classRes] = await Promise.all([
    getStudentGrades(),
    getStudentClasses()
  ])

  gradeOptions.value = gradeRes.data || []
  classOptions.value = classRes.data || []
}

const loadOverview = async () => {
  const res = await getWarningOverview()
  overview.value = res.data || overview.value
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getWarningPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.keyword = ''
  queryParams.grade = ''
  queryParams.className = ''
  queryParams.riskLevel = ''
  loadData()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  loadData()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadData()
}

const formatDateTime = (value) => {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 16)
}

const formatMonth = (month) => {
  if (!month) return ''
  const parts = String(month).split('-')
  return `${Number(parts[1])}月`
}

const getScoreBreakdown = () => {
  if (!detailData.value) return [0, 0, 0, 0, 0]

  const overdueCount = Number(detailData.value.overdueCount || 0)
  const maxDurationDays = Number(detailData.value.maxDurationDays || 0)
  const mainCategoryRatio = Number(detailData.value.mainCategoryRatio || 0)
  const anomalyScore = Number(detailData.value.anomalyScore || 0)
  const isAnomaly = Number(detailData.value.isAnomaly || 0)

  let overdueScore = 0
  if (overdueCount >= 2) overdueScore = 40
  else if (overdueCount === 1) overdueScore = 20

  let durationScore = 0
  if (maxDurationDays >= 45) durationScore = 30
  else if (maxDurationDays >= 30) durationScore = 20
  else if (maxDurationDays >= 15) durationScore = 10

  let activityScore = 0
  if (!detailData.value.lastBorrowTime) {
    activityScore = 20
  } else {
    const last = new Date(detailData.value.lastBorrowTime)
    const now = new Date()
    const diffDays = Math.floor((now - last) / (1000 * 60 * 60 * 24))
    if (diffDays >= 60) activityScore = 20
    else if (diffDays >= 30) activityScore = 10
  }

  let categoryScore = 0
  if (mainCategoryRatio >= 0.8) categoryScore = 15

  let anomalyPart = 0
  if (isAnomaly === 1) anomalyPart += 15
  if (anomalyScore >= 0.75) anomalyPart += 15
  else if (anomalyScore >= 0.55) anomalyPart += 8

  return [overdueScore, durationScore, activityScore, categoryScore, anomalyPart]
}

const initScoreChart = () => {
  if (!scoreChartRef.value) return

  if (!scoreChart) {
    scoreChart = echarts.init(scoreChartRef.value)
  }

  const scoreData = getScoreBreakdown()

  scoreChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: 60,
      right: 20,
      top: 20,
      bottom: 40
    },
    xAxis: {
      type: 'category',
      data: ['逾期情况', '借阅时长', '借阅活跃度', '类别集中度', '异常检测'],
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      axisLabel: {
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          color: '#ebeef5'
        }
      }
    },
    series: [
      {
        name: '风险得分',
        type: 'bar',
        barWidth: 28,
        data: scoreData,
        itemStyle: {
          color: '#4f7cff',
          borderRadius: [8, 8, 0, 0]
        },
        label: {
          show: true,
          position: 'top',
          color: '#606266'
        }
      }
    ]
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  trendChart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: 40,
      right: 20,
      top: 20,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: trendData.value.map(item => formatMonth(item.month)),
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          color: '#ebeef5'
        }
      }
    },
    series: [
      {
        name: '借阅次数',
        type: 'line',
        smooth: true,
        data: trendData.value.map(item => Number(item.count || 0)),
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#4f7cff'
        },
        itemStyle: {
          color: '#4f7cff'
        },
        areaStyle: {
          color: 'rgba(79, 124, 255, 0.12)'
        }
      }
    ]
  })
}

const resizeCharts = () => {
  scoreChart?.resize()
  trendChart?.resize()
}

const handleView = async (row) => {
  try {
    const detailRes = await getWarningDetail(row.studentId)
    detailData.value = detailRes.data

    try {
      const trendRes = await getWarningTrend(row.studentId)
      trendData.value = trendRes.data || []
    } catch {
      trendData.value = []
    }

    detailVisible.value = true

    await nextTick()
    initScoreChart()
    initTrendChart()
    resizeCharts()
  } catch (error) {
    console.error('加载预警详情失败：', error)
    ElMessage.error('加载预警详情失败')
  }
}

const handleGoRecommend = (row) => {
  router.push({
    path: '/recommend',
    query: {
      studentId: row.studentId,
      from: 'warning'
    }
  })
}

const handleRunPipeline = async () => {
  try {
    await ElMessageBox.confirm(
      '确认执行智能分析流程吗？执行后将重新生成阅读画像、预警结果和推荐结果。',
      '提示',
      {
        type: 'warning',
        confirmButtonText: '开始执行',
        cancelButtonText: '取消'
      }
    )

    pipelineRunning.value = true

    const res = await runPipeline()

    ElMessage.success((res && res.message) || '智能分析执行成功')

    await loadOverview()
    await loadData()

    if (detailVisible.value && detailData.value?.studentId) {
      await handleView({ studentId: detailData.value.studentId })
    }
  } catch (error) {
    console.error('智能分析执行失败：', error)
    const msg =
      error?.response?.data?.message ||
      error?.message ||
      '智能分析执行失败'
    if (msg !== 'cancel' && msg !== 'close') {
      ElMessage.error(msg)
    }
  } finally {
    pipelineRunning.value = false
  }
}

onMounted(async () => {
  await loadFilterOptions()
  await loadOverview()
  await loadData()

  const studentId = route.query.studentId
  if (studentId) {
    const targetRow = tableData.value.find(item => Number(item.studentId) === Number(studentId))
    if (targetRow) {
      await handleView(targetRow)
    }
  }

  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  scoreChart?.dispose()
  trendChart?.dispose()
  scoreChart = null
  trendChart = null
})
</script>

<style scoped>
.warning-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.top-cards {
  margin-bottom: 0;
}

.stat-card {
  border-radius: 12px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.red {
  background: #f56c6c;
}

.orange {
  background: #fa8c16;
}

.green {
  background: #33c26f;
}

.stat-number {
  font-size: 30px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  margin-top: 4px;
  color: #909399;
  font-size: 14px;
}

.table-card {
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

.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-layout {
  display: flex;
  gap: 16px;
}

.detail-left {
  flex: 1;
  min-width: 0;
}

.detail-right {
  width: 500px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-chart-card {
  border-radius: 12px;
}

.detail-chart-box {
  width: 100%;
  height: 240px;
}

@media (max-width: 1200px) {
  .detail-layout {
    flex-direction: column;
  }

  .detail-right {
    width: 100%;
  }
}
</style>
