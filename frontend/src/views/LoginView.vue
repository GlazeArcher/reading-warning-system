<template>
  <div class="login-page">
    <div class="login-shell">
      <div class="shell-top">
        <div class="brand">
          <span class="brand-text">教育数据分析平台</span>
        </div>
      </div>

      <div class="shell-body">
        <div class="visual-panel">
          <div class="visual-mask"></div>
          <img class="visual-image" :src="loginBg" alt="登录插图" />
        </div>

        <div class="form-panel">
          <div class="form-card">
            <div class="form-title-row">
              <div>
                <h2 class="form-title">登录系统平台</h2>
                <p class="form-subtitle">请输入账号信息并选择登录身份</p>
              </div>
            </div>

            <div class="role-tabs">
              <div
                v-for="item in roleOptions"
                :key="item.key"
                class="role-tab"
                :class="{ active: selectedRole === item.key }"
                @click="selectedRole = item.key"
              >
                {{ item.label }}
              </div>
            </div>

            <el-form class="login-form" label-position="top">
              <el-form-item label="账号">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  clearable
                  size="large"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="密码">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  clearable
                  size="large"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <div class="remember-row">
                <el-checkbox v-model="rememberRole">记住角色选择</el-checkbox>
              </div>

              <el-button
                type="primary"
                class="login-btn"
                size="large"
                :loading="loading"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form>
          </div>
        </div>
      </div>

      <div class="shell-footer">
        Copyright © 2026 阅读偏好分析与心理预警系统
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'
import {
  setToken,
  setUser,
  getToken,
  getUser,
  clearAuth,
  normalizeRole,
  getRoleHomePath
} from '@/utils/auth'

// 这里换成你自己的图片路径
import loginBg from '@/assets/login-bg.png'

const router = useRouter()

const loading = ref(false)
const rememberRole = ref(true)

const loginForm = ref({
  username: '',
  password: ''
})

const selectedRole = ref('admin')

const roleOptions = [
  { key: 'admin', label: '管理员登录' },
  { key: 'teacher', label: '教师登录' },
  { key: 'student', label: '学生登录' }
]

const getRoleLabel = (role) => {
  const map = {
    admin: '管理员',
    teacher: '教师',
    student: '学生'
  }
  return map[role] || role
}

const handleLogin = async () => {
  if (!loginForm.value.username.trim() || !loginForm.value.password.trim()) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  loading.value = true

  try {
    const res = await login({
      username: loginForm.value.username,
      password: loginForm.value.password
    })

    const token = res.data.token
    const user = res.data.user
    const userRole = normalizeRole(user.role)

    if (userRole !== selectedRole.value) {
      ElMessage.error(`身份选择错误，当前账号角色为：${getRoleLabel(userRole)}`)
      clearAuth()
      return
    }

    const normalizedUser = {
      ...user,
      role: userRole
    }

    setToken(token)
    setUser(normalizedUser)
    localStorage.setItem('role', userRole)
    localStorage.setItem('name', user.realName || user.username || '用户')

    if (rememberRole.value) {
      localStorage.setItem('rememberRole', selectedRole.value)
    } else {
      localStorage.removeItem('rememberRole')
    }

    ElMessage.success(`欢迎 ${user.realName || user.username}，${getRoleLabel(user.role)}`)
    router.push(getRoleHomePath(userRole))
  } catch (error) {
    console.error('登录失败：', error)
  } finally {
    loading.value = false
  }
}

watch(selectedRole, (val) => {
  if (rememberRole.value) {
    localStorage.setItem('rememberRole', val)
  }
})

watch(rememberRole, (val) => {
  if (val) {
    localStorage.setItem('rememberRole', selectedRole.value)
  } else {
    localStorage.removeItem('rememberRole')
  }
})

onMounted(() => {
  const rememberedRole = localStorage.getItem('rememberRole')
  if (rememberedRole) {
    selectedRole.value = rememberedRole
    rememberRole.value = true
  }

  const token = getToken()
  const user = getUser()
  if (token && user) {
    router.push('/home')
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #dfeafb 0%, #edf3fb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
}

.login-shell {
  width: 100%;
  max-width: 1460px;
  min-height: 820px;
  background: #ffffff;
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 18px 60px rgba(47, 84, 235, 0.12);
  display: flex;
  flex-direction: column;
}

.shell-top {
  height: 72px;
  border-bottom: 1px solid #eef2f6;
  display: flex;
  align-items: center;
  padding: 0 34px;
  box-sizing: border-box;
  background: #ffffff;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-logo {
  font-size: 22px;
}

.brand-text {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
  letter-spacing: 0.5px;
}

.shell-body {
  flex: 1;
  display: flex;
  min-height: 0;
}

.visual-panel {
  flex: 1.3;
  position: relative;
  background: linear-gradient(135deg, #eef4ff 0%, #f7faff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.visual-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(135deg, rgba(79, 124, 255, 0.06), rgba(47, 84, 235, 0.03)),
    radial-gradient(circle at 20% 20%, rgba(79, 124, 255, 0.08), transparent 35%),
    radial-gradient(circle at 80% 70%, rgba(79, 124, 255, 0.08), transparent 35%);
}

.visual-image {
  position: relative;
  z-index: 1;
  width: 84%;
  max-width: 760px;
  object-fit: contain;
  filter: drop-shadow(0 10px 24px rgba(47, 84, 235, 0.08));
}

.form-panel {
  width: 520px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 44px;
  box-sizing: border-box;
}

.form-card {
  width: 100%;
  max-width: 390px;
}

.form-title-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 30px;
}

.title-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #2f54eb, #4f7cff);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  box-shadow: 0 8px 18px rgba(47, 84, 235, 0.22);
}

.form-title {
  margin: 0;
  font-size: 34px;
  font-weight: 800;
  color: #1f2d3d;
  line-height: 1.1;
}

.form-subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: #8a94a6;
}

.role-tabs {
  display: flex;
  gap: 28px;
  margin-bottom: 26px;
  border-bottom: 1px solid #eef2f6;
}

.role-tab {
  position: relative;
  padding: 0 0 14px;
  font-size: 15px;
  color: #7a8599;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.role-tab.active {
  color: #2f54eb;
  font-weight: 700;
}

.role-tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 3px;
  background: linear-gradient(90deg, #2f54eb, #4f7cff);
  border-radius: 999px;
}

.login-form :deep(.el-form-item__label) {
  font-size: 15px;
  font-weight: 600;
  color: #2b3a4b;
}

.login-form :deep(.el-input__wrapper) {
  min-height: 48px;
  border-radius: 10px;
  box-shadow: 0 0 0 1px #dce4f0 inset !important;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f7cff inset !important;
}

.remember-row {
  margin: 6px 0 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #2f54eb, #4f7cff);
  border: none;
  box-shadow: 0 10px 22px rgba(47, 84, 235, 0.22);
}

.login-btn:hover {
  background: linear-gradient(135deg, #2947cf, #4672f0);
}

.login-tip {
  margin-top: 18px;
  text-align: center;
  color: #8a94a6;
  font-size: 13px;
}

.shell-footer {
  height: 52px;
  border-top: 1px solid #eef2f6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #a0a8b8;
  font-size: 13px;
  background: #ffffff;
}

@media (max-width: 1180px) {
  .login-shell {
    min-height: auto;
  }

  .shell-body {
    flex-direction: column;
  }

  .visual-panel {
    min-height: 320px;
  }

  .form-panel {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .login-page {
    padding: 12px;
  }

  .shell-top {
    padding: 0 20px;
  }

  .brand-text {
    font-size: 18px;
  }

  .form-panel {
    padding: 28px 20px;
  }

  .form-title {
    font-size: 26px;
  }

  .role-tabs {
    gap: 18px;
    overflow-x: auto;
  }
}
</style>
