<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo-container">
        <img src="" alt="" class="logo-icon" v-if="false" />
        <el-icon :size="24" color="#fff"><Management /></el-icon>
        <span v-show="!isCollapse" class="logo-text">论文管理系统</span>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          background-color="#1a3c6e"
          text-color="#b0cce8"
          active-text-color="#ffffff"
          router
          :collapse-transition="false"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in filterChildren(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon v-if="child.icon"><component :is="child.icon" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 无子菜单 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse" :size="20">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentMenuName">{{ currentMenuName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="420px" :close-on-click-modal="false">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="85px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getCurrentMenus } from '@/api/menu'
import { updatePassword } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const menus = ref([])
const passwordVisible = ref(false)
const passwordFormRef = ref(null)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const resolveUploadUrl = (filePath) => {
  if (!filePath) return ''
  return filePath.startsWith('/upload/') ? filePath : `/upload/${filePath}`
}

// 计算头像URL
const avatarUrl = computed(() => {
  return resolveUploadUrl(userStore.avatar)
})

const hiddenMenuNames = ['菜单管理', '分配菜单']

// 当前激活菜单
const activeMenu = computed(() => route.path)

// 当前菜单名称 - 用于面包屑
const currentMenuName = computed(() => {
  const path = route.path
  for (const menu of menus.value) {
    if (menu.path === path) return menu.name
    if (menu.children) {
      for (const child of menu.children) {
        if (child.path === path) return child.name
      }
    }
  }
  return ''
})

// 过滤菜单 - 隐藏菜单管理
const filteredMenus = computed(() => {
  return menus.value.filter(m => !hiddenMenuNames.includes(m.name))
})

// 过滤子菜单 - 隐藏菜单管理
const filterChildren = (children) => {
  return children.filter(c => !hiddenMenuNames.includes(c.name))
}

// 密码验证规则
const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 加载菜单
const loadMenus = async () => {
  try {
    const res = await getCurrentMenus()
    if (res.data.code === 200) {
      menus.value = res.data.data || []
      userStore.setMenus(menus.value)
    }
  } catch (e) {
    console.error('加载菜单失败', e)
  }
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    await userStore.fetchUserInfo()
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

// 顶部下拉命令
const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'password') {
    passwordVisible.value = true
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}

// 提交修改密码
const submitPassword = async () => {
  try {
    await passwordFormRef.value.validate()
    const res = await updatePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    if (res.data.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      passwordVisible.value = false
      userStore.logout()
      router.push('/login')
    } else {
      ElMessage.error(res.data.message || res.data.msg || '修改失败')
    }
  } catch (e) {
    if (e !== false) console.error(e)
  }
}

onMounted(() => {
  loadMenus()
  loadUserInfo()
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background-color: #1a3c6e;
  transition: width 0.3s;
  overflow: hidden;
}
.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background-color: #122c52;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}
.logo-text {
  font-size: 15px;
  letter-spacing: 2px;
}
.layout-aside :deep(.el-menu) {
  border-right: none;
}
.layout-aside :deep(.el-menu-item.is-active) {
  background-color: rgba(255, 255, 255, 0.15) !important;
}
.layout-aside :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.08) !important;
}
.layout-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e8edf2;
  background-color: #fff;
  padding: 0 20px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}
.collapse-btn {
  cursor: pointer;
  color: #555;
}
.collapse-btn:hover {
  color: #1a3c6e;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #555;
}
.user-info:hover {
  color: #1a3c6e;
}
.username {
  font-size: 14px;
}
.layout-main {
  background-color: #f5f7fa;
  padding: 15px;
  overflow-y: auto;
}
</style>
