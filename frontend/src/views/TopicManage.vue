<template>
  <div class="topic-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="课题名称">
          <el-input v-model="queryParams.name" placeholder="请输入课题名称" clearable />
        </el-form-item>
        <el-form-item label="课题类型">
          <el-select v-model="queryParams.typeId" placeholder="请选择课题类型" clearable style="width: 100%">
            <el-option v-for="item in topicTypes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 100%">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="handleAdd">新增</el-button>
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
        <el-table-column prop="currentStudents" label="已选人数" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type">{{ statusTag(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课题名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入课题名称" />
        </el-form-item>
        <el-form-item label="课题类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择课题类型" style="width: 100%">
            <el-option v-for="item in topicTypes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课题描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入课题描述" />
        </el-form-item>
        <el-form-item label="最大人数" prop="maxStudents">
          <el-input-number v-model="form.maxStudents" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="要求说明" prop="requirement">
          <el-input v-model="form.requirement" type="textarea" :rows="4" placeholder="请输入要求说明" />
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
import { getTopicList, getMyTopics, addTopic, updateTopic, deleteTopic } from '@/api/topic'
import { getAllTopicTypes } from '@/api/basedata'
import { getUserInfo } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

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
  name: '',
  typeId: undefined,
  status: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const topicTypes = ref([])
const userInfo = getUserInfo()
const isAdmin = userInfo && userInfo.roleId === 1

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  name: '',
  typeId: undefined,
  description: '',
  maxStudents: 1,
  requirement: ''
})

const rules = {
  name: [{ required: true, message: '请输入课题名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择课题类型', trigger: 'change' }],
  maxStudents: [{ required: true, message: '请输入最大人数', trigger: 'blur' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const apiFn = isAdmin ? getTopicList : getMyTopics
    const res = await apiFn(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchTopicTypes = async () => {
  const res = await getAllTopicTypes()
  if (res.data.code === 200) {
    topicTypes.value = res.data.data
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.typeId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  fetchList()
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.typeId = undefined
  form.description = ''
  form.maxStudents = 1
  form.requirement = ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增课题'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id,
    name: row.name,
    typeId: row.typeId,
    description: row.description,
    maxStudents: row.maxStudents,
    requirement: row.requirement
  })
  dialogTitle.value = '编辑课题'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const apiFn = form.id ? updateTopic : addTopic
  const res = await apiFn({ ...form })
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchList()
  } else {
    ElMessage.error(res.data.msg || '操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该课题？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteTopic(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchList()
  fetchTopicTypes()
})
</script>

<style scoped>
.topic-manage {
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
