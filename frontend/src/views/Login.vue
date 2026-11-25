<template>
  <div class="login-container">
    <div class="login-bg-grid"></div>
    <div class="login-shell">
      <section class="login-brand-panel">
        <div class="brand-badge">Graduation Thesis Platform</div>
        <h1>高校毕业论文管理系统</h1>
        <p class="brand-desc">覆盖选题申报、文档提交、查重审核、答辩管理的完整毕业设计流程。</p>
        <div class="brand-highlights">
          <div class="highlight-item">
            <span class="highlight-label">流程管理</span>
            <strong>选题到答辩</strong>
          </div>
          <div class="highlight-item">
            <span class="highlight-label">角色协同</span>
            <strong>管理员 / 教师 / 学生</strong>
          </div>
          <div class="highlight-item">
            <span class="highlight-label">数据支撑</span>
            <strong>统计看板与过程留痕</strong>
          </div>
        </div>
      </section>

      <section class="login-card">
        <div class="login-header">
          <div class="login-icon-wrap">
            <el-icon :size="30" color="#1a3c6e"><Management /></el-icon>
          </div>
          <div>
            <h2>系统登录</h2>
            <p>请输入账号信息进入工作台</p>
          </div>
        </div>
        <div class="login-tip">默认测试账号可使用管理员、教师和学生三类角色进行验证。</div>
        <el-form :model="loginForm" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" prefix-icon="User" placeholder="请输入用户名" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" prefix-icon="Lock" type="password" show-password placeholder="请输入密码" size="large" @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register" class="link">学生注册</router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await login(loginForm.value)
    if (res.data.code === 200) {
      const { token, user } = res.data.data || {}
      if (!token) {
        throw new Error('登录返回缺少 token')
      }
      userStore.setTokenAction(token)
      userStore.setUserInfoAction(user)
      ElMessage.success('登录成功')
      router.push('/home')
    } else {
      ElMessage.error(res.data.message || res.data.msg || '登录失败')
    }
  } catch (e) {
    if (e !== false) {
      ElMessage.error(e?.message || '登录失败，请检查网络')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 32px;
  background:
    radial-gradient(circle at top left, rgba(112, 162, 219, 0.28), transparent 30%),
    linear-gradient(135deg, #0f2647 0%, #1a3c6e 45%, #244f86 100%);
  overflow: hidden;
}
.login-bg-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 36px 36px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.9), transparent);
}
.login-shell {
  width: min(1120px, 100%);
  min-height: 680px;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 28px;
  backdrop-filter: blur(12px);
  overflow: hidden;
  position: relative;
  z-index: 1;
  box-shadow: 0 28px 80px rgba(7, 20, 39, 0.35);
}
.login-brand-panel {
  padding: 56px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background:
    linear-gradient(160deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.02)),
    radial-gradient(circle at 80% 20%, rgba(138, 176, 222, 0.25), transparent 22%);
}
.brand-badge {
  display: inline-flex;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12px;
  letter-spacing: 1px;
  text-transform: uppercase;
}
.login-brand-panel h1 {
  margin: 24px 0 14px;
  font-size: 42px;
  line-height: 1.2;
  letter-spacing: 2px;
}
.brand-desc {
  max-width: 520px;
  margin: 0;
  font-size: 16px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.82);
}
.brand-highlights {
  margin-top: 36px;
  display: grid;
  gap: 14px;
}
.highlight-item {
  padding: 18px 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.highlight-label {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 6px;
  letter-spacing: 1px;
}
.highlight-item strong {
  font-size: 16px;
  font-weight: 600;
}
.login-card {
  padding: 56px 44px;
  background: rgba(248, 251, 255, 0.96);
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.login-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}
.login-icon-wrap {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  background: linear-gradient(135deg, #eaf2fb, #d7e6f7);
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-header h2 {
  margin: 0 0 6px;
  color: #1a3c6e;
  font-size: 28px;
  letter-spacing: 1px;
}
.login-header p {
  margin: 0;
  color: #6c7c93;
  font-size: 14px;
}
.login-tip {
  margin-bottom: 26px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #eef5fc;
  color: #58708f;
  font-size: 13px;
  line-height: 1.7;
}
.login-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #183a68, #2c5d97);
  border: none;
  border-radius: 14px;
  font-size: 15px;
  letter-spacing: 4px;
}
.login-btn:hover {
  background: linear-gradient(135deg, #21497c, #376ca9);
}
.login-footer {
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

@media (max-width: 980px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .login-brand-panel {
    padding: 32px;
  }

  .login-card {
    padding: 32px 24px;
  }
}
</style>
