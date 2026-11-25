<template>
  <div class="my-application">
    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="topicName" label="课题名称" />
        <el-table-column prop="teacherName" label="指导教师">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="primary" link @click="showTeacherInfo(row)">{{ row.teacherName }}</el-button>
            <span v-else>{{ row.teacherName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="申请时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="审核状态">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type">{{ statusTag(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核时间">
          <template #default="{ row }">{{ formatDateTime(row.auditTime || row.updateTime) }}</template>
        </el-table-column>
        <el-table-column prop="rejectReason" label="驳回原因">
          <template #default="{ row }">{{ row.rejectReason || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" type="primary" link @click="handleReApply(row)">重新申报</el-button>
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

    <!-- 导师详情弹窗 -->
    <el-dialog title="导师信息" v-model="teacherDialogVisible" width="460px" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="姓名">{{ currentTeacher.teacherName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="职称">{{ currentTeacher.teacherTitle || '-' }}</el-descriptions-item>
        <el-descriptions-item label="研究方向">{{ currentTeacher.teacherDirection || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentTeacher.teacherPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentTeacher.teacherEmail || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyApplications } from '@/api/topicApplication'
import { formatDateTime } from '@/utils/format'
import { useRouter } from 'vue-router'

const router = useRouter()
const teacherDialogVisible = ref(false)
const currentTeacher = ref({})

const showTeacherInfo = (row) => {
  currentTeacher.value = row
  teacherDialogVisible.value = true
}
const handleReApply = (row) => {
  router.push('/topicSelect')
}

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
  pageSize: 10
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyApplications(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.my-application {
  padding: 20px;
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
