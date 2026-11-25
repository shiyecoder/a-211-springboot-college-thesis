<template>
  <div class="guide-students">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="学生姓名">
          <el-input v-model="queryParams.studentName" placeholder="请输入学生姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="topicName" label="选题名称" />
        <el-table-column prop="typeName" label="课题类型" />
        <el-table-column label="审核时间">
          <template #default="{ row }">{{ formatDateTime(row.auditTime || row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDocuments(row)">查看文档</el-button>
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

    <!-- 学生文档弹窗 -->
    <el-dialog :title="`${currentStudent}的文档`" v-model="docDialogVisible" width="700px" destroy-on-close>
      <el-table :data="documentList" v-loading="docLoading" stripe>
        <el-table-column prop="originalName" label="文档名称">
          <template #default="{ row }">{{ row.originalName || row.fileName }}</template>
        </el-table-column>
        <el-table-column prop="docType" label="文档类型" />
        <el-table-column label="上传时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handlePreview(row)">预览</el-button>
            <el-button type="success" link @click="handleDownload(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!documentList.length && !docLoading" description="该学生暂未提交文档" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTeacherApplications } from '@/api/topicApplication'
import { getDocumentList, downloadFile, previewFile } from '@/api/document'
import { formatDateTime } from '@/utils/format'
import { useRouter } from 'vue-router'

const router = useRouter()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  studentName: '',
  status: 1
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const docDialogVisible = ref(false)
const currentStudent = ref('')
const documentList = ref([])
const docLoading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getTeacherApplications(queryParams)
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
  queryParams.studentName = ''
  queryParams.pageNum = 1
  fetchList()
}

const viewDocuments = async (row) => {
  currentStudent.value = row.studentName
  docDialogVisible.value = true
  docLoading.value = true
  try {
    const res = await getDocumentList({ pageNum: 1, pageSize: 100, studentId: row.studentId })
    if (res.data.code === 200) {
      documentList.value = res.data.data.list || []
    }
  } finally {
    docLoading.value = false
  }
}

const handlePreview = (row) => {
  const fileName = row.filePath || row.fileName
  if (!fileName) return
  const url = previewFile(fileName)
  window.open(router.resolve({ path: '/documentPreview', query: { url, name: row.originalName || row.fileName } }).href, '_blank')
}

const handleDownload = (row) => {
  const fileName = row.filePath || row.fileName
  if (!fileName) return
  window.open(downloadFile(fileName), '_blank')
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.guide-students {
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
