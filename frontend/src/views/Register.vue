<template>
  <div class="register-container">
    <div class="register-grid"></div>
    <div class="register-shell">
      <section class="register-intro">
        <div class="intro-badge">Student Onboarding</div>
        <h1>论文流程从规范注册开始</h1>
        <p>请按学籍信息完成学生账号登记，系统将基于学院、专业和班级自动接入后续选题与论文管理流程。</p>
        <ul class="intro-list">
          <li>统一接入学院与专业基础数据</li>
          <li>支持后续选题、文档与答辩业务联动</li>
          <li>注册成功后可直接使用学生角色登录</li>
        </ul>
      </section>

      <section class="register-card">
        <div class="register-header">
          <div class="register-icon-wrap">
            <el-icon :size="30" color="#1a3c6e"><Management /></el-icon>
          </div>
          <div>
            <h2>学生注册</h2>
            <p class="register-subtitle">填写基础学籍信息后即可进入论文管理流程</p>
          </div>
        </div>
        <el-form :model="form" :rules="rules" ref="formRef" class="register-form" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择学院" style="width: 100%" @change="onCollegeChange" filterable>
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%" filterable>
            <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">注 册</el-button>
        </el-form-item>
        </el-form>
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="link">返回登录</router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { getAllColleges, getMajorsByCollege } from '@/api/basedata'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const colleges = ref([])
const majors = ref([])

const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  roleId: 3,
  studentNo: '',
  collegeId: null,
  majorId: null,
  className: '',
  phone: '',
  email: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }]
}

const onCollegeChange = async (val) => {
  form.value.majorId = null
  if (val) {
    try {
      const res = await getMajorsByCollege(val)
      if (res.data.code === 200) {
        majors.value = res.data.data || []
      }
    } catch (e) {
      console.error(e)
    }
  } else {
    majors.value = []
  }
}

const loadColleges = async () => {
  try {
    const res = await getAllColleges()
    if (res.data.code === 200) {
      colleges.value = res.data.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

const handleRegister = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const data = { ...form.value }
    delete data.confirmPassword
    const res = await register(data)
    if (res.data.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.data.message || res.data.msg || '注册失败')
    }
  } catch (e) {
    if (e !== false) {
      ElMessage.error(e?.message || '注册失败，请检查网络')
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadColleges()
})
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 28px;
  background:
    radial-gradient(circle at right top, rgba(138, 176, 222, 0.26), transparent 28%),
    linear-gradient(145deg, #102742 0%, #17365f 45%, #245184 100%);
  overflow: hidden;
}
.register-grid {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background:
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 32px 32px;
}
.register-shell {
  width: min(1180px, 100%);
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 28px 80px rgba(7, 20, 39, 0.35);
  backdrop-filter: blur(12px);
  position: relative;
  z-index: 1;
}
.register-intro {
  padding: 48px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background:
    linear-gradient(160deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.02));
}
.intro-badge {
  display: inline-flex;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  font-size: 12px;
  letter-spacing: 1px;
  text-transform: uppercase;
}
.register-intro h1 {
  margin: 24px 0 14px;
  font-size: 38px;
  line-height: 1.25;
}
.register-intro p {
  margin: 0;
  font-size: 15px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.82);
}
.intro-list {
  margin: 28px 0 0;
  padding-left: 18px;
  color: rgba(255, 255, 255, 0.88);
  line-height: 2;
}
.register-card {
  padding: 42px 38px 26px;
  background: rgba(248, 251, 255, 0.97);
}
.register-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 22px;
}
.register-icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 18px;
  background: linear-gradient(135deg, #eaf2fb, #d7e6f7);
  display: flex;
  align-items: center;
  justify-content: center;
}
.register-header h2 {
  margin: 0 0 6px;
  color: #1a3c6e;
  font-size: 26px;
  letter-spacing: 1px;
}
.register-subtitle {
  margin: 0;
  font-size: 13px;
  color: #6b7a90;
}
.register-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #183a68, #2c5d97);
  border: none;
  border-radius: 14px;
  letter-spacing: 4px;
}
.register-btn:hover {
  background: linear-gradient(135deg, #21497c, #376ca9);
}
.register-footer {
  text-align: center;
  margin-top: 10px;
  font-size: 13px;
  color: #75859c;
}
.link {
  color: #1a3c6e;
  text-decoration: none;
  margin-left: 6px;
  font-weight: 600;
}
.link:hover {
  text-decoration: underline;
}

@media (max-width: 1024px) {
  .register-shell {
    grid-template-columns: 1fr;
  }

  .register-intro {
    padding: 32px;
  }

  .register-card {
    padding: 30px 24px 22px;
  }
}
</style>
