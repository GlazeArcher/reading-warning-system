<template>
  <div class="dashboard-page">
    <div class="top-header">
      <div class="page-title">首页总览</div>
      <el-button
        type="warning"
        :loading="pipelineRunning"
        @click="handleRunPipeline"
      >
        运行智能分析
      </el-button>
    </div>

    <el-row :gutter="16" class="card-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-title">学生总数</div>
          <div class="stat-value">{{ overview.studentCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-title">图书总数</div>
          <div class="stat-value">{{ overview.bookCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-title">借阅总数</div>
          <div class="stat-value">{{ overview.borrowCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger-card">
          <div class="stat-title">高风险人数</div>
          <div class="stat-value">{{ overview.highRiskCount || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>月度借阅趋势</span>
          </template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>热门图书类别排行</span>
          </template>
          <div ref="categoryChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <span>阅读画像分布</span>
          </template>
          <div ref="profileChartRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <span>最近预警学生</span>
          </template>

          <el-table :data="recentWarnings" stripe>
            <el-table-column prop="studentName" label="学生姓名" min-width="100" />
            <el-table-column prop="grade" label="年级" min-width="100" />
            <el-table-column prop="className" label="班级" min-width="100" />
            <el-table-column prop="profileName" label="阅读画像" min-width="140" />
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
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button link type="primary" @click="handleGoWarning(scope.row)">
                  查看预警
                </el-button>
                <el-button link type="success" @click="handleGoRecommend(scope.row)">
                  查看推荐
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getDashboardOverview,
  getDashboardBorrowTrend,
  getDashboardCategoryRank,
  getDashboardProfileDistribution,
  getDashboardRecentWarnings
} from '../../api/dashboard'
import { runPipeline } from '../../api/pipeline'

const router = useRouter()

const overview = ref({})
const borrowTrend = ref([])
const categoryRank = ref([])
const profileDistribution = ref([])
const recentWarnings = ref([])
const pipelineRunning = ref(false)

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
const profileChartRef = ref(null)

let trendChart = null
let categoryChart = null
let profileChart = null

const loadData = async () => {
  const [overviewRes, trendRes, categoryRes, profileRes, warningRes] = await Promise.all([
    getDashboardOverview(),
    getDashboardBorrowTrend(),
    getDashboardCategoryRank(),
    getDashboardProfileDistribution(),
    getDashboardRecentWarnings()
  ])

  overview.value = overviewRes.data || {}
  borrowTrend.value = trendRes.data || []
  categoryRank.value = categoryRes.data || []
  profileDistribution.value = profileRes.data || []
  recentWarnings.value = warningRes.data || []

  await nextTick()
  initTrendChart()
  initCategoryChart()
  initProfileChart()
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: borrowTrend.value.map(item => item.month)
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '借阅次数',
        type: 'line',
        smooth: true,
        data: borrowTrend.value.map(item => item.count)
      }
    ]
  })
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  if (!categoryChart) categoryChart = echarts.init(categoryChartRef.value)

  categoryChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 40, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      data: categoryRank.value.map(item => item.category)
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '数量',
        type: 'bar',
        barWidth: 28,
        data: categoryRank.value.map(item => item.count)
      }
    ]
  })
}

const initProfileChart = () => {
  if (!profileChartRef.value) return
  if (!profileChart) profileChart = echarts.init(profileChartRef.value)

  profileChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 10 },
    series: [
      {
        name: '阅读画像',
        type: 'pie',
        radius: ['38%', '65%'],
        data: profileDistribution.value.map(item => ({
          name: item.profileName,
          value: item.count
        }))
      }
    ]
  })
}

const resizeCharts = () => {
  trendChart?.resize()
  categoryChart?.resize()
  profileChart?.resize()
}

const handleGoWarning = (row) => {
  router.push({
    path: '/warning',
    query: {
      studentId: row.studentId
    }
  })
}

const handleGoRecommend = (row) => {
  router.push({
    path: '/recommend',
    query: {
      studentId: row.studentId
    }
  })
}

const handleRunPipeline = async () => {
  try {
    await ElMessageBox.confirm(
      '确认执行智能分析流程吗？执行后将重新生成画像、预警和推荐结果。',
      '提示',
      {
        type: 'warning',
        confirmButtonText: '开始执行',
        cancelButtonText: '取消'
      }
    )

    pipelineRunning.value = true
    const res = await runPipeline()
    ElMessage.success(res.message || '智能分析执行成功')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error?.response?.data?.message || error?.message || '智能分析执行失败')
    }
  } finally {
    pipelineRunning.value = false
  }
}

onMounted(async () => {
  await loadData()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  trendChart?.dispose()
  categoryChart?.dispose()
  profileChart?.dispose()
  trendChart = null
  categoryChart = null
  profileChart = null
})
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.top-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.card-row,
.chart-row {
  margin: 0;
}

.stat-card {
  border-radius: 12px;
}

.stat-title {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  margin-top: 10px;
  font-size: 30px;
  font-weight: 700;
  color: #303133;
}

.danger-card .stat-value {
  color: #f56c6c;
}

.chart-box {
  width: 100%;
  height: 320px;
}
</style>
