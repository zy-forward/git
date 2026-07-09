import { createRouter, createWebHistory } from 'vue-router'
import { isAuthenticated, isAdmin, isGuest } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/mysurveys',
    name: 'MySurveys',
    component: () => import('@/views/MySurveys.vue'),
    meta: { title: '问卷列表', requiresAuth: true, allowGuest: true }
  },
  {
    path: '/designer/:id',
    name: 'Designer',
    component: () => import('@/views/SurveyDesigner.vue'),
    meta: { title: '问卷设计器', requiresAuth: true }
  },
  {
    path: '/publish/:id',
    name: 'Publish',
    component: () => import('@/views/PublishShare.vue'),
    meta: { title: '发布分享', requiresAuth: true }
  },
  {
    path: '/fill/:id',
    name: 'Fill',
    component: () => import('@/views/FillSurvey.vue'),
    meta: { title: '问卷填写', allowGuest: true }
  },
  {
    path: '/success',
    name: 'Success',
    component: () => import('@/views/SubmitSuccess.vue'),
    meta: { title: '提交成功', allowGuest: true }
  },
  {
    path: '/statistics/:id',
    name: 'Statistics',
    component: () => import('@/views/Statistics.vue'),
    meta: { title: '结果统计', requiresAuth: true }
  },
  {
    path: '/answers/:id',
    name: 'Answers',
    component: () => import('@/views/AnswerList.vue'),
    meta: { title: '答卷明细', requiresAuth: true }
  },
  {
    path: '/answer/:id',
    name: 'AnswerDetail',
    component: () => import('@/views/AnswerDetail.vue'),
    meta: { title: '答卷详情', requiresAuth: true }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/About.vue'),
    meta: { title: '关于' }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/Admin.vue'),
    meta: { title: '后台管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/',
    redirect: '/mysurveys'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 问卷调查系统` : '问卷调查系统'

  if (to.meta.requiresAuth && !isAuthenticated()) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  // 游客只能访问允许的页面（问卷列表+填写页+提交成功页+关于页）
  if (isGuest() && to.meta.requiresAuth && !to.meta.allowGuest) {
    next({ name: 'MySurveys' })
    return
  }

  if (to.meta.requiresAdmin && !isAdmin()) {
    next({ name: 'MySurveys' })
    return
  }

  next()
})

export default router
