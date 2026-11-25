<template>
  <div class="topic-type-manage">
    <div class="search-bar">
      <el-input v-model="queryParams.name" placeholder="请输入类型名称" clearable @keyup.enter="handleSearch" />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="name" label="类型名称" />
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

    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="loadData"
      @current-change="loadData"
    />

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入类型名称" />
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
import { getTopicTypeList, addTopicType, updateTopicType, deleteTopicType } from '@/api/basedata'
import { formatDateTime } from '@/utils/format'

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: ''
})

const form = reactive({
  id: null,
  name: ''
})

const rules = {
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}

const loadData = async () => {
  const res = await getTopicTypeList(queryParams)
  if (res.data.code === 200) {
    tableData.value = res.data.data.list
    total.value = res.data.data.total
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增课题类型'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑课题类型'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该课题类型吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteTopicType(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const res = form.id ? await updateTopicType(form) : await addTopicType(form)
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  }
}

const resetForm = () => {
  Object.assign(form, { id: null, name: '' })
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.topic-type-manage {
  padding: 20px;
}
.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.search-bar .el-input {
  width: 220px;
}
.el-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
