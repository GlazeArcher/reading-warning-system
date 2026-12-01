import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getToken, getUser, normalizeRole, getRoleHomePath } from '../utils/auth'
import LoginView from '../views/LoginView.vue'
import LayoutView from '../layout/LayoutView.vue'
import HomeView from '../views/dashboard/HomeView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/',
      component: LayoutView,
      children: [
        {
          path: 'home',
          name: 'home',
          component: HomeView,
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'student-home',
          name: 'studentHome',
          component: () => import('../views/student/StudentHomeView.vue'),
          meta: { roles: ['student'] }
        },
        {
          path: 'my-profile',
          name: 'myProfile',
          component: () => import('../views/student/StudentProfileView.vue'),
          meta: { roles: ['student'] }
        },
        {
          path: 'student',
          name: 'student',
          component: () => import('../views/student/StudentManageView.vue'),
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'book',
          name: 'book',
          component: () => import('../views/book/BookManageView.vue'),
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'borrow',
          name: 'borrow',
          component: () => import('../views/borrow/BorrowManageView.vue'),
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'analysis',
          name: 'analysis',
          component: () => import('../views/analysis/AnalysisView.vue'),
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'warning',
          name: 'warning',
          component: () => import('../views/warning/WarningCenterView.vue'),
          meta: { roles: ['admin', 'teacher'] }
        },
        {
          path: 'recommend',
          name: 'recommend',
          component: () => import('../views/recommend/RecommendView.vue'),
          meta: { roles: ['admin', 'teacher', 'student'] }
        },
        {
          path: '/fastgpt',
          name: 'FastGpt',
          component: () => import('../views/fastgpt/FastGptView.vue'),
          meta: {
            title: 'AI阅读助手'
          }
        }
      ]
    }
  ]
})

const whiteList = ['/login']

router.beforeEach((to) => {
  const token = getToken()
  const user = getUser()

  if (!token) {
    if (whiteList.includes(to.path)) {
      return true
    }
    return '/login'
  }

  const userRole = normalizeRole(user?.role || localStorage.getItem('role'))

  if (to.path === '/login') {
    return getRoleHomePath(userRole)
  }

  const roles = to.meta?.roles
  if (roles && !roles.includes(userRole)) {
    ElMessage.error('无权限访问该页面')
    return getRoleHomePath(userRole)
  }

  return true
})

export default router
