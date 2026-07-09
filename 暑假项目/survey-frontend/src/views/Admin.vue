<template>
  <div class="admin-layout">
    <!-- 左侧导航栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:22px;height:22px">
            <path d="M12 2L2 7l10 5 10-5-10-5z"/>
            <path d="M2 17l10 5 10-5"/>
            <path d="M2 12l10 5 10-5"/>
          </svg>
        </div>
        <span class="logo-text">后台管理</span>
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in navItems"
          :key="item.key"
          class="nav-item"
          :class="{ active: activeTab === item.key }"
          @click="activeTab = item.key"
        >
          <el-icon :size="18"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="nav-item" @click="goBack">
          <el-icon :size="18"><ArrowLeft /></el-icon>
          <span>返回首页</span>
        </div>
      </div>
    </aside>

    <!-- 右侧内容区 -->
    <main class="admin-main">
      <!-- 顶部欢迎栏 -->
      <div class="admin-topbar">
        <div class="topbar-left">
          <h2 class="topbar-title">{{ currentNavLabel }}</h2>
          <span class="topbar-desc">{{ currentNavDesc }}</span>
        </div>
        <div class="topbar-right">
          <div class="admin-badge">
            <el-icon :size="16"><User /></el-icon>
            <span>管理员</span>
          </div>
        </div>
      </div>

      <!-- 面板内容区（带过渡动画） -->
      <transition name="tab-fade" mode="out-in">
      <div :key="activeTab">

      <!-- Dashboard 面板 -->
      <div v-if="activeTab === 'dashboard'" class="tab-content">
        <!-- 统计卡片 -->
        <div class="stat-cards">
          <div class="stat-card" v-for="(card, idx) in statCards" :key="idx">
            <div class="stat-card-inner">
              <div class="stat-left">
                <span class="stat-label">{{ card.label }}</span>
                <span class="stat-value">{{ card.value }}</span>
                <span class="stat-sub" v-if="card.sub">{{ card.sub }}</span>
              </div>
              <div class="stat-icon-box" :class="card.color">
                <el-icon :size="22" color="#fff"><component :is="card.icon" /></el-icon>
              </div>
            </div>
            <div class="stat-bar-bg">
              <div class="stat-bar-fill" :class="card.color" :style="{ width: card.percent + '%' }"></div>
            </div>
          </div>
        </div>

        <!-- 问卷概览表 -->
        <div class="content-card">
          <div class="card-header">
            <div class="card-title">
              <div class="title-bar"></div>
              <span>所有问卷</span>
            </div>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索问卷标题..."
              :prefix-icon="Search"
              clearable
              class="search-input"
            />
          </div>
          <el-table :data="filteredSurveys" v-loading="loading" style="width: 100%" class="admin-table">
            <el-table-column prop="title" label="问卷标题" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="survey-title-cell">
                  <div class="survey-dot" :class="'dot-status-' + row.status"></div>
                  <span>{{ row.title }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="creatorName" label="创建者" width="130">
              <template #default="{ row }">
                <div class="creator-cell">
                  <div class="creator-avatar">{{ (row.creatorName || '?')[0] }}</div>
                  <span>{{ row.creatorName || row.creator || '-' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)" disable-transitions effect="light" round size="small">
                  {{ statusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" width="220" align="center">
              <template #default="{ row }">
                <div class="table-actions">
                  <button v-if="row.status === 0" class="action-btn action-publish" @click="handlePublish(row)">
                    <el-icon><Promotion /></el-icon>发布
                  </button>
                  <button v-if="row.status === 1" class="action-btn action-close" @click="handleClose(row)">
                    <el-icon><SwitchButton /></el-icon>关闭
                  </button>
                  <button class="action-btn action-delete" @click="handleDelete(row)">
                    <el-icon><Delete /></el-icon>删除
                  </button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="page"
              v-model:page-size="size"
              :total="total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchAllSurveys"
              @current-change="fetchAllSurveys"
            />
          </div>
        </div>
      </div>

      <!-- 用户管理面板 -->
      <div v-if="activeTab === 'users'" class="tab-content">
        <div class="content-card">
          <div class="card-header">
            <div class="card-title">
              <div class="title-bar"></div>
              <span>用户列表</span>
            </div>
            <span class="card-meta">共 {{ users.length }} 位用户</span>
          </div>
          <el-table :data="users" v-loading="usersLoading" style="width: 100%" class="admin-table">
            <el-table-column label="用户" min-width="180">
              <template #default="{ row }">
                <div class="user-cell">
                  <img v-if="row.avatar" :src="row.avatar.startsWith('http') ? row.avatar : 'http://localhost:8088' + row.avatar" class="user-avatar-sm avatar-img-cell" />
                  <div v-else class="user-avatar-sm" :class="row.role === 'ADMIN' ? 'avatar-admin' : 'avatar-user'">
                    {{ (row.nickname || row.username || '?')[0] }}
                  </div>
                  <div class="user-cell-info">
                    <span class="user-cell-name">{{ row.nickname || row.username }}</span>
                    <span class="user-cell-account">@{{ row.username }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="角色" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : ''" size="small" effect="light" round>
                  {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" width="180" />
            <el-table-column label="操作" width="220" align="center">
              <template #default="{ row }">
                <div class="table-actions">
                  <button class="action-btn action-reset" @click="handleResetPassword(row)">
                    <el-icon><Lock /></el-icon>重置密码
                  </button>
                  <button class="action-btn action-delete" :disabled="row.role === 'ADMIN'" @click="handleDeleteUser(row)">
                    <el-icon><Delete /></el-icon>删除
                  </button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!usersLoading && users.length === 0" description="暂无用户数据" />
        </div>

        <!-- 重置密码弹窗 -->
        <el-dialog v-model="resetPwdVisible" width="420px" destroy-on-close class="reset-dialog" :show-close="false">
          <template #header>
            <div class="dialog-header">
              <div class="dialog-header-icon icon-blue">
                <el-icon :size="20"><Lock /></el-icon>
              </div>
              <span class="dialog-title">重置密码</span>
            </div>
          </template>
          <p class="reset-tip">为用户 <strong>{{ resetTargetUser?.nickname || resetTargetUser?.username }}</strong> 设置新密码</p>
          <el-form ref="resetFormRef" :model="resetForm" :rules="resetRules" label-width="0">
            <el-form-item prop="newPassword">
              <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="resetForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="resetPwdVisible = false" class="dialog-cancel-btn">取消</el-button>
              <el-button type="primary" :loading="resetLoading" @click="confirmResetPassword" class="dialog-confirm-btn">确认重置</el-button>
            </div>
          </template>
        </el-dialog>
      </div>

      <!-- 系统信息面板 -->
      <div v-if="activeTab === 'system'" class="tab-content">
        <div class="sys-grid">
          <div class="content-card sys-card">
            <div class="card-header">
              <div class="card-title">
                <div class="title-bar"></div>
                <span>服务信息</span>
              </div>
            </div>
            <div class="sys-info-list">
              <div class="sys-row" v-for="(info, idx) in sysInfo" :key="idx">
                <span class="sys-key">{{ info.key }}</span>
                <span class="sys-val">{{ info.val }}</span>
              </div>
            </div>
          </div>
          <div class="content-card sys-card">
            <div class="card-header">
              <div class="card-title">
                <div class="title-bar"></div>
                <span>系统状态</span>
              </div>
            </div>
            <div class="sys-status-list">
              <div class="status-item" v-for="(s, idx) in sysStatus" :key="idx">
                <div class="status-dot" :class="s.ok ? 'dot-ok' : 'dot-err'"></div>
                <span class="status-name">{{ s.name }}</span>
                <span class="status-val" :class="s.ok ? 'val-ok' : 'val-err'">{{ s.ok ? '正常' : '异常' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      </div>
      </transition>

    </main>

    <!-- Confirm Dialog -->
    <el-dialog v-model="confirmVisible" width="400px" destroy-on-close class="confirm-dialog" :show-close="false" align-center>
      <div class="confirm-dialog-content">
        <div :class="['confirm-icon-wrap', confirmType]">
          <el-icon><component :is="confirmIcon" /></el-icon>
        </div>
        <h3 class="confirm-title">{{ confirmTitle }}</h3>
        <p class="confirm-message">{{ confirmMessage }}</p>
      </div>
      <div class="confirm-actions">
        <el-button @click="confirmVisible = false">取消</el-button>
        <el-button :type="confirmType === 'danger' ? 'danger' : 'primary'" :loading="confirmLoading" @click="confirmAction">确认</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Document, Promotion, Tickets, DataAnalysis,
  ArrowLeft, Search, Setting, Monitor, Delete, Lock, SwitchButton,
  CircleCloseFilled, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { getAllSurveys, publishSurvey, closeSurvey, deleteSurvey } from '@/api/survey'
import { getUserList, deleteUser, resetPassword } from '@/api/user'
import { getOverview } from '@/api/statistics'

const router = useRouter()

const loading = ref(false)
const surveys = ref([])
const users = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeTab = ref('dashboard')

const navItems = [
  { key: 'dashboard', label: '数据概览', icon: DataAnalysis },
  { key: 'users', label: '用户管理', icon: User },
  { key: 'system', label: '系统信息', icon: Setting }
]

const currentNavLabel = computed(() => {
  const item = navItems.find(n => n.key === activeTab.value)
  return item ? item.label : ''
})

const currentNavDesc = computed(() => {
  const map = {
    dashboard: '查看系统整体数据概况',
    users: '管理系统注册用户',
    system: '查看服务运行状态'
  }
  return map[activeTab.value] || ''
})

const stats = reactive({
  totalUsers: 0,
  totalSurveys: 0,
  publishedSurveys: 0,
  totalAnswers: 0
})

const statCards = computed(() => [
  {
    label: '总用户数', value: stats.totalUsers, sub: '注册用户',
    icon: User, color: 'color-blue', percent: Math.min(stats.totalUsers / 50 * 100, 100)
  },
  {
    label: '总问卷数', value: stats.totalSurveys, sub: '已创建',
    icon: Document, color: 'color-green', percent: Math.min(stats.totalSurveys / 30 * 100, 100)
  },
  {
    label: '已发布问卷', value: stats.publishedSurveys, sub: '正在收集',
    icon: Promotion, color: 'color-orange', percent: stats.totalSurveys ? Math.round(stats.publishedSurveys / stats.totalSurveys * 100) : 0
  },
  {
    label: '总答卷数', value: stats.totalAnswers, sub: '累计收集',
    icon: Tickets, color: 'color-red', percent: Math.min(stats.totalAnswers / 2000 * 100, 100)
  }
])

const filteredSurveys = computed(() => {
  if (!searchKeyword.value) return surveys.value
  return surveys.value.filter(s =>
    (s.title || '').toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const sysInfo = [
  { key: '系统名称', val: '问卷调查系统' },
  { key: '版本号', val: 'v1.0.0' },
  { key: '后端框架', val: 'Spring Boot 2.7.x' },
  { key: '前端框架', val: 'Vue 3 + Element Plus' },
  { key: '数据库', val: 'MySQL 8.0' },
  { key: 'ORM', val: 'MyBatis-Plus' }
]

const sysStatus = [
  { name: '后端服务', ok: true },
  { name: '数据库连接', ok: true },
  { name: '前端服务', ok: true }
]

const statusTagType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger', DRAFT: 'info', PUBLISHED: 'success', CLOSED: 'danger' }
  return map[status] ?? 'info'
}

const statusLabel = (status) => {
  const map = { 0: '草稿', 1: '已发布', 2: '已关闭', DRAFT: '草稿', PUBLISHED: '已发布', CLOSED: '已关闭' }
  return map[status] ?? status
}

const fetchAllSurveys = async () => {
  loading.value = true
  try {
    const res = await getAllSurveys(page.value, size.value)
    const data = res.data || res
    surveys.value = data.records || []
    total.value = data.total || 0
    stats.totalSurveys = data.total || 0
    stats.publishedSurveys = surveys.value.filter(s => s.status === 1 || s.status === 'PUBLISHED').length
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getOverview()
    const data = res.data || res
    stats.totalSurveys = data.totalSurveys || 0
    stats.publishedSurveys = data.publishedSurveys || 0
    stats.totalAnswers = data.totalAnswers || 0
    stats.totalUsers = data.totalUsers || 0
  } catch {
    // fallback
  }
}

// ===== 用户管理 =====
const usersLoading = ref(false)
const resetPwdVisible = ref(false)
const resetLoading = ref(false)
const resetTargetUser = ref(null)
const resetFormRef = ref(null)
const resetForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== resetForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const fetchUsers = async () => {
  usersLoading.value = true
  try {
    const res = await getUserList()
    const data = res.data || res
    users.value = Array.isArray(data) ? data : []
    stats.totalUsers = users.value.length
  } catch {
    // error handled by interceptor
  } finally {
    usersLoading.value = false
  }
}

const handleDeleteUser = (row) => {
  showConfirm({
    title: '确认删除用户',
    message: `确定删除用户「${row.nickname || row.username}」？该用户的所有数据将被清除，此操作不可恢复！`,
    type: 'danger',
    icon: CircleCloseFilled,
    callback: async () => {
      await deleteUser(row.userId)
      ElMessage.success('用户已删除')
      fetchUsers()
    }
  })
}

// ===== 确认弹窗 =====
const confirmVisible = ref(false)
const confirmTitle = ref('')
const confirmMessage = ref('')
const confirmType = ref('danger')
const confirmIcon = ref(Delete)
const confirmLoading = ref(false)
let confirmCallback = null

const showConfirm = ({ title, message, type, icon, callback }) => {
  confirmTitle.value = title
  confirmMessage.value = message
  confirmType.value = type || 'danger'
  confirmIcon.value = icon || Delete
  confirmCallback = callback
  confirmVisible.value = true
}

const confirmAction = async () => {
  if (!confirmCallback) return
  confirmLoading.value = true
  try {
    await confirmCallback()
    confirmVisible.value = false
  } catch {
    // error handled
  } finally {
    confirmLoading.value = false
  }
}

const handleResetPassword = (row) => {
  resetTargetUser.value = row
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  resetPwdVisible.value = true
}

const confirmResetPassword = async () => {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return
  resetLoading.value = true
  try {
    await resetPassword(resetTargetUser.value.userId, resetForm.newPassword)
    ElMessage.success('密码重置成功')
    resetPwdVisible.value = false
  } catch {
    // error handled by interceptor
  } finally {
    resetLoading.value = false
  }
}

const handlePublish = (row) => {
  showConfirm({
    title: '确认发布',
    message: `确定发布问卷「${row.title}」？发布后即可开始收集答卷。`,
    type: 'info',
    icon: InfoFilled,
    callback: async () => {
      await publishSurvey(row.surveyId)
      ElMessage.success('发布成功')
      fetchAllSurveys()
    }
  })
}

const handleClose = (row) => {
  showConfirm({
    title: '确认关闭',
    message: `确定关闭问卷「${row.title}」？关闭后将不再接受新的答卷。`,
    type: 'warning',
    icon: WarningFilled,
    callback: async () => {
      await closeSurvey(row.surveyId)
      ElMessage.success('已关闭')
      fetchAllSurveys()
    }
  })
}

const handleDelete = (row) => {
  showConfirm({
    title: '确认删除',
    message: `确定删除问卷「${row.title}」？此操作不可恢复！`,
    type: 'danger',
    icon: CircleCloseFilled,
    callback: async () => {
      await deleteSurvey(row.surveyId)
      ElMessage.success('删除成功')
      fetchAllSurveys()
    }
  })
}

const goBack = () => {
  router.push('/')
}

onMounted(() => {
  fetchAllSurveys()
  fetchStats()
  fetchUsers()
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #F1F5F9;
}

/* ===== 左侧导航栏 ===== */
.admin-sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1E293B 0%, #0F172A 100%);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 10;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px 28px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563EB, #7C3AED);
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  color: #F8FAFC;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 10px;
  color: #94A3B8;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item:hover {
  color: #E2E8F0;
  background: rgba(255, 255, 255, 0.06);
}

.nav-item.active {
  color: #fff;
  background: linear-gradient(135deg, #2563EB, #3B82F6);
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.35);
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

/* ===== 右侧主区域 ===== */
.admin-main {
  flex: 1;
  margin-left: 220px;
  padding: 0;
  min-height: 100vh;
}

/* ===== 顶部栏 ===== */
.admin-topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 32px;
  background: #FFFFFF;
  border-bottom: 1px solid #E2E8F0;
}

.topbar-title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: #1E293B;
}

.topbar-desc {
  font-size: 13px;
  color: #94A3B8;
  margin-left: 12px;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: #EFF6FF;
  border-radius: 8px;
  color: #2563EB;
  font-size: 13px;
  font-weight: 500;
}

/* ===== Tab 内容 ===== */
.tab-content {
  padding: 28px 32px;
}

/* Tab切换过渡动画 */
.tab-fade-enter-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.tab-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.tab-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.tab-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* ===== 统计卡片 ===== */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 28px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 28px rgba(37, 99, 235, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-card-inner {
  padding: 22px 24px 18px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.stat-left {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 500;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: #1E293B;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-sub {
  font-size: 12px;
  color: #CBD5E1;
  font-weight: 400;
}

.stat-icon-box {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.color-blue   { background: linear-gradient(135deg, #2563EB, #60A5FA); }
.color-green  { background: linear-gradient(135deg, #059669, #34D399); }
.color-orange { background: linear-gradient(135deg, #D97706, #FBBF24); }
.color-red    { background: linear-gradient(135deg, #DC2626, #F87171); }

.stat-bar-bg {
  height: 3px;
  background: #F1F5F9;
}

.stat-bar-fill {
  height: 100%;
  border-radius: 0 2px 2px 0;
  transition: width 0.8s ease;
}

.stat-bar-fill.color-blue   { background: linear-gradient(90deg, #2563EB, #60A5FA); }
.stat-bar-fill.color-green  { background: linear-gradient(90deg, #059669, #34D399); }
.stat-bar-fill.color-orange { background: linear-gradient(90deg, #D97706, #FBBF24); }
.stat-bar-fill.color-red    { background: linear-gradient(90deg, #DC2626, #F87171); }

/* ===== 内容卡片 ===== */
.content-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
}

.title-bar {
  width: 4px;
  height: 18px;
  border-radius: 2px;
  background: linear-gradient(180deg, #2563EB, #7C3AED);
}

.card-meta {
  font-size: 13px;
  color: #94A3B8;
}

.search-input {
  width: 240px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
}

/* ===== 表格样式 ===== */
.admin-table :deep(.el-table__header th) {
  background: #F8FAFC !important;
  color: #64748B;
  font-weight: 600;
  font-size: 13px;
}

.admin-table :deep(.el-table__row:hover > td) {
  background: #FAFBFD !important;
}

.survey-title-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.survey-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-status-0, .dot-status-DRAFT { background: #94A3B8; }
.dot-status-1, .dot-status-PUBLISHED { background: #10B981; }
.dot-status-2, .dot-status-CLOSED { background: #EF4444; }

.creator-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.creator-avatar {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #EFF6FF;
  color: #2563EB;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.table-actions {
  display: flex;
  justify-content: center;
  gap: 6px;
  flex-wrap: wrap;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  line-height: 1.5;
  background: transparent;
}

.action-btn .el-icon {
  font-size: 14px;
}

.action-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  pointer-events: none;
}

/* 发布 - 绿色 */
.action-publish {
  color: #059669;
  background: #ECFDF5;
  border-color: #A7F3D0;
}
.action-publish:hover {
  background: #059669;
  color: #fff;
  border-color: #059669;
  box-shadow: 0 2px 8px rgba(5, 150, 105, 0.3);
  transform: translateY(-1px);
}

/* 关闭 - 橙色 */
.action-close {
  color: #D97706;
  background: #FFFBEB;
  border-color: #FDE68A;
}
.action-close:hover {
  background: #D97706;
  color: #fff;
  border-color: #D97706;
  box-shadow: 0 2px 8px rgba(217, 119, 6, 0.3);
  transform: translateY(-1px);
}

/* 删除 - 红色 */
.action-delete {
  color: #DC2626;
  background: #FEF2F2;
  border-color: #FECACA;
}
.action-delete:hover {
  background: #DC2626;
  color: #fff;
  border-color: #DC2626;
  box-shadow: 0 2px 8px rgba(220, 38, 38, 0.3);
  transform: translateY(-1px);
}

/* 重置密码 - 蓝色 */
.action-reset {
  color: #2563EB;
  background: #EFF6FF;
  border-color: #BFDBFE;
}
.action-reset:hover {
  background: #2563EB;
  color: #fff;
  border-color: #2563EB;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
  transform: translateY(-1px);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* ===== 用户管理 ===== */
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar-sm {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.avatar-admin { background: linear-gradient(135deg, #DC2626, #EF4444); }
.avatar-user  { background: linear-gradient(135deg, #2563EB, #3B82F6); }
.avatar-img-cell { object-fit: cover; padding: 0 !important; background: none !important; }

.user-cell-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-cell-name {
  font-size: 14px;
  font-weight: 600;
  color: #1E293B;
}

.user-cell-account {
  font-size: 12px;
  color: #94A3B8;
}

/* ===== 重置密码弹窗 ===== */
.reset-dialog :deep(.el-dialog) {
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.12);
}

.reset-dialog :deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
}

.reset-dialog :deep(.el-dialog__body) {
  padding: 8px 28px 8px;
}

.reset-dialog :deep(.el-dialog__footer) {
  padding: 8px 28px 24px;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 28px 16px;
}

.dialog-header-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-blue {
  background: #EFF6FF;
  color: #2563EB;
}

.dialog-title {
  font-size: 18px;
  font-weight: 700;
  color: #1E293B;
}

.reset-tip {
  font-size: 14px;
  color: #475569;
  margin: 0 0 16px;
}

.reset-tip strong {
  color: #2563EB;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dialog-cancel-btn {
  border-radius: 10px !important;
  padding: 10px 20px !important;
  font-weight: 500;
}

.dialog-confirm-btn {
  border-radius: 10px !important;
  padding: 10px 24px !important;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25);
}

/* ===== 系统信息 ===== */
.sys-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.sys-card {
  min-height: 300px;
}

.sys-info-list {
  display: flex;
  flex-direction: column;
}

.sys-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid #F8FAFC;
}

.sys-row:last-child {
  border-bottom: none;
}

.sys-key {
  font-size: 14px;
  color: #94A3B8;
  font-weight: 500;
}

.sys-val {
  font-size: 14px;
  color: #1E293B;
  font-weight: 600;
}

.sys-status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 8px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-ok { background: #10B981; box-shadow: 0 0 8px rgba(16, 185, 129, 0.4); }
.dot-err { background: #EF4444; box-shadow: 0 0 8px rgba(239, 68, 68, 0.4); }

.status-name {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
  flex: 1;
}

.status-val {
  font-size: 13px;
  font-weight: 600;
}

.val-ok { color: #10B981; }
.val-err { color: #EF4444; }

/* ===== 响应式 ===== */
@media (max-width: 1200px) {
  .stat-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .admin-sidebar {
    width: 64px;
  }
  .logo-text,
  .nav-item span {
    display: none;
  }
  .sidebar-logo {
    justify-content: center;
    padding: 20px 12px 24px;
  }
  .nav-item {
    justify-content: center;
    padding: 12px;
  }
  .admin-main {
    margin-left: 64px;
  }
  .stat-cards {
    grid-template-columns: 1fr;
  }
  .user-grid {
    grid-template-columns: 1fr;
  }
  .sys-grid {
    grid-template-columns: 1fr;
  }
}
</style>
