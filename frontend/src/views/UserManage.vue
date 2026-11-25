<template>
  <div class="user-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryParams.roleId" placeholder="请选择角色" clearable style="width: 100%">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="学院">
          <el-select v-model="queryParams.collegeId" placeholder="请选择学院" clearable style="width: 100%">
            <el-option v-for="item in collegeList" :key="item.id" :label="item.name" :value="item.id" />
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
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="collegeName" label="学院名称" />
        <el-table-column prop="majorName" label="专业名称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%" @change="handleRoleChange">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择学院" style="width: 100%" @change="handleCollegeChange">
            <el-option v-for="item in collegeList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="item in majorList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="学号" prop="studentNo" v-if="form.roleId === 3">
          <el-input v-model="form.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="班级" prop="className" v-if="form.roleId === 3">
          <el-input v-model="form.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="工号" prop="teacherNo" v-if="form.roleId === 2">
          <el-input v-model="form.teacherNo" placeholder="请输入工号" />
        </el-form-item>
        <el-form-item label="职称" prop="title" v-if="form.roleId === 2">
          <el-input v-model="form.title" placeholder="请输入职称" />
        </el-form-item>
        <el-form-item label="研究方向" prop="direction" v-if="form.roleId === 2">
          <el-input v-model="form.direction" placeholder="请输入研究方向" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser } from '@/api/user'
import { getAllColleges, getMajorsByCollege } from '@/api/basedata'
import { formatDateTime } from '@/utils/format'

const route = useRoute()

// 角色选项
const roleOptions = [
  { label: '管理员', value: 1 },
  { label: '教师', value: 2 },
  { label: '学生', value: 3 }
]

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  roleId: undefined,
  collegeId: undefined
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

// 学院、专业列表
const collegeList = ref([])
const majorList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  roleId: undefined,
  collegeId: undefined,
  majorId: undefined,
  phone: '',
  email: '',
  studentNo: '',
  teacherNo: '',
  className: '',
  title: '',
  direction: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const getRouteRoleId = () => {
  if (route.path === '/user/student' || route.path === '/guide/students') {
    return 3
  }
  if (route.path === '/user/teacher') {
    return 2
  }
  return undefined
}

const applyRouteFilter = async () => {
  queryParams.roleId = getRouteRoleId()
  queryParams.pageNum = 1
  await fetchList()
}

// 获取用户列表
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

// 获取所有学院
const fetchColleges = async () => {
  const res = await getAllColleges()
  if (res.data.code === 200) {
    collegeList.value = res.data.data
  }
}

// 获取专业（根据学院）
const fetchMajors = async (collegeId) => {
  if (!collegeId) {
    majorList.value = []
    return
  }
  const res = await getMajorsByCollege(collegeId)
  if (res.data.code === 200) {
    majorList.value = res.data.data
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

// 重置
const handleReset = () => {
  queryParams.username = ''
  queryParams.roleId = getRouteRoleId()
  queryParams.collegeId = undefined
  queryParams.pageNum = 1
  fetchList()
}

// 重置表单
const resetForm = () => {
  form.id = undefined
  form.username = ''
  form.password = ''
  form.realName = ''
  form.roleId = undefined
  form.collegeId = undefined
  form.majorId = undefined
  form.phone = ''
  form.email = ''
  form.studentNo = ''
  form.teacherNo = ''
  form.className = ''
  form.title = ''
  form.direction = ''
  form.status = 1
  majorList.value = []
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  resetForm()
  dialogTitle.value = '编辑用户'
  Object.keys(form).forEach(key => {
    if (row[key] !== undefined && row[key] !== null) {
      form[key] = row[key]
    }
  })
  if (form.collegeId) {
    await fetchMajors(form.collegeId)
  }
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteUser(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  }).catch(() => {})
}

// 角色切换
const handleRoleChange = () => {
  form.studentNo = ''
  form.teacherNo = ''
  form.className = ''
  form.title = ''
  form.direction = ''
}

// 学院切换联动专业
const handleCollegeChange = (val) => {
  form.majorId = undefined
  fetchMajors(val)
}

// 提交
const handleSubmit = async () => {
  await formRef.value.validate()
  const data = { ...form }
  if (form.id) {
    delete data.password
    const res = await updateUser(data)
    if (res.data.code === 200) {
      ElMessage.success('更新成功')
      dialogVisible.value = false
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '更新失败')
    }
  } else {
    const res = await addUser(data)
    if (res.data.code === 200) {
      ElMessage.success('新增成功')
      dialogVisible.value = false
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '新增失败')
    }
  }
}

onMounted(() => {
  fetchColleges()
  applyRouteFilter()
})

watch(() => route.path, () => {
  applyRouteFilter()
})
</script>

<style scoped>
.user-manage {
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
