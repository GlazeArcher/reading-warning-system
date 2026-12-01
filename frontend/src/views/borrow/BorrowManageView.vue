<template>
  <div class="borrow-page">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="page-header">
          <span class="title">借阅记录管理</span>

          <div class="toolbar">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索学生姓名 / 图书名称"
              clearable
              style="width: 220px"
              @keyup.enter="handleSearch"
            />

            <el-select
              v-model="queryParams.status"
              placeholder="全部状态"
              clearable
              style="width: 140px"
            >
              <el-option label="借阅中" value="借阅中" />
              <el-option label="已归还" value="已归还" />
              <el-option label="逾期" value="逾期" />
            </el-select>

            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>

            <el-upload
              :show-file-list="false"
              :http-request="handleImportBorrows"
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
                <div class="import-tip-title">借阅导入说明</div>
                <div>支持 `.xlsx`、`.xls`、`.csv` 文件。</div>
                <div>必填：`借阅时间`，以及 `学生ID/学号` 二选一、`图书ID/图书编号` 二选一。</div>
                <div>可选：`记录编号`、`归还时间`、`借阅时长`、`借阅状态`。</div>
                <div>时间格式建议：`2026-04-25 08:30:00`。</div>
                <div>状态可填：`借阅中`、`已归还`、`逾期`。</div>
                <div>示例列名：`记录编号, 学号, 图书编号, 借阅时间, 归还时间, 借阅状态`。</div>
              </div>
            </el-popover>

            <el-button type="primary" plain @click="handleExportBorrows">
              导出借阅
            </el-button>

            <el-button type="success" @click="handleAdd">新增借阅</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="recordNo" label="记录编号" min-width="150" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="bookName" label="图书名称" min-width="160" />
        <el-table-column prop="category" label="图书分类" min-width="100" />
        <el-table-column prop="borrowTime" label="借阅时间" min-width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="returnTime" label="归还时间" min-width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.returnTime) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="durationDays" label="借阅时长" min-width="100">
          <template #default="scope">
            {{ scope.row.durationDays || 0 }} 天
          </template>
        </el-table-column>
        <el-table-column prop="status" label="借阅状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ scope.row.status || '-' }}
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="760px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="记录编号" prop="recordNo">
              <el-input v-model="form.recordNo" readonly />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="学生" prop="studentId">
              <el-select
                v-model="form.studentId"
                filterable
                remote
                reserve-keyword
                placeholder="请输入学号或姓名搜索"
                :remote-method="handleStudentSearch"
                style="width: 100%"
              >
                <el-option
                  v-for="item in filteredStudentOptions"
                  :key="item.id"
                  :label="`${item.studentNo} - ${item.name}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="图书" prop="bookId">
              <el-select
                v-model="form.bookId"
                filterable
                remote
                reserve-keyword
                placeholder="请输入图书编号或书名搜索"
                :remote-method="handleBookSearch"
                style="width: 100%"
              >
                <el-option
                  v-for="item in filteredBookOptions"
                  :key="item.id"
                  :label="`${item.bookNo} - ${item.bookName}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="借阅时间" prop="borrowTime">
              <el-date-picker
                v-model="form.borrowTime"
                type="datetime"
                placeholder="选择借阅时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="归还时间" prop="returnTime">
              <el-date-picker
                v-model="form.returnTime"
                type="datetime"
                placeholder="选择归还时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                :disabled-date="disabledReturnDate"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="借阅时长" prop="durationDays">
              <el-input v-model="form.durationDays" readonly>
                <template #append>天</template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="借阅状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择借阅状态" style="width: 100%">
                <el-option label="借阅中" value="借阅中" />
                <el-option label="已归还" value="已归还" />
                <el-option label="逾期" value="逾期" />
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

    <el-dialog v-model="detailVisible" title="借阅详情" width="720px" destroy-on-close>
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="记录编号">{{ detailData.recordNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ detailData.studentName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="图书名称">{{ detailData.bookName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="图书分类">{{ detailData.category || '-' }}</el-descriptions-item>
        <el-descriptions-item label="借阅时间">{{ formatDateTime(detailData.borrowTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归还时间">{{ formatDateTime(detailData.returnTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="借阅时长">{{ detailData.durationDays || 0 }} 天</el-descriptions-item>
        <el-descriptions-item label="借阅状态">
          <el-tag :type="getStatusTagType(detailData.status)">
            {{ detailData.status || '-' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuestionFilled } from '@element-plus/icons-vue'
import {
  getBorrowPage,
  getBorrowById,
  getBorrowDetailById,
  addBorrow,
  updateBorrow,
  deleteBorrow
} from '../../api/borrow'
import { getStudentList } from '../../api/student'
import { getBookList } from '../../api/book'
import { exportBorrows } from '../../api/export'
import { importBorrows } from '../../api/import'
import { downloadBlob, getNowDateString } from '../../utils/download'
const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增借阅记录')
const isEdit = ref(false)

const formRef = ref()
const detailData = ref(null)

const studentOptions = ref([])
const bookOptions = ref([])
const filteredStudentOptions = ref([])
const filteredBookOptions = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: ''
})

const getDefaultForm = () => ({
  id: null,
  recordNo: '',
  studentId: '',
  bookId: '',
  borrowTime: '',
  returnTime: '',
  durationDays: 0,
  status: '借阅中'
})

const form = reactive(getDefaultForm())
const handleImportBorrows = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)

    await importBorrows(formData)
    ElMessage.success('借阅记录导入成功')

    await loadOptions()
    await loadData()
  } catch (error) {
    console.error('借阅记录导入失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '借阅记录导入失败')
  }
}

const handleExportBorrows = async () => {
  try {
    const blob = await exportBorrows({
      keyword: queryParams.keyword,
      status: queryParams.status
    })

    downloadBlob(blob, `借阅记录_${getNowDateString()}.xlsx`)
    ElMessage.success('借阅记录导出成功')
  } catch (error) {
    console.error('借阅记录导出失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '借阅记录导出失败')
  }
}
const validateReturnTime = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择归还时间'))
    return
  }

  if (form.borrowTime && new Date(value) < new Date(form.borrowTime)) {
    callback(new Error('归还时间不能早于借阅时间'))
    return
  }

  callback()
}

const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }],
  borrowTime: [{ required: true, message: '请选择借阅时间', trigger: 'change' }],
  returnTime: [{ validator: validateReturnTime, trigger: 'change' }],
  status: [{ required: true, message: '请选择借阅状态', trigger: 'change' }]
}

const generateRecordNo = () => {
  const now = new Date()
  const yyyy = now.getFullYear()
  const mm = String(now.getMonth() + 1).padStart(2, '0')
  const dd = String(now.getDate()).padStart(2, '0')
  const hh = String(now.getHours()).padStart(2, '0')
  const mi = String(now.getMinutes()).padStart(2, '0')
  const ss = String(now.getSeconds()).padStart(2, '0')
  return `BR${yyyy}${mm}${dd}${hh}${mi}${ss}`
}

const formatDateTimeValue = (date) => {
  const yyyy = date.getFullYear()
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mi = String(date.getMinutes()).padStart(2, '0')
  const ss = String(date.getSeconds()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd} ${hh}:${mi}:${ss}`
}

const getDefaultBorrowAndReturnTime = () => {
  const now = new Date()
  const after7Days = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000)

  return {
    borrowTime: formatDateTimeValue(now),
    returnTime: formatDateTimeValue(after7Days)
  }
}

const calculateDurationDays = () => {
  if (!form.borrowTime || !form.returnTime) {
    form.durationDays = 0
    return
  }

  const borrow = new Date(form.borrowTime)
  const back = new Date(form.returnTime)
  const diff = back.getTime() - borrow.getTime()

  if (diff < 0) {
    form.durationDays = 0
    return
  }

  const oneDay = 1000 * 60 * 60 * 24
  form.durationDays = Math.max(1, Math.ceil(diff / oneDay))
}

const disabledReturnDate = (time) => {
  if (!form.borrowTime) return false
  return time.getTime() < new Date(form.borrowTime).getTime()
}

const formatDateTime = (value) => {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 16)
}

const getStatusTagType = (status) => {
  if (status === '借阅中') return 'warning'
  if (status === '已归还') return 'success'
  if (status === '逾期') return 'danger'
  return ''
}

const resetForm = () => {
  Object.assign(form, getDefaultForm())
  formRef.value?.clearValidate?.()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBorrowPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  const [studentRes, bookRes] = await Promise.all([
    getStudentList(),
    getBookList()
  ])

  studentOptions.value = studentRes.data || []
  bookOptions.value = (bookRes.data || []).filter(
    item => item.status === 1 || item.status === '1' || item.status === '可借'
  )

  filteredStudentOptions.value = [...studentOptions.value]
  filteredBookOptions.value = [...bookOptions.value]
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

const handleBookSearch = (keyword) => {
  const text = (keyword || '').trim().toLowerCase()

  if (!text) {
    filteredBookOptions.value = [...bookOptions.value]
    return
  }

  filteredBookOptions.value = bookOptions.value.filter(item => {
    const bookNo = String(item.bookNo || '').toLowerCase()
    const bookName = String(item.bookName || '').toLowerCase()
    return bookNo.includes(text) || bookName.includes(text)
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = async () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.keyword = ''
  queryParams.status = ''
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
  dialogTitle.value = '新增借阅记录'
  resetForm()

  const { borrowTime, returnTime } = getDefaultBorrowAndReturnTime()
  form.recordNo = generateRecordNo()
  form.borrowTime = borrowTime
  form.returnTime = returnTime
  form.status = '借阅中'
  calculateDurationDays()

  filteredStudentOptions.value = [...studentOptions.value]
  filteredBookOptions.value = [...bookOptions.value]

  dialogVisible.value = true
}

const handleEdit = async (row) => {
  const res = await getBorrowById(row.id)
  const data = res.data || {}

  isEdit.value = true
  dialogTitle.value = '编辑借阅记录'
  resetForm()

  Object.assign(form, {
    id: data.id,
    recordNo: data.recordNo,
    studentId: data.studentId,
    bookId: data.bookId,
    borrowTime: data.borrowTime,
    returnTime: data.returnTime,
    durationDays: data.durationDays || 0,
    status: data.status || '借阅中'
  })

  filteredStudentOptions.value = [...studentOptions.value]
  filteredBookOptions.value = [...bookOptions.value]

  calculateDurationDays()
  dialogVisible.value = true
}

const handleView = async (row) => {
  const res = await getBorrowDetailById(row.id)
  detailData.value = res.data || null
  detailVisible.value = true
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除借阅记录“${row.recordNo}”吗？`, '提示', {
    type: 'warning'
  })

  await deleteBorrow(row.id)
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
    recordNo: form.recordNo,
    studentId: form.studentId,
    bookId: form.bookId,
    borrowTime: form.borrowTime,
    returnTime: form.returnTime,
    durationDays: form.durationDays,
    status: form.status
  }

  if (isEdit.value) {
    await updateBorrow(payload)
    ElMessage.success('编辑成功')
  } else {
    await addBorrow(payload)
    ElMessage.success('新增成功')
  }

  dialogVisible.value = false
  await loadData()
}

watch(
  () => form.borrowTime,
  (val) => {
    if (!val) {
      form.returnTime = ''
      form.durationDays = 0
      return
    }

    if (!form.returnTime) {
      const borrow = new Date(val)
      const next = new Date(borrow.getTime() + 7 * 24 * 60 * 60 * 1000)
      form.returnTime = formatDateTimeValue(next)
    }

    if (form.returnTime && new Date(form.returnTime) < new Date(val)) {
      form.returnTime = ''
      form.durationDays = 0
      ElMessage.warning('归还时间不能早于借阅时间')
      return
    }

    calculateDurationDays()
  }
)

watch(
  () => form.returnTime,
  () => {
    if (form.borrowTime && form.returnTime) {
      const borrow = new Date(form.borrowTime)
      const back = new Date(form.returnTime)

      if (back < borrow) {
        form.returnTime = ''
        form.durationDays = 0
        ElMessage.warning('归还时间不能早于借阅时间')
        return
      }
    }

    calculateDurationDays()
  }
)

onMounted(async () => {
  await loadOptions()
  await loadData()
})
</script>

<style scoped>
.borrow-page {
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

.pagination-box {
  margin-top: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
