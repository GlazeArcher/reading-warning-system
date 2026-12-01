<template>
  <div class="analysis-page">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span class="title">阅读行为分析</span>

          <div class="toolbar">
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

            <el-button type="primary" @click="handleSearch">分析</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <span>学生借阅次数排行</span>
            </template>
            <div ref="studentRankChartRef" class="chart-box"></div>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <span>图书类别分布</span>
            </template>
            <div ref="categoryChartRef" class="chart-box"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="mt16">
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
              <span>班级借阅统计</span>
            </template>
            <div ref="classChartRef" class="chart-box"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row class="mt16">
        <el-col :span="24">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <span>阅读画像分布图</span>
            </template>
            <div ref="profileChartRef" class="chart-box profile-chart-box"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import {
  getStudentRank,
  getCategoryDistribution,
  getMonthlyTrend,
  getClassBorrowStats
} from '../../api/analysis'
import { getStudentGrades, getStudentClasses } from '../../api/student'
import { getProfileDistribution } from '../../api/profile'

const router = useRouter()

const queryParams = reactive({
  grade: '',
  className: ''
})

const gradeOptions = ref([])
const classOptions = ref([])

const studentRank = ref([])
const categoryDistribution = ref([])
const monthlyTrend = ref([])
const classBorrowStats = ref([])
const profileDistribution = ref([])

const studentRankChartRef = ref(null)
const categoryChartRef = ref(null)
const trendChartRef = ref(null)
const classChartRef = ref(null)
const profileChartRef = ref(null)

let studentRankChart = null
let categoryChart = null
let trendChart = null
let classChart = null
let profileChart = null

const safeText = (value, fallback = '-') => {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  return value
}

const safeNumber = (value, fallback = 0) => {
  if (value === null || value === undefined || value === '' || Number.isNaN(Number(value))) {
    return fallback
  }
  return Number(value)
}

const formatMonth = (month) => {
  if (!month) return ''
  const parts = String(month).split('-')
  return `${Number(parts[1])}月`
}

const handleGoRecommend = (studentId) => {
  if (!studentId) return

  router.push({
    path: '/recommend',
    query: {
      studentId,
      from: 'analysis'
    }
  })
}

const loadFilterOptions = async () => {
  const [gradeRes, classRes] = await Promise.all([
    getStudentGrades(),
    getStudentClasses()
  ])

  gradeOptions.value = gradeRes.data || []
  classOptions.value = classRes.data || []
}

const normalizeStudentRank = (list) => {
  return (list || []).map((item, index) => ({
    ...item,
    studentId: item?.studentId ?? index,
    studentName: safeText(item?.studentName, '未知学生'),
    className: safeText(item?.className, '未分班'),
    borrowCount: safeNumber(item?.borrowCount)
  }))
}

const normalizeCategoryDistribution = (list) => {
  return (list || []).map((item, index) => ({
    ...item,
    category: safeText(item?.category, `未分类${index + 1}`),
    count: safeNumber(item?.count)
  }))
}

const normalizeMonthlyTrend = (list) => {
  return (list || []).map(item => ({
    ...item,
    month: safeText(item?.month, ''),
    count: safeNumber(item?.count)
  }))
}

const normalizeClassBorrowStats = (list) => {
  return (list || []).map((item, index) => ({
    ...item,
    className: safeText(item?.className, `未分班${index + 1}`),
    borrowCount: safeNumber(item?.borrowCount)
  }))
}

const normalizeProfileDistribution = (list) => {
  return (list || []).map((item, index) => ({
    ...item,
    profileName: safeText(item?.profileName, `未命名画像${index + 1}`),
    count: safeNumber(item?.count)
  }))
}

const loadData = async () => {
  const [rankRes, categoryRes, trendRes, classRes, profileRes] = await Promise.all([
    getStudentRank(queryParams),
    getCategoryDistribution(queryParams),
    getMonthlyTrend(queryParams),
    getClassBorrowStats(queryParams),
    getProfileDistribution()
  ])

  studentRank.value = normalizeStudentRank(rankRes.data)
  categoryDistribution.value = normalizeCategoryDistribution(categoryRes.data)
  monthlyTrend.value = normalizeMonthlyTrend(trendRes.data)
  classBorrowStats.value = normalizeClassBorrowStats(classRes.data)
  profileDistribution.value = normalizeProfileDistribution(profileRes.data)

  await nextTick()
  initStudentRankChart()
  initCategoryChart()
  initTrendChart()
  initClassChart()
  initProfileChart()
}

const handleSearch = async () => {
  await loadData()
}

const handleReset = async () => {
  queryParams.grade = ''
  queryParams.className = ''
  await loadData()
}

const initStudentRankChart = () => {
  if (!studentRankChartRef.value) return

  if (!studentRankChart) {
    studentRankChart = echarts.init(studentRankChartRef.value)
  }

  const data = [...studentRank.value].reverse()

  studentRankChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: (params) => {
        const item = params?.[0]
        if (!item) return ''
        return `${item.name}<br/>借阅次数：${item.value}<br/>点击可查看推荐`
      }
    },
    grid: {
      left: 90,
      right: 30,
      top: 20,
      bottom: 20
    },
    xAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          color: '#ebeef5'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: data.map(item => safeText(item.studentName, '未知学生')),
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      axisTick: {
        show: false
      }
    },
    series: [
      {
        name: '借阅次数',
        type: 'bar',
        data: data.map(item => ({
          value: safeNumber(item.borrowCount),
          studentId: item.studentId,
          studentName: item.studentName
        })),
        barWidth: 18,
        itemStyle: {
          color: '#4f7cff',
          borderRadius: [0, 8, 8, 0]
        },
        label: {
          show: true,
          position: 'right',
          color: '#606266'
        }
      }
    ]
  })

  studentRankChart.off('click')
  studentRankChart.on('click', (params) => {
    const studentId = params?.data?.studentId
    if (studentId) {
      handleGoRecommend(studentId)
    }
  })

  if (studentRankChartRef.value) {
    studentRankChartRef.value.style.cursor = 'pointer'
  }
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return

  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value)
  }

  const pieData = categoryDistribution.value.map(item => ({
    name: safeText(item.category, '未分类'),
    value: safeNumber(item.count)
  }))

  categoryChart.setOption({
    tooltip: {
      trigger: 'item'
    },
    legend: {
      bottom: 10,
      left: 'center'
    },
    series: [
      {
        name: '图书类别',
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '42%'],
        avoidLabelOverlap: true,
        label: {
          formatter: '{b}\n{d}%'
        },
        data: pieData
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
      top: 30,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: monthlyTrend.value.map(item => formatMonth(item.month)),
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
        data: monthlyTrend.value.map(item => safeNumber(item.count)),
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

const initClassChart = () => {
  if (!classChartRef.value) return

  if (!classChart) {
    classChart = echarts.init(classChartRef.value)
  }

  classChart.setOption({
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
      data: classBorrowStats.value.map(item => safeText(item.className, '未分班')),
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
        data: classBorrowStats.value.map(item => safeNumber(item.borrowCount)),
        barWidth: 28,
        itemStyle: {
          color: '#79bbff',
          borderRadius: [8, 8, 0, 0]
        }
      }
    ]
  })
}

const initProfileChart = () => {
  if (!profileChartRef.value) return

  if (!profileChart) {
    profileChart = echarts.init(profileChartRef.value)
  }

  profileChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: 60,
      right: 30,
      top: 30,
      bottom: 60
    },
    xAxis: {
      type: 'category',
      data: profileDistribution.value.map(item => item.profileName),
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      axisLabel: {
        interval: 0,
        rotate: 15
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
        name: '学生人数',
        type: 'bar',
        data: profileDistribution.value.map(item => item.count),
        barWidth: 42,
        itemStyle: {
          color: '#2f54eb',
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

const resizeCharts = () => {
  studentRankChart?.resize()
  categoryChart?.resize()
  trendChart?.resize()
  classChart?.resize()
  profileChart?.resize()
}

onMounted(async () => {
  await loadFilterOptions()
  await loadData()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)

  studentRankChart?.dispose()
  categoryChart?.dispose()
  trendChart?.dispose()
  classChart?.dispose()
  profileChart?.dispose()

  studentRankChart = null
  categoryChart = null
  trendChart = null
  classChart = null
  profileChart = null
})
</script>

<style scoped>
.analysis-page {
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

.chart-card {
  min-height: 320px;
  border-radius: 12px;
}

.chart-box {
  width: 100%;
  height: 280px;
}

.profile-chart-box {
  height: 320px;
}

.mt16 {
  margin-top: 16px;
}
</style>
