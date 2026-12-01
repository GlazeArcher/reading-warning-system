<template>
  <div class="layout-page">
    <el-container class="layout-container">
      <el-aside class="sidebar" width="220px">
        <div class="logo-wrap">
          <div class="logo-title">阅读预警系统</div>
          <div class="logo-subtitle">Reading Warning System</div>
        </div>

        <el-menu
          :default-active="activeMenu"
          class="menu"
          router
          unique-opened
        >
          <el-menu-item
            v-for="item in menuList"
            :key="item.path"
            :index="item.path"
          >
            <el-icon>
              <component :is="item.icon" />
            </el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header class="header">
          <div class="header-left">
            <div class="header-title">{{ pageTitle }}</div>
            <div class="header-desc">
              基于阅读行为挖掘的学生画像与心理状态预警平台
            </div>
          </div>

          <div class="header-right">
            <el-tag type="primary" effect="plain" class="role-tag">
              {{ roleText }}
            </el-tag>

            <el-dropdown @command="handleCommand">
              <div class="user-wrap">
                <el-avatar :size="36" class="user-avatar">
                  {{ avatarText }}
                </el-avatar>

                <div class="user-info">
                  <div class="user-name">{{ currentUser.name || '用户' }}</div>
                  <div class="user-role">{{ roleText }}</div>
                </div>

                <el-icon class="dropdown-icon">
                  <ArrowDown />
                </el-icon>
              </div>

              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    个人信息
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House,
  User,
  Reading,
  Tickets,
  DataAnalysis,
  Warning,
  Star,
  ChatDotRound,
  ArrowDown
} from '@element-plus/icons-vue'

import { getCurrentUser } from '@/api/user'
import { clearAuth, getUser } from '@/utils/auth'

const router = useRouter()
const route = useRoute()

const currentUser = reactive({
  id: '',
  name: '',
  username: '',
  role: ''
})

const normalizeRole = (role) => {
  return String(role || '')
    .replace('ROLE_', '')
    .toLowerCase()
}

const getRoleHomePath = (role) => {
  const r = normalizeRole(role)

  if (r === 'student') {
    return '/student-home'
  }

  return '/home'
}

const roleTextMap = {
  admin: '管理员',
  teacher: '教师',
  student: '学生'
}

const menuRole = computed(() => {
  return normalizeRole(currentUser.role || localStorage.getItem('role'))
})

const menuList = computed(() => {
  const role = menuRole.value

  if (role === 'student') {
    return [
      { path: '/student-home', title: '学生首页', icon: House },
      { path: '/my-profile', title: '阅读画像', icon: DataAnalysis },
      { path: '/recommend', title: '图书推荐', icon: Star },
      { path: '/fastgpt', title: 'AI阅读助手', icon: ChatDotRound }
    ]
  }

  if (role === 'teacher') {
    return [
      { path: '/home', title: '教师工作台', icon: House },
      { path: '/student', title: '班级学生', icon: User },
      { path: '/analysis', title: '阅读分析', icon: DataAnalysis },
      { path: '/warning', title: '预警中心', icon: Warning },
      { path: '/recommend', title: '个性化推荐', icon: Star },
      { path: '/fastgpt', title: 'AI阅读助手', icon: ChatDotRound }
    ]
  }

  return [
    { path: '/home', title: '首页总览', icon: House },
    { path: '/student', title: '学生管理', icon: User },
    { path: '/book', title: '图书管理', icon: Reading },
    { path: '/borrow', title: '借阅管理', icon: Tickets },
    { path: '/analysis', title: '阅读分析', icon: DataAnalysis },
    { path: '/warning', title: '预警中心', icon: Warning },
    { path: '/recommend', title: '个性化推荐', icon: Star },
    { path: '/fastgpt', title: 'AI阅读助手', icon: ChatDotRound }
  ]
})

const activeMenu = computed(() => {
  const path = route.path

  const hit = menuList.value.find((item) => {
    return path === item.path || path.startsWith(`${item.path}/`)
  })

  return hit?.path || getRoleHomePath(menuRole.value)
})

const pageTitle = computed(() => {
  const hit = menuList.value.find((item) => item.path === activeMenu.value)
  return hit?.title || '阅读预警系统'
})

const roleText = computed(() => {
  return roleTextMap[menuRole.value] || '用户'
})

const avatarText = computed(() => {
  const name = currentUser.name || currentUser.username || 'U'
  return String(name).substring(0, 1).toUpperCase()
})

const loadLocalUser = () => {
  const localUser = getUser() || {}

  currentUser.id = localUser.id || ''
  currentUser.username = localUser.username || ''
  currentUser.name =
    localUser.realName ||
    localUser.name ||
    localStorage.getItem('name') ||
    localUser.username ||
    '用户'

  currentUser.role =
    normalizeRole(localUser.role || localStorage.getItem('role')) || ''
}

const loadCurrentUser = async () => {
  loadLocalUser()

  try {
    const res = await getCurrentUser()
    const data = res.data || {}

    currentUser.id = data.id || currentUser.id
    currentUser.username = data.username || currentUser.username
    currentUser.name =
      data.realName ||
      data.name ||
      data.username ||
      currentUser.name ||
      '用户'
    currentUser.role = normalizeRole(data.role || currentUser.role)

    localStorage.setItem('role', currentUser.role)
    localStorage.setItem('name', currentUser.name)
  } catch {
    // 如果 /user/me 失败，不影响页面显示，继续使用 localStorage 里的用户信息
    loadLocalUser()
  }
}

const handleCommand = async (command) => {
  if (command === 'profile') {
    if (menuRole.value === 'student') {
      router.push('/my-profile')
      return
    }

    ElMessage.info('个人信息功能可后续继续扩展')
    return
  }

  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确认退出当前登录账号吗？', '提示', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      })

      clearAuth()
      localStorage.removeItem('role')
      localStorage.removeItem('name')
      localStorage.removeItem('rememberRole')

      ElMessage.success('已退出登录')
      router.replace('/login')
    } catch {
      // 用户取消退出，不处理
    }
  }
}

onMounted(() => {
  loadCurrentUser()
})
</script>

<style scoped>
.layout-page {
  width: 100%;
  min-height: 100vh;
  background: #f5f7fb;
}

.layout-container {
  min-height: 100vh;
}

.sidebar {
  background: linear-gradient(180deg, #2f54eb 0%, #1d39c4 100%);
  color: #fff;
  box-shadow: 2px 0 12px rgba(31, 45, 61, 0.08);
}

.logo-wrap {
  padding: 24px 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.logo-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.logo-subtitle {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.72);
}

.menu {
  border-right: none;
  background: transparent;
  margin-top: 10px;
}

.menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.88);
  margin: 6px 12px;
  border-radius: 10px;
  height: 46px;
}

.menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  font-weight: 600;
}

.header {
  height: 72px;
  background: #fff;
  border-bottom: 1px solid #eef1f6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px;
}

.header-left {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.header-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.role-tag {
  border-radius: 999px;
}

.user-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.user-wrap:hover {
  background: #f5f7fb;
}

.user-avatar {
  background: #2f54eb;
  color: #fff;
  font-weight: 700;
}

.user-info {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.user-role {
  margin-top: 2px;
  font-size: 12px;
  color: #909399;
}

.dropdown-icon {
  color: #909399;
}

.main {
  background: #f5f7fb;
  padding: 18px;
}
</style>
