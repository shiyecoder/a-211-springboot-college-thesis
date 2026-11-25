<template>
  <div class="role-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable />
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
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色标识" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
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
            <el-button type="warning" link @click="handleAssign(row)">分配权限</el-button>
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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色标识" />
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

    <!-- 分配权限对话框 -->
    <el-dialog title="分配权限" v-model="assignVisible" width="500px" destroy-on-close>
      <el-tree
        ref="treeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :props="{ label: 'name', children: 'children' }"
        :default-checked-keys="checkedMenuIds"
        check-strictly
      />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getRoleMenus } from '@/api/role'
import { getMenuList } from '@/api/menu'
import { formatDateTime } from '@/utils/format'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})
const total = ref(0)
const tableData = ref([])
const loading = ref(false)

// 新增/编辑对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: undefined,
  roleName: '',
  roleCode: '',
  status: 1
})
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 分配权限对话框
const assignVisible = ref(false)
const treeRef = ref(null)
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const currentRoleKey = ref('')
const hiddenMenuNames = ['菜单管理', '分配菜单']

const menuIdRangeMap = {
  admin: [1, 99],
  teacher: [100, 199],
  student: [200, 299]
}

const isMenuVisibleForRole = (menu, roleKey) => {
  const range = menuIdRangeMap[roleKey]
  if (!range) {
    return true
  }
  return menu.id >= range[0] && menu.id <= range[1]
}

// 过滤掉不对外展示的权限菜单项
const filterMenuTree = (menus, roleKey) => {
  return menus
    .filter(item => !hiddenMenuNames.includes(item.name) && isMenuVisibleForRole(item, roleKey))
    .map(item => ({
      ...item,
      children: item.children ? filterMenuTree(item.children, roleKey) : []
    }))
}

// 获取角色列表
const fetchList = async () => {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

// 重置
const handleReset = () => {
  queryParams.roleName = ''
  queryParams.pageNum = 1
  fetchList()
}

// 重置表单
const resetForm = () => {
  form.id = undefined
  form.roleName = ''
  form.roleCode = ''
  form.status = 1
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  resetForm()
  dialogTitle.value = '编辑角色'
  form.id = row.id
  form.roleName = row.roleName
  form.roleCode = row.roleCode
  form.status = row.status
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该角色？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteRole(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '删除失败')
    }
  }).catch(() => {})
}

// 提交新增/编辑
const handleSubmit = async () => {
  await formRef.value.validate()
  if (form.id) {
    const res = await updateRole({ ...form })
    if (res.data.code === 200) {
      ElMessage.success('更新成功')
      dialogVisible.value = false
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '更新失败')
    }
  } else {
    const res = await addRole({ ...form })
    if (res.data.code === 200) {
      ElMessage.success('新增成功')
      dialogVisible.value = false
      fetchList()
    } else {
      ElMessage.error(res.data.msg || '新增失败')
    }
  }
}

// 打开分配权限对话框
const handleAssign = async (row) => {
  currentRoleId.value = row.id
  currentRoleKey.value = row.roleKey || ''
  checkedMenuIds.value = []
  // 加载菜单树
  const menuRes = await getMenuList()
  if (menuRes.data.code === 200) {
    menuTree.value = filterMenuTree(menuRes.data.data, currentRoleKey.value)
  }
  // 加载角色已有菜单
  const roleMenuRes = await getRoleMenus(row.id)
  if (roleMenuRes.data.code === 200) {
    const allowedIds = new Set(flattenMenuIds(menuTree.value))
    checkedMenuIds.value = (roleMenuRes.data.data || []).filter(id => allowedIds.has(id))
  }
  assignVisible.value = true
}

const flattenMenuIds = (menus) => {
  return menus.flatMap(item => [item.id, ...flattenMenuIds(item.children || [])])
}

// 提交分配权限
const handleAssignSubmit = async () => {
  const checkedKeys = treeRef.value.getCheckedKeys()
  const halfCheckedKeys = treeRef.value.getHalfCheckedKeys()
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  const res = await assignMenus({ roleId: currentRoleId.value, menuIds })
  if (res.data.code === 200) {
    ElMessage.success('分配成功')
    assignVisible.value = false
  } else {
    ElMessage.error(res.data.msg || '分配失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.role-manage {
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
