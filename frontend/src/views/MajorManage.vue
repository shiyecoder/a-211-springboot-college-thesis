<template>
  <div class="major-manage">
    <div class="search-bar">
      <el-input v-model="queryParams.name" placeholder="请输入专业名称" clearable @keyup.enter="handleSearch" />
      <el-select v-model="queryParams.collegeId" placeholder="请选择所属学院" clearable style="width: 100%">
        <el-option v-for="item in collegeList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="name" label="专业名称" />
      <el-table-column prop="collegeName" label="所属学院" />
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
        <el-form-item label="专业名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择所属学院" style="width: 100%">
            <el-option v-for="item in collegeList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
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
import { getMajorList, addMajor, updateMajor, deleteMajor, getAllColleges } from '@/api/basedata'
import { formatDateTime } from '@/utils/format'

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const collegeList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  collegeId: null
})

const form = reactive({
  id: null,
  name: '',
  collegeId: null
})

const rules = {
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择所属学院', trigger: 'change' }]
}

const loadColleges = async () => {
  const res = await getAllColleges()
  if (res.data.code === 200) {
    collegeList.value = res.data.data
  }
}

const loadData = async () => {
  const res = await getMajorList(queryParams)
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
  queryParams.collegeId = null
  queryParams.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增专业'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑专业'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该专业吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteMajor(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const res = form.id ? await updateMajor(form) : await addMajor(form)
  if (res.data.code === 200) {
    ElMessage.success(form.id ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  }
}

const resetForm = () => {
  Object.assign(form, { id: null, name: '', collegeId: null })
  formRef.value?.resetFields()
}

onMounted(() => {
  loadColleges()
  loadData()
})
</script>

<style scoped>
.major-manage {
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
.search-bar .el-select {
  width: 220px !important;
}
.el-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
