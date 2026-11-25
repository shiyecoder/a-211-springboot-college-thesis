<template>
  <div class="notice-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="公告标题">
          <el-input v-model="queryParams.title" placeholder="请输入公告标题" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-if="canManage" type="primary" @click="handleAdd">发布</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 公告卡片列表 -->
    <div v-loading="loading" class="notice-list">
      <el-card
        v-for="item in tableData"
        :key="item.id"
        shadow="hover"
        class="notice-item"
      >
        <template #header>
          <div class="notice-header">
            <span class="notice-title" @click="handleView(item)">{{ item.title }}</span>
            <div v-if="canManage" class="notice-actions">
              <el-button type="primary" link @click="handleEdit(item)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(item)">删除</el-button>
            </div>
          </div>
        </template>
        <div class="notice-meta">
          <span>发布人：{{ item.publisherName }}</span>
          <span style="margin-left: 24px">发布时间：{{ formatDateTime(item.createTime) }}</span>
        </div>
        <div class="notice-view">
          <el-button type="primary" link @click="handleView(item)">查看详情</el-button>
        </div>
      </el-card>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无公告" />
    </div>

    <!-- 分页 -->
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

    <!-- 查看详情对话框 -->
    <el-dialog title="公告详情" v-model="viewDialogVisible" width="650px" destroy-on-close>
      <h3 style="margin-top: 0">{{ viewNotice.title }}</h3>
      <div class="notice-meta" style="margin-bottom: 16px; color: #999; font-size: 13px">
        <span>发布人：{{ viewNotice.publisherName }}</span>
        <span style="margin-left: 16px">{{ formatDateTime(viewNotice.createTime) }}</span>
      </div>
      <div style="white-space: pre-wrap; line-height: 1.8">{{ viewNotice.content }}</div>
    </el-dialog>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入公告内容" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNoticeList, addNotice, updateNotice, deleteNotice } from '@/api/notice'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

const userInfo = getUserInfo()
// 管理员(roleId=1)或教师(roleId=2)可管理
const canManage = userInfo && (userInfo.roleId === 1 || userInfo.roleId === 2)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

const viewDialogVisible = ref(false)
const viewNotice = reactive({ title: '', content: '', publisherName: '', createTime: '' })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  title: '',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getNoticeList(queryParams)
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
  queryParams.title = ''
  queryParams.pageNum = 1
  fetchList()
}

const handleView = (item) => {
  Object.assign(viewNotice, {
    title: item.title,
    content: item.content,
    publisherName: item.publisherName,
    createTime: item.createTime
  })
  viewDialogVisible.value = true
}

const resetForm = () => {
  form.id = undefined
  form.title = ''
  form.content = ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '发布公告'
  dialogVisible.value = true
}

const handleEdit = (item) => {
  resetForm()
  Object.assign(form, {
    id: item.id,
    title: item.title,
    content: item.content
  })
  dialogTitle.value = '编辑公告'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const apiFn = form.id ? updateNotice : addNotice
  const res = await apiFn({ ...form })
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '更新成功' : '发布成功')
    dialogVisible.value = false
    fetchList()
  }
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确认删除该公告？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteNotice(item.id)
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
.notice-manage {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.notice-list {
  min-height: 200px;
}
.notice-item {
  margin-bottom: 16px;
}
.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.notice-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a3c6e;
  cursor: pointer;
}
.notice-title:hover {
  text-decoration: underline;
}
.notice-meta {
  color: #666;
  font-size: 13px;
}
.notice-view {
  margin-top: 8px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
