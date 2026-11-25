<template>
  <div class="topic-audit">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="课题名称">
          <el-input v-model="queryParams.name" placeholder="请输入课题名称" clearable />
        </el-form-item>
        <el-form-item label="教师名">
          <el-input v-model="queryParams.teacherName" placeholder="请输入教师名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="课题名称" />
        <el-table-column prop="typeName" label="课题类型" />
        <el-table-column prop="teacherName" label="发布教师" />
        <el-table-column prop="maxStudents" label="最大人数" />
        <el-table-column label="描述">
          <template #default="{ row }">
            <el-tooltip :content="row.description" placement="top" :disabled="!row.description">
              <span class="desc-text">{{ row.description || '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="提交时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)">驳回</el-button>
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
import { getTopicList, auditTopic } from '@/api/topic'
import { formatDateTime } from '@/utils/format'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  teacherName: '',
  status: 0
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getTopicList(queryParams)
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
  queryParams.name = ''
  queryParams.teacherName = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过该课题？', '提示', { type: 'warning' }).then(async () => {
    const res = await auditTopic({ id: row.id, status: 1 })
    if (res.data.code === 200) {
      ElMessage.success('审核通过')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入驳回理由', '驳回课题', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '驳回理由不能为空'
  }).then(async ({ value }) => {
    const res = await auditTopic({ id: row.id, status: 2, rejectReason: value })
    if (res.data.code === 200) {
      ElMessage.success('已驳回')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.topic-audit {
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
.desc-text {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
