<template>
  <div class="document-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="文档类型">
          <el-select v-model="queryParams.docType" placeholder="请选择文档类型" clearable style="width: 100%">
            <el-option label="开题报告" value="开题报告" />
            <el-option label="中期报告" value="中期报告" />
            <el-option label="毕业论文" value="毕业论文" />
            <el-option label="外文翻译" value="外文翻译" />
            <el-option label="答辩PPT" value="答辩PPT" />
            <el-option label="答辩材料" value="答辩材料" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-if="isStudent" type="primary" @click="uploadDialogVisible = true">上传</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="originalName" label="文件名" />
        <el-table-column prop="docType" label="文档类型" />
        <el-table-column prop="uploaderName" label="上传者" />
        <el-table-column label="文件大小">
          <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column label="上传时间">
          <template #default="{ row }">{{ formatDateTime(row.uploadTime) }}</template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDownload(row)">下载</el-button>
            <el-button type="success" link @click="handlePreview(row)">预览</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 上传对话框 -->
    <el-dialog title="上传文档" v-model="uploadDialogVisible" width="500px" destroy-on-close>
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="文档类型">
          <el-select v-model="uploadForm.docType" placeholder="请选择文档类型" style="width: 100%">
            <el-option label="开题报告" value="开题报告" />
            <el-option label="中期报告" value="中期报告" />
            <el-option label="毕业论文" value="毕业论文" />
            <el-option label="外文翻译" value="外文翻译" />
            <el-option label="答辩PPT" value="答辩PPT" />
            <el-option label="答辩材料" value="答辩材料" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            :on-exceed="handleExceed"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            action=""
          >
            <el-button type="primary">选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpload" :loading="uploading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadDocument, getMyDocuments, getDocumentList, deleteDocument, downloadFile, previewFile } from '@/api/document'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

const userInfo = getUserInfo()
const isStudent = userInfo && userInfo.roleId === 3

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  docType: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const uploadDialogVisible = ref(false)
const uploadRef = ref(null)
const uploading = ref(false)
const selectedFile = ref(null)
const uploadForm = reactive({
  docType: ''
})

const formatFileSize = (size) => {
  if (!size) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / (1024 * 1024)).toFixed(2) + ' MB'
}

const fetchList = async () => {
  loading.value = true
  try {
    const apiFn = isStudent ? getMyDocuments : getDocumentList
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
  queryParams.docType = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件')
}

const handleFileChange = (file) => {
  selectedFile.value = file?.raw || null
}

const handleFileRemove = () => {
  selectedFile.value = null
}

const handleUpload = async () => {
  if (!uploadForm.docType) {
    ElMessage.warning('请选择文档类型')
    return
  }
  if (!selectedFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', selectedFile.value)
    fd.append('docType', uploadForm.docType)
    const res = await uploadDocument(fd)
    if (res.data.code === 200) {
      ElMessage.success('上传成功')
      uploadDialogVisible.value = false
      uploadForm.docType = ''
      selectedFile.value = null
      uploadRef.value?.clearFiles()
      fetchList()
    }
  } finally {
    uploading.value = false
  }
}

const handleDownload = (row) => {
  window.open(downloadFile(row.fileName), '_blank')
}

const handlePreview = (row) => {
  const query = new URLSearchParams({
    file: row.fileName,
    name: row.originalName || row.fileName
  })
  window.open(`/documentPreview?${query.toString()}`, '_blank')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该文档？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteDocument(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.document-manage {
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
