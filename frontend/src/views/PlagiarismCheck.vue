<template>
  <div class="plagiarism-check">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item v-if="!isStudent" label="学生姓名">
          <el-input v-model="queryParams.studentName" placeholder="请输入学生姓名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 100%">
            <el-option label="待检测" :value="0" />
            <el-option label="检测中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-if="isStudent" type="primary" @click="handleAdd">提交申请</el-button>
          <el-button v-if="!isStudent" type="warning" @click="handleExport">导出报表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <template v-if="!isStudent">
      <el-row :gutter="16" class="status-overview">
        <el-col :xs="24" :sm="8" v-for="item in statusSummary" :key="item.key">
          <div class="status-stat" :class="`status-stat--${item.key}`">
            <div class="status-stat__label">{{ item.label }}</div>
            <div class="status-stat__value">{{ item.value }}</div>
            <div class="status-stat__hint">{{ item.hint }}</div>
          </div>
        </el-col>
      </el-row>

      <div class="status-filters">
        <button
          type="button"
          class="status-filter"
          :class="{ 'status-filter--active': activeBoardFilter === 'all' }"
          @click="activeBoardFilter = 'all'"
        >
          全部
          <span>{{ tableData.length }}</span>
        </button>
        <button
          v-for="item in statusSummary"
          :key="item.key"
          type="button"
          class="status-filter"
          :class="[`status-filter--${item.key}`, { 'status-filter--active': activeBoardFilter === item.status }]"
          @click="activeBoardFilter = item.status"
        >
          {{ item.label }}
          <span>{{ item.value }}</span>
        </button>
      </div>

      <div class="kanban-board" v-loading="loading">
        <div v-for="column in filteredTeacherColumns" :key="column.key" class="kanban-column">
          <div class="kanban-column__header">
            <div>
              <div class="kanban-column__title">{{ column.label }}</div>
              <div class="kanban-column__desc">{{ column.desc }}</div>
            </div>
            <el-tag :type="column.tagType">{{ column.items.length }}</el-tag>
          </div>

          <div class="kanban-column__body">
            <el-empty v-if="!column.items.length && !loading" :description="`暂无${column.label}`" />
            <div v-for="row in column.items" :key="row.id" class="check-card">
              <div class="check-card__top">
                <div class="check-card__student">{{ row.studentName }}</div>
                <el-tag :type="statusTag(row.status).type">{{ statusTag(row.status).label }}</el-tag>
              </div>
              <div class="check-card__title">{{ row.title }}</div>
              <div class="check-card__meta">申请时间：{{ formatDateTime(row.createTime) || '-' }}</div>
              <div class="check-card__meta">检测时间：{{ formatDateTime(row.checkTime) || '-' }}</div>
              <div class="check-card__progress">
                <el-progress
                  :percentage="row.similarity || 0"
                  :color="similarityColor(row.similarity)"
                  :stroke-width="14"
                  :text-inside="true"
                />
              </div>
              <div class="check-card__report">{{ row.description || '暂无报告路径' }}</div>
              <div class="check-card__actions">
                <el-button type="primary" @click="handleEdit(row)">
                  {{ row.status === 0 ? '开始处理' : row.status === 1 ? '继续处理' : '查看结果' }}
                </el-button>
                <el-button
                  v-if="row.status !== 2"
                  :type="row.status === 0 ? 'warning' : 'success'"
                  plain
                  @click="handleAdvanceStatus(row)"
                >
                  {{ row.status === 0 ? '转为检测中' : '标记已完成' }}
                </el-button>
                <el-button type="danger" plain @click="handleDelete(row)">删除</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="fetchList"
          @size-change="fetchList"
        />
      </div>
    </template>

    <el-card v-else shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="文档名称" />
        <el-table-column label="查重率">
          <template #default="{ row }">
            <el-progress
              :percentage="row.similarity || 0"
              :color="similarityColor(row.similarity)"
              :stroke-width="16"
              :text-inside="true"
            />
          </template>
        </el-table-column>
        <el-table-column label="检测状态">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type">{{ statusTag(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="检测时间">
          <template #default="{ row }">{{ formatDateTime(row.checkTime) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="报告路径" />
        <el-table-column label="修改建议">
          <template #default="{ row }">
            <el-tooltip v-if="row.suggestion" :content="row.suggestion" placement="top">
              <span class="comment-text">{{ row.suggestion }}</span>
            </el-tooltip>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 2 && row.similarity > 30" type="warning" link @click="goReUpload">重新上传</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="fetchList"
          @size-change="fetchList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="!isStudent" label="学生">
          <el-select v-model="form.studentId" placeholder="请选择学生" filterable style="width: 100%" @change="handleStudentChange">
            <el-option v-for="item in studentList" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isStudent && !form.id" label="申请文档" prop="documentId">
          <el-select
            v-model="form.documentId"
            placeholder="请选择已上传文档"
            filterable
            style="width: 100%"
            @change="handleDocumentChange"
          >
            <el-option
              v-for="item in studentDocumentList"
              :key="item.id"
              :label="item.originalName"
              :value="item.id"
              :disabled="submittedDocumentIds.has(item.id)"
            >
              <div class="document-option">
                <span>{{ item.originalName }}</span>
                <el-tag
                  v-if="getSubmittedDocumentMeta(item.id)"
                  size="small"
                  :type="getSubmittedDocumentMeta(item.id).type"
                >
                  {{ getSubmittedDocumentMeta(item.id).label }}
                </el-tag>
              </div>
            </el-option>
          </el-select>
          <div class="field-hint">已提交的文档会显示当前进度，系统不允许重复申请。</div>
        </el-form-item>
        <el-form-item v-if="!isStudent" label="文档名称" prop="documentId">
          <el-select
            v-model="form.documentId"
            placeholder="请先选择学生"
            :disabled="!form.studentId"
            filterable
            style="width: 100%"
            @change="handleDocumentChange"
          >
            <el-option v-for="item in studentDocumentList" :key="item.id" :label="item.originalName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isStudent" label="查重率" prop="similarity">
          <el-input-number v-model="form.similarity" :min="0" :max="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="!isStudent" label="检测状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待检测" :value="0" />
            <el-option label="检测中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isStudent" label="报告路径" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入报告路径" />
        </el-form-item>
        <el-form-item v-if="!isStudent" label="修改建议" prop="suggestion">
          <el-input v-model="form.suggestion" type="textarea" :rows="3" placeholder="请输入修改建议（学生可见）" />
        </el-form-item>
        <el-form-item v-if="!isStudent" label="检测时间" prop="checkTime">
          <el-date-picker
            v-model="form.checkTime"
            type="datetime"
            placeholder="请选择检测时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { addPlagiarismCheck, updatePlagiarismCheck, deletePlagiarismCheck, getMyChecks, getCheckList } from '@/api/plagiarism'
import { getDocumentList, getMyDocuments } from '@/api/document'
import { getUserList } from '@/api/user'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'
import { exportToCSV } from '@/utils/export'

const userInfo = getUserInfo()
const isStudent = userInfo && userInfo.roleId === 3
const router = useRouter()

const goReUpload = () => {
  router.push('/document')
}

const statusTag = (status) => {
  const map = {
    0: { type: 'warning', label: '待检测' },
    1: { type: 'primary', label: '检测中' },
    2: { type: 'success', label: '已完成' }
  }
  return map[status] || { type: 'info', label: '未知' }
}

const similarityColor = (val) => {
  if (val <= 15) return '#52c41a'
  if (val <= 30) return '#1a3c6e'
  if (val <= 50) return '#e6a23c'
  return '#f56c6c'
}

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  studentName: '',
  status: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const studentList = ref([])
const studentDocumentList = ref([])
const submittedDocumentIds = ref(new Set())
const submittedDocumentMap = ref(new Map())
const activeBoardFilter = ref('all')

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  studentId: undefined,
  documentId: undefined,
  title: '',
  similarity: undefined,
  status: 0,
  description: '',
  suggestion: '',
  checkTime: ''
})

const rules = {
  documentId: [{ required: true, message: '请选择文档', trigger: 'change' }],
  status: [{ required: !isStudent, message: '请选择检测状态', trigger: 'change' }]
}

const statusSummary = computed(() => ([
  { key: 'pending', status: 0, label: '待检测', value: tableData.value.filter(item => item.status === 0).length, hint: '等待教师开始处理' },
  { key: 'processing', status: 1, label: '检测中', value: tableData.value.filter(item => item.status === 1).length, hint: '处理中，可继续录入结果' },
  { key: 'done', status: 2, label: '已完成', value: tableData.value.filter(item => item.status === 2).length, hint: '结果已回写给学生' }
]))

const teacherColumns = computed(() => ([
  {
    key: 'pending',
    status: 0,
    label: '待检测',
    desc: '新提交申请，等待开始检测',
    tagType: 'warning',
    items: tableData.value.filter(item => item.status === 0)
  },
  {
    key: 'processing',
    status: 1,
    label: '检测中',
    desc: '处理中，可继续完善结果',
    tagType: 'primary',
    items: tableData.value.filter(item => item.status === 1)
  },
  {
    key: 'done',
    status: 2,
    label: '已完成',
    desc: '已完成检测，可查看最终结果',
    tagType: 'success',
    items: tableData.value.filter(item => item.status === 2)
  }
]))

const filteredTeacherColumns = computed(() => {
  if (activeBoardFilter.value === 'all') {
    return teacherColumns.value
  }
  return teacherColumns.value.filter(item => item.status === activeBoardFilter.value)
})

const fetchSubmittedDocuments = async () => {
  if (!isStudent) return
  try {
    const res = await getMyChecks({ pageNum: 1, pageSize: 1000 })
    if (res.data.code === 200) {
      const checks = res.data.data.list || []
      submittedDocumentIds.value = new Set(checks.map(item => Number(item.documentId)).filter(Boolean))
      submittedDocumentMap.value = new Map(
        checks
          .filter(item => item.documentId)
          .map(item => [Number(item.documentId), statusTag(item.status)])
      )
    }
  } catch (e) {
    submittedDocumentIds.value = new Set()
    submittedDocumentMap.value = new Map()
  }
}

const getSubmittedDocumentMeta = (documentId) => submittedDocumentMap.value.get(Number(documentId))

const fetchStudentDocuments = async (studentId) => {
  if (isStudent) {
    try {
      const res = await getMyDocuments({ pageNum: 1, pageSize: 1000 })
      if (res.data.code === 200) {
        studentDocumentList.value = res.data.data.list || []
      }
    } catch (e) {
      studentDocumentList.value = []
    }
    return
  }

  if (!studentId) {
    studentDocumentList.value = []
    return
  }
  try {
    const res = await getDocumentList({ pageNum: 1, pageSize: 1000, studentId })
    if (res.data.code === 200) {
      const documents = res.data.data.list || []
      studentDocumentList.value = documents.filter(item => Number(item.studentId) === Number(studentId))
    }
  } catch (e) {
    studentDocumentList.value = []
  }
}

const fetchList = async () => {
  loading.value = true
  try {
    const apiFn = isStudent ? getMyChecks : getCheckList
    const res = await apiFn(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchStudents = async () => {
  try {
    const res = await getUserList({ roleId: 3, pageNum: 1, pageSize: 1000 })
    if (res.data.code === 200) {
      studentList.value = res.data.data.list || []
    }
  } catch (e) {
    // ignore
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.studentName = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  fetchList()
}

const resetForm = () => {
  form.id = undefined
  form.studentId = undefined
  form.documentId = undefined
  form.title = ''
  form.similarity = undefined
  form.status = 0
  form.description = ''
  form.suggestion = ''
  form.checkTime = ''
  studentDocumentList.value = []
}

const handleStudentChange = async () => {
  form.documentId = undefined
  form.title = ''
  await fetchStudentDocuments(form.studentId)
}

const handleDocumentChange = (documentId) => {
  const selectedDocument = studentDocumentList.value.find(item => item.id === documentId)
  form.title = selectedDocument?.originalName || ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '提交查重申请'
  dialogVisible.value = true
  fetchSubmittedDocuments()
  fetchStudentDocuments()
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id,
    studentId: row.studentId,
    documentId: row.documentId,
    title: row.title,
    similarity: row.similarity,
    status: row.status,
    description: row.description,
    suggestion: row.suggestion || '',
    checkTime: row.checkTime
  })
  dialogTitle.value = '处理查重申请'
  dialogVisible.value = true
  fetchStudentDocuments(row.studentId)
}

const handleAdvanceStatus = async (row) => {
  const nextStatus = row.status === 0 ? 1 : 2
  if (nextStatus === 2 && (row.similarity === undefined || row.similarity === null || !row.description || !row.checkTime)) {
    ElMessage.warning('请先补充查重率、报告路径和检测时间，再标记为已完成')
    handleEdit(row)
    return
  }

  const res = await updatePlagiarismCheck({
    ...row,
    status: nextStatus,
    checkTime: nextStatus === 1 ? (row.checkTime || formatDateTime(new Date())) : row.checkTime
  })

  if (res.data.code === 200) {
    ElMessage.success(nextStatus === 1 ? '已转为检测中' : '已标记为已完成')
    fetchList()
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isStudent && submittedDocumentIds.value.has(Number(form.documentId))) {
    ElMessage.warning('该文档已提交过查重申请')
    return
  }
  const apiFn = form.id ? updatePlagiarismCheck : addPlagiarismCheck
  const res = await apiFn({ ...form })
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '处理成功' : '申请提交成功')
    dialogVisible.value = false
    if (isStudent) {
      fetchSubmittedDocuments()
    }
    fetchList()
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该查重记录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deletePlagiarismCheck(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    }
  }).catch(() => {})
}

const handleExport = async () => {
  const res = await getCheckList({ pageNum: 1, pageSize: 9999 })
  if (res.data.code === 200) {
    const list = res.data.data.list
    const statusMap = { 0: '待检测', 1: '检测中', 2: '已完成' }
    const data = list.map(row => ({
      ...row,
      statusText: statusMap[row.status] || '未知',
      createTimeText: formatDateTime(row.createTime),
      similarityText: row.similarity != null ? row.similarity + '%' : ''
    }))
    const ok = exportToCSV(data, [
      { key: 'studentName', label: '学生姓名' },
      { key: 'documentName', label: '文档名称' },
      { key: 'statusText', label: '状态' },
      { key: 'similarityText', label: '相似度' },
      { key: 'suggestion', label: '修改建议' },
      { key: 'createTimeText', label: '提交时间' }
    ], '查重结果报表')
    if (ok) ElMessage.success('导出成功')
    else ElMessage.warning('暂无数据')
  }
}

onMounted(() => {
  fetchList()
  if (!isStudent) {
    fetchStudents()
  } else {
    fetchSubmittedDocuments()
  }
})
</script>

<style scoped>
.plagiarism-check {
  padding: 20px;
}

.search-card {
  margin-bottom: 16px;
}

.status-overview {
  margin-bottom: 16px;
}

.status-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.status-filter {
  border: none;
  background: #eef2f7;
  color: #526071;
  border-radius: 999px;
  padding: 8px 14px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s ease;
}

.status-filter span {
  min-width: 22px;
  height: 22px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.status-filter--active {
  color: #fff;
  background: #1a3c6e;
}

.status-filter--active span {
  background: rgba(255, 255, 255, 0.2);
}

.status-filter--pending.status-filter--active {
  background: #e6a23c;
}

.status-filter--processing.status-filter--active {
  background: #409eff;
}

.status-filter--done.status-filter--active {
  background: #67c23a;
}

.status-stat {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.06);
}

.status-stat--pending {
  border-top: 4px solid #e6a23c;
}

.status-stat--processing {
  border-top: 4px solid #409eff;
}

.status-stat--done {
  border-top: 4px solid #67c23a;
}

.status-stat__label {
  font-size: 14px;
  color: #7b8794;
}

.status-stat__value {
  margin: 10px 0 6px;
  font-size: 30px;
  line-height: 1;
  font-weight: 700;
  color: #1a3c6e;
}

.status-stat__hint {
  font-size: 12px;
  color: #98a2b3;
}

.kanban-board {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.kanban-column {
  background: #f8fafc;
  border-radius: 16px;
  padding: 16px;
  min-height: 420px;
}

.kanban-column__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.kanban-column__title {
  font-size: 18px;
  font-weight: 700;
  color: #1a3c6e;
}

.kanban-column__desc {
  margin-top: 4px;
  font-size: 12px;
  color: #98a2b3;
}

.kanban-column__body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.check-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  box-shadow: 0 3px 10px rgba(15, 23, 42, 0.05);
}

.check-card__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.check-card__student {
  font-size: 15px;
  font-weight: 700;
  color: #1f2937;
}

.check-card__title {
  font-size: 14px;
  color: #111827;
  margin-bottom: 8px;
  line-height: 1.6;
}

.check-card__meta {
  font-size: 12px;
  color: #98a2b3;
  margin-bottom: 6px;
}

.check-card__progress {
  margin: 10px 0;
}

.check-card__report {
  font-size: 12px;
  color: #667085;
  line-height: 1.6;
  margin-bottom: 12px;
  word-break: break-all;
}

.check-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.document-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  width: 100%;
}

.field-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #98a2b3;
}

.table-card {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 1200px) {
  .kanban-board {
    grid-template-columns: 1fr;
  }
}
</style>
