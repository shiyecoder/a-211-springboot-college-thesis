<template>
  <div class="defense-group">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="分组名称">
          <el-input v-model="queryParams.groupName" placeholder="请输入分组名称" clearable />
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
        <el-table-column prop="groupName" label="分组名称" />
        <el-table-column prop="location" label="答辩地点" />
        <el-table-column label="答辩时间">
          <template #default="{ row }">{{ formatDateTime(row.defenseTime) }}</template>
        </el-table-column>
        <el-table-column prop="teacherNamesDisplay" label="评审教师" />
        <el-table-column prop="description" label="描述" />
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
        <el-form-item label="分组名称" prop="groupName">
          <el-input v-model="form.groupName" placeholder="请输入分组名称" />
        </el-form-item>
        <el-form-item label="答辩地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入答辩地点" />
        </el-form-item>
        <el-form-item label="答辩时间" prop="defenseTime">
          <el-date-picker
            v-model="form.defenseTime"
            type="datetime"
            placeholder="请选择答辩时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="组长" prop="leaderId">
          <el-select v-model="form.leaderId" placeholder="请选择组长" style="width: 100%">
            <el-option v-for="item in teacherList" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="成员" prop="memberIds">
          <el-select v-model="form.memberIds" multiple placeholder="请选择成员" style="width: 100%">
            <el-option v-for="item in teacherList" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入描述" />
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
import { getDefenseGroupList, addDefenseGroup, updateDefenseGroup, deleteDefenseGroup } from '@/api/defense'
import { getTeacherList } from '@/api/user'
import { formatDateTime } from '@/utils/format'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  groupName: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const teacherList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  groupName: '',
  location: '',
  defenseTime: '',
  leaderId: undefined,
  memberIds: [],
  description: ''
})

const rules = {
  groupName: [{ required: true, message: '请输入分组名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入答辩地点', trigger: 'blur' }],
  defenseTime: [{ required: true, message: '请选择答辩时间', trigger: 'change' }],
  leaderId: [{ required: true, message: '请选择组长', trigger: 'change' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getDefenseGroupList(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchTeachers = async () => {
  const res = await getTeacherList()
  if (res.data.code === 200) {
    teacherList.value = res.data.data
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const handleReset = () => {
  queryParams.groupName = ''
  queryParams.pageNum = 1
  fetchList()
}

const resetForm = () => {
  form.id = undefined
  form.groupName = ''
  form.location = ''
  form.defenseTime = ''
  form.leaderId = undefined
  form.memberIds = []
  form.description = ''
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增答辩分组'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id,
    groupName: row.groupName,
    location: row.location,
    defenseTime: row.defenseTime,
    leaderId: row.leaderId,
    memberIds: row.memberIds || [],
    description: row.description
  })
  dialogTitle.value = '编辑答辩分组'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const apiFn = form.id ? updateDefenseGroup : addDefenseGroup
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
  ElMessageBox.confirm('确认删除该答辩分组？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteDefenseGroup(row.id)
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
  fetchTeachers()
})
</script>

<style scoped>
.defense-group {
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
