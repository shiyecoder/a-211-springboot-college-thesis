<template>
  <div class="menu-manage">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd(null)">新增顶级菜单</el-button>
          <el-button @click="toggleExpand">{{ allExpanded ? '全部折叠' : '全部展开' }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table
        :data="menuTree"
        v-loading="loading"
        row-key="id"
        :default-expand-all="allExpanded"
        :tree-props="{ children: 'children' }"
        border
        ref="tableRef"
      >
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleAdd(row)">新增子菜单</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" placeholder="无（顶级菜单）" clearable style="width: 100%">
            <el-option label="无（顶级菜单）" :value="0" />
            <template v-for="item in flatMenus" :key="item.id">
              <el-option :label="item.label" :value="item.id" />
            </template>
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由路径，如 /user" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="组件路径（可选）" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="图标名称（可选）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'

const menuTree = ref([])
const loading = ref(false)
const allExpanded = ref(true)
const tableRef = ref(null)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({
  id: undefined,
  parentId: 0,
  menuName: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

const flatMenus = computed(() => {
  const result = []
  const flatten = (menus, prefix = '') => {
    menus.forEach(m => {
      const label = prefix ? `${prefix} / ${m.menuName || m.name}` : (m.menuName || m.name)
      if (m.menuName !== '菜单管理') {
        result.push({ id: m.id, label })
      }
      if (m.children && m.children.length) {
        flatten(m.children, label)
      }
    })
  }
  flatten(menuTree.value)
  return result
})

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMenuList()
    if (res.data.code === 200) {
      menuTree.value = filterMenuManage(res.data.data || [])
    }
  } finally {
    loading.value = false
  }
}

const filterMenuManage = (menus) => {
  return menus.filter(m => m.menuName !== '菜单管理' && m.name !== '菜单管理').map(m => ({
    ...m,
    children: m.children ? filterMenuManage(m.children) : []
  }))
}

const toggleExpand = () => {
  allExpanded.value = !allExpanded.value
  fetchList()
}

const resetForm = () => {
  form.value = {
    id: undefined,
    parentId: 0,
    menuName: '',
    path: '',
    component: '',
    icon: '',
    sortOrder: 0,
    status: 1
  }
}

const handleAdd = (parent) => {
  resetForm()
  if (parent) {
    form.value.parentId = parent.id
  }
  dialogTitle.value = parent ? '新增子菜单' : '新增顶级菜单'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = {
    id: row.id,
    parentId: row.parentId || 0,
    menuName: row.menuName || row.name,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sortOrder: row.sortOrder || 0,
    status: row.status ?? 1
  }
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const apiFn = form.value.id ? updateMenu : addMenu
  const res = await apiFn(form.value)
  if (res.data.code === 200) {
    ElMessage.success(form.value.id ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchList()
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除菜单"${row.menuName || row.name}"？子菜单也会一并删除。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteMenu(row.id)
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
.menu-manage {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
</style>
