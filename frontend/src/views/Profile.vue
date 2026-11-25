<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧头像区域 -->
      <el-col :span="8">
        <el-card shadow="never" class="avatar-card">
          <div class="avatar-wrap">
            <el-avatar :size="120" :src="avatarUrl">
              <span style="font-size: 40px">{{ userInfo?.realName?.charAt(0) || '?' }}</span>
            </el-avatar>
            <div class="avatar-upload">
              <el-upload
                :action="'/api/file/uploadAvatar'"
                :headers="uploadHeaders"
                :show-file-list="false"
                accept=".jpg,.jpeg,.png,.gif"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
              >
                <el-button type="primary" size="small">更换头像</el-button>
              </el-upload>
            </div>
          </div>
          <div class="user-info-brief">
            <h3>{{ userInfo?.realName || userInfo?.username }}</h3>
            <p>{{ roleName }}</p>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧信息表单 -->
      <el-col :span="16">
        <el-card shadow="never" class="info-card">
          <template #header>
            <span class="card-title">个人信息</span>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="用户名">
              <el-input :value="userInfo?.username" disabled />
            </el-form-item>
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="角色">
              <el-input :value="roleName" disabled />
            </el-form-item>
            <el-form-item label="学院">
              <el-input :value="userInfo?.collegeName" disabled />
            </el-form-item>
            <el-form-item label="专业" v-if="isStudent">
              <el-input :value="userInfo?.majorName" disabled />
            </el-form-item>

            <!-- 学生额外字段 -->
            <template v-if="isStudent">
              <el-form-item label="学号">
                <el-input :value="userInfo?.studentNo" disabled />
              </el-form-item>
              <el-form-item label="班级" prop="className">
                <el-input v-model="form.className" placeholder="请输入班级" />
              </el-form-item>
            </template>

            <!-- 教师额外字段 -->
            <template v-if="isTeacher">
              <el-form-item label="工号">
                <el-input :value="userInfo?.teacherNo" disabled />
              </el-form-item>
              <el-form-item label="职称" prop="title">
                <el-input v-model="form.title" placeholder="请输入职称" />
              </el-form-item>
              <el-form-item label="研究方向" prop="direction">
                <el-input v-model="form.direction" placeholder="请输入研究方向" />
              </el-form-item>
            </template>

            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { updateAvatar, updateProfile } from '@/api/user'
import { useUserStore } from '@/store/user'
import { getToken } from '@/utils/auth'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const isStudent = computed(() => userInfo.value?.roleId === 3)
const isTeacher = computed(() => userInfo.value?.roleId === 2)

const roleName = computed(() => {
  const map = { 1: '管理员', 2: '教师', 3: '学生' }
  return map[userInfo.value?.roleId] || '未知'
})

const resolveUploadUrl = (filePath) => {
  if (!filePath) return ''
  return filePath.startsWith('/upload/') ? filePath : `/upload/${filePath}`
}

const avatarUrl = computed(() => {
  return resolveUploadUrl(userInfo.value?.avatar)
})

const uploadHeaders = computed(() => ({
  Authorization: getToken()
}))

const formRef = ref(null)
const form = reactive({
  realName: '',
  phone: '',
  email: '',
  className: '',
  title: '',
  direction: ''
})

const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const initForm = () => {
  const info = userInfo.value
  if (info) {
    form.realName = info.realName || ''
    form.phone = info.phone || ''
    form.email = info.email || ''
    form.className = info.className || ''
    form.title = info.title || ''
    form.direction = info.direction || ''
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF 格式的图片')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarName = response.data
    const res = await updateAvatar({ avatar: avatarName })
    if (res.data.code === 200) {
      userStore.updateAvatar(avatarName)
      ElMessage.success('头像更新成功')
    } else {
      ElMessage.error(res.data.message || res.data.msg || '头像更新失败')
    }
  } else {
    ElMessage.error(response.message || response.msg || '上传失败')
  }
}

const handleSave = async () => {
  await formRef.value.validate()
  const data = {
    realName: form.realName,
    phone: form.phone,
    email: form.email
  }
  if (isStudent.value) {
    data.className = form.className
  }
  if (isTeacher.value) {
    data.title = form.title
    data.direction = form.direction
  }
  const res = await updateProfile(data)
  if (res.data.code === 200) {
    ElMessage.success('保存成功')
    await userStore.fetchUserInfo()
  } else {
    ElMessage.error(res.data.message || res.data.msg || '保存失败')
  }
}

onMounted(async () => {
  if (!userInfo.value || !userInfo.value.id) {
    await userStore.fetchUserInfo()
  }
  initForm()
})
</script>

<style scoped>
.profile-page {
  padding: 20px;
}
.avatar-card {
  text-align: center;
}
.avatar-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 20px 0;
}
.avatar-upload {
  margin-top: 8px;
}
.user-info-brief {
  padding: 10px 0;
}
.user-info-brief h3 {
  margin: 0 0 8px;
  color: #1a3c6e;
  font-size: 18px;
}
.user-info-brief p {
  margin: 0;
  color: #999;
  font-size: 14px;
}
.info-card {
  min-height: 400px;
}
.card-title {
  font-size: 16px;
  font-weight: bold;
  color: #1a3c6e;
}
</style>
