<template>
  <div class="book-page">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="page-header">
          <span class="title">图书管理</span>

          <div class="toolbar">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索编号、书名"
              clearable
              style="width: 220px"
              @keyup.enter="handleSearch"
            />

            <el-select
              v-model="queryParams.category"
              placeholder="全部分类"
              clearable
              style="width: 140px"
            >
              <el-option
                v-for="item in categoryOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>

            <el-select
              v-model="queryParams.author"
              placeholder="全部作者"
              clearable
              style="width: 140px"
            >
              <el-option
                v-for="item in authorOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>

            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>

            <el-upload
              :show-file-list="false"
              :http-request="handleImportBooks"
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
                <div class="import-tip-title">图书导入说明</div>
                <div>支持 `.xlsx`、`.xls`、`.csv` 文件。</div>
                <div>必填列：`图书编号`、`书名`。</div>
                <div>可选列：`分类`、`作者`、`出版社`、`关键词`、`简介`、`封面地址`、`状态`。</div>
                <div>状态可填数字 `1/0`，也可填：`可借`、`下架`。</div>
                <div>示例列名：`图书编号, 书名, 分类, 作者, 出版社, 状态`。</div>
              </div>
            </el-popover>

            <el-button type="primary" plain @click="handleExportBooks">
              导出图书
            </el-button>

            <el-button type="success" @click="handleAdd">新增图书</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column label="封面" width="100">
          <template #default="scope">
            <el-image
              :src="getImageUrl(scope.row.coverUrl)"
              fit="cover"
              style="width: 48px; height: 64px; border-radius: 6px;"
              :preview-src-list="[getImageUrl(scope.row.coverUrl)]"
              preview-teleported
            />
          </template>
        </el-table-column>

        <el-table-column prop="bookNo" label="图书编号" min-width="120" />
        <el-table-column prop="bookName" label="书名" min-width="160" />
        <el-table-column prop="category" label="分类" min-width="100" />
        <el-table-column prop="author" label="作者" min-width="100" />
        <el-table-column prop="publisher" label="出版社" min-width="150" />

        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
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
          <el-col :span="12">
            <el-form-item label="图书编号" prop="bookNo">
              <el-input v-model="form.bookNo" placeholder="请输入图书编号" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="书名" prop="bookName">
              <el-input v-model="form.bookName" placeholder="请输入书名" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-input v-model="form.category" placeholder="请输入分类" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="请输入出版社" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="可借" :value="1" />
                <el-option label="下架" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="关键词" prop="keywords">
              <el-input v-model="form.keywords" placeholder="请输入关键词，多个用逗号分隔" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="简介" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="4"
                placeholder="请输入图书简介"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="图书封面">
              <el-upload
                class="cover-uploader"
                :show-file-list="false"
                :http-request="handleUploadCover"
                accept="image/*"
              >
                <img
                  v-if="form.coverUrl"
                  :src="getImageUrl(form.coverUrl)"
                  class="cover-preview"
                  alt="图书封面"
                />
                <div v-else class="cover-upload-box">
                  <el-icon><Plus /></el-icon>
                  <span>上传封面</span>
                </div>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="图书详情" width="760px" destroy-on-close>
      <div v-if="detailData" class="detail-layout">
        <div class="detail-cover-wrap">
          <el-image
            :src="getImageUrl(detailData.coverUrl)"
            fit="cover"
            class="detail-cover"
          />
        </div>

        <div class="detail-info-wrap">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="图书编号">{{ detailData.bookNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="书名">{{ detailData.bookName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ detailData.category || '-' }}</el-descriptions-item>
            <el-descriptions-item label="作者">{{ detailData.author || '-' }}</el-descriptions-item>
            <el-descriptions-item label="出版社">{{ detailData.publisher || '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTagType(detailData.status)">
                {{ formatStatus(detailData.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="关键词" :span="2">
              {{ detailData.keywords || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="简介" :span="2">
              {{ detailData.description || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, QuestionFilled } from '@element-plus/icons-vue'
import {
  getBookPage,
  getBookById,
  addBook,
  updateBook,
  deleteBook,
  getBookCategories,
  getBookAuthors,
  uploadBookCover
} from '../../api/book'
import defaultBookCover from '@/assets/default-book.png'
import { exportBooks } from '../../api/export'
import { importBooks } from '../../api/import'
import { downloadBlob, getNowDateString } from '../../utils/download'
const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const categoryOptions = ref([])
const authorOptions = ref([])

const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增图书')
const isEdit = ref(false)

const formRef = ref()
const detailData = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  category: '',
  author: ''
})

const getDefaultForm = () => ({
  id: null,
  bookNo: '',
  bookName: '',
  category: '',
  author: '',
  publisher: '',
  keywords: '',
  description: '',
  status: 1,
  coverUrl: ''
})

const handleImportBooks = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)

    await importBooks(formData)
    ElMessage.success('图书导入成功')

    await loadFilterOptions()
    await loadData()
  } catch (error) {
    console.error('图书导入失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '图书导入失败')
  }
}

const handleExportBooks = async () => {
  try {
    const blob = await exportBooks({
      keyword: queryParams.keyword,
      category: queryParams.category,
      author: queryParams.author
    })

    downloadBlob(blob, `图书信息_${getNowDateString()}.xlsx`)
    ElMessage.success('图书导出成功')
  } catch (error) {
    console.error('图书导出失败：', error)
    ElMessage.error(error?.response?.data?.message || error?.message || '图书导出失败')
  }
}
const form = reactive(getDefaultForm())

const rules = {
  bookNo: [{ required: true, message: '请输入图书编号', trigger: 'blur' }],
  bookName: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  publisher: [{ required: true, message: '请输入出版社', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getImageUrl = (url) => {
  if (!url) return defaultBookCover
  if (url.startsWith('http')) return url
  return `${import.meta.env.VITE_APP_BASE_API}${url}`
}

const loadFilterOptions = async () => {
  const [categoryRes, authorRes] = await Promise.all([
    getBookCategories(),
    getBookAuthors()
  ])

  categoryOptions.value = categoryRes.data || []
  authorOptions.value = authorRes.data || []
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBookPage(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, getDefaultForm())
  formRef.value?.clearValidate?.()
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = async () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.keyword = ''
  queryParams.category = ''
  queryParams.author = ''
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
  dialogTitle.value = '新增图书'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  const res = await getBookById(row.id)
  const data = res.data || {}

  isEdit.value = true
  dialogTitle.value = '编辑图书'
  resetForm()

  Object.assign(form, {
    id: data.id,
    bookNo: data.bookNo,
    bookName: data.bookName,
    category: data.category,
    author: data.author,
    publisher: data.publisher,
    keywords: data.keywords,
    description: data.description,
    status: data.status,
    coverUrl: data.coverUrl || ''
  })

  dialogVisible.value = true
}

const handleView = async (row) => {
  const res = await getBookById(row.id)
  detailData.value = res.data || null
  detailVisible.value = true
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除图书“${row.bookName}”吗？`, '提示', {
    type: 'warning'
  })

  await deleteBook(row.id)
  ElMessage.success('删除成功')

  if (tableData.value.length === 1 && queryParams.pageNum > 1) {
    queryParams.pageNum -= 1
  }

  await loadData()
}

const handleUploadCover = async (options) => {
  const file = options.file
  const res = await uploadBookCover(file)
  form.coverUrl = res.data
  ElMessage.success('封面上传成功')
}

const handleSubmit = async () => {
  await formRef.value.validate()

  const payload = {
    id: form.id,
    bookNo: form.bookNo,
    bookName: form.bookName,
    category: form.category,
    author: form.author,
    publisher: form.publisher,
    keywords: form.keywords,
    description: form.description,
    status: form.status,
    coverUrl: form.coverUrl
  }

  if (isEdit.value) {
    await updateBook(payload)
    ElMessage.success('编辑成功')
  } else {
    await addBook(payload)
    ElMessage.success('新增成功')
  }

  dialogVisible.value = false
  await loadFilterOptions()
  await loadData()
}

const formatStatus = (status) => {
  if (status === 1 || status === '1') return '可借'
  if (status === 0 || status === '0') return '下架'
  if (typeof status === 'string' && status.trim()) return status
  return '未知'
}

const getStatusTagType = (status) => {
  if (status === 1 || status === '1' || status === '可借') return 'success'
  if (status === 0 || status === '0' || status === '下架') return 'info'
  return ''
}

onMounted(async () => {
  await loadFilterOptions()
  await loadData()
})
</script>

<style scoped>
.book-page {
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

.cover-uploader {
  display: inline-block;
}

.cover-upload-box {
  width: 90px;
  height: 120px;
  border: 1px dashed #cdd0d6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
  cursor: pointer;
  background: #fafafa;
}

.cover-preview {
  width: 90px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.detail-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.detail-cover-wrap {
  width: 180px;
  flex-shrink: 0;
}

.detail-cover {
  width: 160px;
  height: 220px;
  border-radius: 10px;
  border: 1px solid #ebeef5;
}

.detail-info-wrap {
  flex: 1;
}

@media (max-width: 900px) {
  .detail-layout {
    flex-direction: column;
  }

  .detail-cover-wrap {
    width: 100%;
  }
}
</style>
