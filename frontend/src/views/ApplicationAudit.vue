<template>
  <div class="application-audit">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="课题名称">
          <el-input v-model="queryParams.topicName" placeholder="请输入课题名称" clearable />
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input v-model="queryParams.studentName" placeholder="请输入学生姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-if="isAdmin" type="warning" @click="handleExport">导出报表</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="topicName" label="课题名称" />
        <el-table-column prop="studentName" label="申请学生" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column label="申请时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type">{{ statusTag(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" link @click="handleReject(row)">驳回</el-button>
            </template>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTeacherApplications, getApplicationList, auditApplication } from '@/api/topicApplication'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'
import { exportToCSV } from '@/utils/export'

const userInfo = getUserInfo()
const isAdmin = userInfo && userInfo.roleId === 1

const statusTag = (status) => {
  const map = {
    0: { type: 'warning', label: '待审核' },
    1: { type: 'success', label: '已通过' },
    2: { type: 'danger', label: '已驳回' }
  }
  return map[status] || { type: 'info', label: '未知' }
}

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  topicName: '',
  studentName: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const apiFn = isAdmin ? getApplicationList : getTeacherApplications
    const res = await apiFn(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.topicName = ''
  queryParams.studentName = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleApprove = (row) => {
  ElMessageBox.prompt('可填写审核意见（可留空）', '通过申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入审核意见',
    inputRequired: false
  }).then(async ({ value }) => {
    const res = await auditApplication({ id: row.id, status: 1, rejectReason: value || '' })
    if (res.data.code === 200) {
      ElMessage.success('审核通过')
      fetchList()
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入驳回原因', '驳回申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '驳回原因不能为空'
  }).then(async ({ value }) => {
    const res = await auditApplication({ id: row.id, status: 2, rejectReason: value })
    if (res.data.code === 200) {
      ElMessage.success('已驳回')
      fetchList()
    }
  }).catch(() => {})
}

const handleExport = async () => {
  const apiFn = isAdmin ? getApplicationList : getTeacherApplications
  const res = await apiFn({ pageNum: 1, pageSize: 9999 })
  if (res.data.code === 200) {
    const list = res.data.data.list
    const statusMap = { 0: '待审核', 1: '已通过', 2: '已驳回' }
    const data = list.map(row => ({
      ...row,
      statusText: statusMap[row.status] || '未知',
      createTimeText: formatDateTime(row.createTime)
    }))
    const ok = exportToCSV(data, [
      { key: 'topicName', label: '课题名称' },
      { key: 'studentName', label: '学生姓名' },
      { key: 'studentNo', label: '学号' },
      { key: 'teacherName', label: '指导教师' },
      { key: 'statusText', label: '状态' },
      { key: 'createTimeText', label: '申请时间' },
      { key: 'rejectReason', label: '驳回/审核意见' }
    ], '选题情况报表')
    if (ok) ElMessage.success('导出成功')
    else ElMessage.warning('暂无数据')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.application-audit {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
