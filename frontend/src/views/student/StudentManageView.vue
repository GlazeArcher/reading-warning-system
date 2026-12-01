<template>
  <div class="student-page">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="page-header">
          <span class="title">学生信息管理</span>

          <div class="toolbar">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索学号、姓名"
              clearable
              style="width: 220px"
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

            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>

            <el-upload
              :show-file-list="false"
              :http-request="handleImportStudents"
              accept=".xlsx,.xls,.csv"
            >
              <el-button type="success" plain>批量导入</el-button>
            </el-upload>

            <el-popover placement="bottom" :width="420" trigger="click">
              <template #reference>
                <el-button circle plain title="导入说明">
                  <el-icon><QuestionFilled /></el-icon>
                </el-button>
              </template>

              <div class="import-tip">
                <div class="import-tip-title">学生导入说明</div>
                <div>支持 `.xlsx`、`.xls`、`.csv` 文件。</div>
                <div>必填列：`学号`、`姓名`。</div>
                <div>可选列：`性别`、`年级`、`班级`、`状态`。</div>
                <div>状态可填数字 `1/2/3`，也可填：`在读`、`休学`、`请假`。</div>
                <div>示例列名：`学号, 姓名, 性别, 年级, 班级, 状态`。</div>
              </div>
            </el-popover>

            <el-button type="primary" plain @click="handleExportStudents">
              导出学生
            </el-button>

            <el-button type="success" @click="handleAdd">新增学生</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading" class="student-table">
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="name" label="姓名" min-width="90" />
        <el-table-column prop="gender" label="性别" min-width="70" />
        <el-table-column prop="grade" label="年级" min-width="90" />
        <el-table-column prop="className" label="班级" min-width="100" />

        <el-table-column prop="profileName" label="阅读画像" min-width="160">
          <template #default="scope">
            {{ scope.row.profileName || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="异常标记" min-width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.isAnomaly === 1" type="danger">异常</el-tag>
            <el-tag v-else type="success">正常</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
            <el-button link type="success" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" placeholder="请输入学号" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" value="男" />
                <el-option label="女" value="女" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="年级" prop="grade">
              <el-input v-model="form.grade" placeholder="请输入年级" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="班级" prop="className">
              <el-input v-model="form.className" placeholder="请输入班级" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="在读" :value="1" />
                <el-option label="休学" :value="2" />
                <el-option label="请假" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="学生详情" width="700px" destroy-on-close>
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="学号">{{ detailData.studentNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detailData.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detailData.gender || '-' }}</el-descriptions-item>
        <el-descriptions-item label="年级">{{ detailData.grade || '-' }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ detailData.className || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(detailData.status)">
            {{ formatStatus(detailData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="阅读画像">{{ detailData.profileName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="异常标记">
          <el-tag v-if="detailData.isAnomaly === 1" type="danger">异常</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="异常分数">{{ detailData.anomalyScore ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="画像说明" :span="2">
          {{ detailData.profileDesc || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuestionFilled } from '@element-plus/icons-vue'
import {
  getStudentPage,
  getStudentById,
  addStudent,
  updateStudent,
  deleteStudent,
  getStudentGrades,
  getStudentClasses
} from '../../api/student'
import { getProfileList } from '../../api/profile'
import { exportStudents } from '../../api/export'
import { importStudents } from '../../api/import'
import { downloadBlob, getNowDateString } from '../../utils/download'
const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const gradeOptions = ref([])
const classOptions = ref([])

const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增学生')
const isEdit = ref(false)

const formRef = ref()
const detailData = ref(null)



const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  grade: '',
  className: ''
})

const getDefaultForm = () => ({
  id: null,
  studentNo: '',
  name: '',
  gender: '',
  grade: '',
  className: '',
  status: 1
})

const form = reactive(getDefaultForm())

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const resetForm = () => {
  Object.assign(form, getDefaultForm())
  formRef.value?.clearValidate?.()
}

const safeText = (value, fallback = '-') => {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  return value
}
const handleImportStudents = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)

    await importStudents(formData)
    ElMessage.success('学生导入成功')

    await loadFilterOptions()
    await loadData()
  } catch (error) {
    console.error('学生导入失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '学生导入失败')
  }
}

const handleExportStudents = async () => {
  try {
    const blob = await exportStudents({
      keyword: queryParams.keyword,
      grade: queryParams.grade,
      className: queryParams.className
    })

    downloadBlob(blob, `学生信息_${getNowDateString()}.xlsx`)
    ElMessage.success('学生导出成功')
  } catch (error) {
    console.error('学生导出失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '学生导出失败')
  }
}

const loadFilterOptions = async () => {
  const [gradeRes, classRes] = await Promise.all([
    getStudentGrades(),
    getStudentClasses()
  ])

  gradeOptions.value = gradeRes.data || []
  classOptions.value = classRes.data || []
}

const loadData = async () => {
  loading.value = true
  try {
    const [studentRes, profileRes] = await Promise.all([
      getStudentPage(queryParams),
      getProfileList()
    ])

    const studentRecords = studentRes.data?.records || []
    const totalCount = studentRes.data?.total || 0
    const profileList = profileRes.data || []

    const profileMap = {}
    profileList.forEach(item => {
      profileMap[item.studentId] = item
    })

    tableData.value = studentRecords.map(item => {
      const profile = profileMap[item.id] || {}
      return {
        ...item,
        profileName: safeText(profile.profileName, '-'),
        isAnomaly: profile.isAnomaly ?? 0,
        anomalyScore: profile.anomalyScore ?? 0,
        profileDesc: profile.profileDesc || ''
      }
    })

    total.value = totalCount
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = async () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.keyword = ''
  queryParams.grade = ''
  queryParams.className = ''
  await loadData()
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

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增学生'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  const res = await getStudentById(row.id)
  const data = res.data || {}

  isEdit.value = true
  dialogTitle.value = '编辑学生'
  resetForm()

  Object.assign(form, {
    id: data.id,
    studentNo: data.studentNo,
    name: data.name,
    gender: data.gender,
    grade: data.grade,
    className: data.className,
    status: data.status
  })

  dialogVisible.value = true
}

const handleView = async (row) => {
  const [studentRes, profileRes] = await Promise.all([
    getStudentById(row.id),
    getProfileList()
  ])

  const student = studentRes.data || {}
  const profileList = profileRes.data || []
  const profile = profileList.find(item => Number(item.studentId) === Number(row.id)) || {}

  detailData.value = {
    ...student,
    profileName: profile.profileName || '-',
    isAnomaly: profile.isAnomaly ?? 0,
    anomalyScore: profile.anomalyScore ?? 0,
    profileDesc: profile.profileDesc || ''
  }

  detailVisible.value = true
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除学生“${row.name}”吗？`, '提示', {
    type: 'warning'
  })

  await deleteStudent(row.id)
  ElMessage.success('删除成功')

  if (tableData.value.length === 1 && queryParams.pageNum > 1) {
    queryParams.pageNum -= 1
  }

  await loadData()
}

const handleSubmit = async () => {
  await formRef.value.validate()

  const payload = {
    id: form.id,
    studentNo: form.studentNo,
    name: form.name,
    gender: form.gender,
    grade: form.grade,
    className: form.className,
    status: form.status
  }

  if (isEdit.value) {
    await updateStudent(payload)
    ElMessage.success('编辑成功')
  } else {
    await addStudent(payload)
    ElMessage.success('新增成功')
  }

  dialogVisible.value = false
  await loadFilterOptions()
  await loadData()
}

const formatStatus = (status) => {
  if (status === 1 || status === '1') return '在读'
  if (status === 2 || status === '2') return '休学'
  if (status === 3 || status === '3') return '请假'
  if (typeof status === 'string' && status.trim()) return status
  return '未知'
}

const getStatusTagType = (status) => {
  if (status === 1 || status === '1' || status === '在读') return 'success'
  if (status === 2 || status === '2' || status === '休学') return 'info'
  if (status === 3 || status === '3' || status === '请假') return 'warning'
  return ''
}

onMounted(async () => {
  await loadFilterOptions()
  await loadData()
})
</script>

<style scoped>
.student-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-card {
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

.import-tip {
  display: flex;
  flex-direction: column;
  gap: 8px;
  line-height: 1.6;
  color: #606266;
}

.import-tip-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.student-table {
  margin-top: 4px;
}

.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
