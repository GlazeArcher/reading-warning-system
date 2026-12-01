<template>
  <div class="dashboard-page">
    <el-row :gutter="16" class="top-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon blue">
              <el-icon><User /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.studentTotal }}</div>
              <div class="stat-label">学生总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon green">
              <el-icon><Reading /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.bookTotal }}</div>
              <div class="stat-label">图书总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon orange">
              <el-icon><Histogram /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.borrowTotal }}</div>
              <div class="stat-label">借阅总次数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon red">
              <el-icon><Warning /></el-icon>
            </div>
            <div>
              <div class="stat-number">{{ overview.riskStudentTotal }}</div>
              <div class="stat-label">风险学生人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>月度借阅趋势</span>
          </template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>热门图书类别排行</span>
          </template>
          <div ref="categoryChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>风险等级分布</span>
          </template>
          <div ref="riskChartRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>最近预警学生</span>
          </template>

          <el-table :data="warningList" stripe style="width: 100%">
            <el-table-column prop="studentName" label="姓名" />
            <el-table-column prop="className" label="年级班级" />
            <el-table-column prop="riskLevel" label="风险等级">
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
            <el-table-column prop="warningTime" label="预警时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { User, Reading, Histogram, Warning } from '@element-plus/icons-vue'
import {
  getDashboardOverview,
  getBorrowTrend,
  getBookCategoryRank,
  getRecentWarnings
} from '../../api/dashboard'
import { getWarningOverview } from '../../api/warning'

const overview = ref({
  studentTotal: 0,
  bookTotal: 0,
  borrowTotal: 0,
  riskStudentTotal: 0
})

const warningOverview = ref({
  highRiskCount: 0,
  midRiskCount: 0,
  lowRiskCount: 0
})

const trendData = ref([])
const categoryData = ref([])
const warningList = ref([])

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
const riskChartRef = ref(null)

let trendChart = null
let categoryChart = null
let riskChart = null

const formatMonth = (month) => {
  if (!month) return ''
  const parts = String(month).split('-')
  return `${Number(parts[1])}月`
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
      top: 30,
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
        data: trendData.value.map(item => item.count),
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

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value)
  }

  categoryChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: 40,
      right: 20,
      top: 20,
      bottom: 40
    },
    xAxis: {
      type: 'category',
      data: categoryData.value.map(item => item.category),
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
        type: 'bar',
        barWidth: 36,
        data: categoryData.value.map(item => item.count),
        itemStyle: {
          color: '#4f7cff',
          borderRadius: [6, 6, 0, 0]
        }
      }
    ]
  })
}

const initRiskChart = () => {
  if (!riskChartRef.value) return
  if (!riskChart) {
    riskChart = echarts.init(riskChartRef.value)
  }

  riskChart.setOption({
    tooltip: {
      trigger: 'item'
    },
    legend: {
      bottom: 10,
      left: 'center'
    },
    series: [
      {
        name: '风险等级',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        label: {
          formatter: '{b}\n{d}%'
        },
        data: [
          {
            value: warningOverview.value.lowRiskCount,
            name: '低风险',
            itemStyle: { color: '#33c26f' }
          },
          {
            value: warningOverview.value.midRiskCount,
            name: '中风险',
            itemStyle: { color: '#faad14' }
          },
          {
            value: warningOverview.value.highRiskCount,
            name: '高风险',
            itemStyle: { color: '#f56c6c' }
          }
        ]
      }
    ]
  })
}

const resizeCharts = () => {
  trendChart?.resize()
  categoryChart?.resize()
  riskChart?.resize()
}

const loadData = async () => {
  const [overviewRes, trendRes, categoryRes, warningRes, warningOverviewRes] =
    await Promise.all([
      getDashboardOverview(),
      getBorrowTrend(),
      getBookCategoryRank(),
      getRecentWarnings(),
      getWarningOverview()
    ])

  overview.value = overviewRes.data || overview.value
  trendData.value = trendRes.data || []
  categoryData.value = categoryRes.data || []
  warningList.value = warningRes.data || []
  warningOverview.value = warningOverviewRes.data || warningOverview.value

  await nextTick()
  initTrendChart()
  initCategoryChart()
  initRiskChart()
}

onMounted(async () => {
  await loadData()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)

  trendChart?.dispose()
  categoryChart?.dispose()
  riskChart?.dispose()

  trendChart = null
  categoryChart = null
  riskChart = null
})
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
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

.blue {
  background: #4f7cff;
}

.green {
  background: #33c26f;
}

.orange {
  background: #fa8c16;
}

.red {
  background: #f56c6c;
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

.chart-card {
  border-radius: 12px;
  min-height: 320px;
}

.chart-box {
  width: 100%;
  height: 260px;
}
</style>
