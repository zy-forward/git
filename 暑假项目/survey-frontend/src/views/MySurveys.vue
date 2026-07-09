<template>
  <div class="dashboard-layout">
    <!-- Top Navigation Bar -->
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-left">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
              <line x1="16" y1="13" x2="8" y2="13"/>
              <line x1="16" y1="17" x2="8" y2="17"/>
              <polyline points="10 9 9 9 8 9"/>
            </svg>
          </div>
          <span class="nav-title">问卷调查系统</span>
        </div>
        <div class="nav-right">
          <div class="user-info" :class="{ clickable: !isGuestUser }" @click="!isGuestUser && router.push({ name: 'Profile' })">
            <img v-if="userAvatar && !isGuestUser" :src="avatarFullUrl" class="avatar-circle avatar-img-nav" />
            <div v-else class="avatar-circle">{{ (isGuestUser ? '游' : username).charAt(0) }}</div>
            <span class="user-name">{{ isGuestUser ? '游客' : username }}</span>
            <svg v-if="!isGuestUser" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:14px;height:14px;flex-shrink:0"><polyline points="9 18 15 12 9 6"/></svg>
          </div>
          <el-button text class="nav-btn" @click="router.push({ name: 'About' })">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:16px;height:16px;margin-right:4px"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
            关于系统
          </el-button>
          <el-button v-if="isAdminUser" type="warning" class="nav-admin-btn" @click="router.push({ name: 'Admin' })">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:16px;height:16px;margin-right:4px"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
            后台管理
          </el-button>
          <el-button text class="nav-btn nav-btn-logout" @click="handleLogout">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:16px;height:16px;margin-right:4px"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
            退出登录
          </el-button>
        </div>
      </div>
    </header>

    <!-- Content Area -->
    <main class="main-content">
      <!-- Filter Bar -->
      <div class="filter-bar">
        <div class="filter-left">
          <div class="pill-radio-group">
            <button
              :class="['pill-btn', { active: filterType === 'all' }]"
              @click="filterType = 'all'; handleFilterChange()"
            >全部问卷</button>
            <button
              v-if="!isGuestUser"
              :class="['pill-btn', { active: filterType === 'mine' }]"
              @click="filterType = 'mine'; handleFilterChange()"
            >我的问卷</button>
          </div>
        </div>
        <div class="filter-right">
          <el-button v-if="!isGuestUser" type="primary" class="create-btn" :icon="Plus" @click="showCreateDialog">
            新建问卷
          </el-button>
        </div>
      </div>

      <!-- Survey Card List -->
      <div class="survey-list" v-loading="loading">
        <transition-group name="card-list" tag="div" class="card-grid">
          <div
            v-for="row in surveys"
            :key="row.surveyId"
            :class="['survey-card', `status-border-${row.status}`]"
          >
            <div class="card-main">
              <div class="card-info">
                <div class="card-title-row">
                  <h3 class="card-title">{{ row.title }}</h3>
                  <span :class="['status-badge', `status-${row.status}`]">
                    {{ statusLabel(row.status) }}
                  </span>
                </div>
                <p v-if="row.description" class="card-desc">{{ row.description }}</p>
                <div class="card-meta">
                  <span v-if="filterType === 'all'" class="meta-item">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:14px;height:14px"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                    {{ row.creatorAccount }}
                  </span>
                  <span class="meta-item">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:14px;height:14px"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                    {{ row.createTime }}
                  </span>
                  <span v-if="row.deadline" class="meta-item">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:14px;height:14px"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                    截止 {{ row.deadline }}
                  </span>
                </div>
              </div>
              <div class="card-actions">
                <!-- Guest actions -->
                <template v-if="isGuestUser">
                  <button v-if="row.status === 1" class="action-btn action-fill" @click="goFill(row.surveyId)">
                    <el-icon><EditPen /></el-icon>填写
                  </button>
                </template>
                <!-- Logged-in user actions -->
                <template v-else>
                  <button v-if="row.status === 1" class="action-btn action-fill" @click="goFill(row.surveyId)">
                    <el-icon><EditPen /></el-icon>填写
                  </button>
                  <button v-if="row.status === 0 && (isMine(row) || isAdminUser)" class="action-btn action-edit" @click="goDesigner(row.surveyId)">
                    <el-icon><Edit /></el-icon>编辑
                  </button>
                  <button v-if="row.status === 0 && (isMine(row) || isAdminUser)" class="action-btn action-publish" @click="handlePublish(row)">
                    <el-icon><Promotion /></el-icon>发布
                  </button>
                  <button v-if="row.status === 1 && (isMine(row) || isAdminUser)" class="action-btn action-close" @click="handleClose(row)">
                    <el-icon><SwitchButton /></el-icon>关闭
                  </button>
                  <button v-if="row.status === 1 || row.status === 2" class="action-btn action-stats" @click="goStatistics(row.surveyId)">
                    <el-icon><DataAnalysis /></el-icon>统计
                  </button>
                  <button v-if="row.status === 1 || row.status === 2" class="action-btn action-detail" @click="goAnswers(row.surveyId)">
                    <el-icon><Document /></el-icon>明细
                  </button>
                  <button v-if="row.status === 0 && (isMine(row) || isAdminUser)" class="action-btn action-setting" @click="goPublish(row.surveyId)">
                    <el-icon><Promotion /></el-icon>发布设置
                  </button>
                  <button v-if="isMine(row) || isAdminUser" class="action-btn action-delete" @click="handleDelete(row)">
                    <el-icon><Delete /></el-icon>删除
                  </button>
                </template>
              </div>
            </div>
          </div>
        </transition-group>

        <!-- Empty State -->
        <div v-if="!loading && surveys.length === 0" class="empty-state">
          <svg viewBox="0 0 120 120" fill="none" style="width:120px;height:120px;margin-bottom:16px">
            <rect x="20" y="10" width="80" height="100" rx="8" fill="#E2E8F0"/>
            <rect x="30" y="30" width="40" height="4" rx="2" fill="#94A3B8"/>
            <rect x="30" y="42" width="60" height="4" rx="2" fill="#CBD5E1"/>
            <rect x="30" y="54" width="50" height="4" rx="2" fill="#CBD5E1"/>
            <rect x="30" y="70" width="30" height="10" rx="5" fill="#2563EB"/>
          </svg>
          <p class="empty-text">暂无问卷数据</p>
          <p class="empty-sub" v-if="!isGuestUser">点击「新建问卷」开始创建您的第一份问卷</p>
        </div>
      </div>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchSurveys"
          @current-change="fetchSurveys"
        />
      </div>
    </main>

    <!-- Create Dialog -->
    <el-dialog v-model="createDialogVisible" width="500px" destroy-on-close class="create-dialog" :show-close="false">
      <template #header>
        <div class="dialog-header">
          <div class="dialog-header-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="#2563EB" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:22px;height:22px"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          </div>
          <span class="dialog-title">新建问卷</span>
        </div>
      </template>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="80px" class="create-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" placeholder="请输入问卷标题" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="请输入问卷描述（选填）" />
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="createForm.deadline" type="datetime" placeholder="选择截止时间（选填）" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="匿名填写">
          <el-switch v-model="createForm.isAnonymous" :active-value="1" :inactive-value="0" active-text="允许匿名" inactive-text="需登录" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="createDialogVisible = false" class="dialog-cancel-btn">取消</el-button>
          <el-button type="primary" :loading="createLoading" @click="handleCreate" class="dialog-confirm-btn">创建问卷</el-button>
        </div>
      </template>
    </el-dialog>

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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Edit, EditPen, Promotion, SwitchButton, DataAnalysis, Document, Delete, CircleCloseFilled, WarningFilled, InfoFilled } from '@element-plus/icons-vue'
import { getMySurveys, getAllSurveys, createSurvey, publishSurvey, closeSurvey, deleteSurvey } from '@/api/survey'
import { getUser, removeToken, removeUser, isGuest, isAdmin } from '@/utils/auth'

const router = useRouter()

const user = getUser()
const username = user ? (user.nickname || user.username) : '用户'
const userId = user ? Number(user.userId) : null
const isGuestUser = isGuest()
const isAdminUser = isAdmin()
const userAvatar = user ? user.avatar : null
const avatarFullUrl = userAvatar ? (userAvatar.startsWith('http') ? userAvatar : 'http://localhost:8088' + userAvatar) : ''
const filterType = ref('all')

const loading = ref(false)
const surveys = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const createDialogVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref(null)
const createForm = reactive({
  title: '',
  description: '',
  deadline: '',
  isAnonymous: 0
})

const createRules = {
  title: [{ required: true, message: '请输入问卷标题', trigger: 'blur' }]
}

const statusTagType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const statusLabel = (status) => {
  const map = { 0: '草稿', 1: '已发布', 2: '已关闭' }
  return map[status] || '未知'
}

const fetchSurveys = async () => {
  loading.value = true
  try {
    // 游客只能看全部问卷，登录用户按筛选条件
    const apiCall = (isGuestUser || filterType.value !== 'mine') ? getAllSurveys : getMySurveys
    const res = await apiCall(page.value, size.value)
    const data = res.data || res
    surveys.value = data.records || []
    total.value = data.total || 0
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  page.value = 1
  fetchSurveys()
}

const isMine = (row) => {
  return row.creatorId === userId
}

const showCreateDialog = () => {
  createForm.title = ''
  createForm.description = ''
  createForm.deadline = ''
  createForm.isAnonymous = 0
  createDialogVisible.value = true
}

const handleCreate = async () => {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return

  createLoading.value = true
  try {
    const payload = {
      title: createForm.title,
      description: createForm.description || null,
      deadline: createForm.deadline || null,
      isAnonymous: createForm.isAnonymous
    }
    // 确保空字符串不传给后端，避免LocalDateTime解析失败
    if (!payload.deadline) payload.deadline = null
    const res = await createSurvey(payload)
    ElMessage.success('问卷创建成功')
    createDialogVisible.value = false
    const data = res.data || res
    const id = data.surveyId || data.id
    if (id) {
      router.push({ name: 'Designer', params: { id: String(id) } })
    } else {
      fetchSurveys()
    }
  } catch (e) {
    console.error('创建问卷失败:', e)
  } finally {
    createLoading.value = false
  }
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

const handlePublish = (row) => {
  showConfirm({
    title: '发布确认',
    message: `确定要发布问卷「${row.title}」吗？发布后即可开始收集答卷。`,
    type: 'info',
    icon: InfoFilled,
    callback: async () => {
      await publishSurvey(row.surveyId)
      ElMessage.success('问卷已发布')
      fetchSurveys()
    }
  })
}

const handleClose = (row) => {
  showConfirm({
    title: '关闭确认',
    message: `确定要关闭问卷「${row.title}」吗？关闭后将不再接受新的答卷。`,
    type: 'warning',
    icon: WarningFilled,
    callback: async () => {
      await closeSurvey(row.surveyId)
      ElMessage.success('问卷已关闭')
      fetchSurveys()
    }
  })
}

const handleDelete = (row) => {
  showConfirm({
    title: '删除确认',
    message: `确定要删除问卷「${row.title}」吗？此操作不可恢复。`,
    type: 'danger',
    icon: CircleCloseFilled,
    callback: async () => {
      await deleteSurvey(row.surveyId)
      ElMessage.success('问卷已删除')
      fetchSurveys()
    }
  })
}

const goDesigner = (id) => {
  router.push({ name: 'Designer', params: { id } })
}

const goPublish = (id) => {
  router.push({ name: 'Publish', params: { id } })
}

const goStatistics = (id) => {
  router.push({ name: 'Statistics', params: { id } })
}

const goAnswers = (id) => {
  router.push({ name: 'Answers', params: { id } })
}

const goFill = (id) => {
  router.push({ name: 'Fill', params: { id } })
}

const handleLogout = () => {
  removeToken()
  removeUser()
  router.push({ name: 'Login' })
  ElMessage.success('已退出登录')
}

onMounted(() => {
  fetchSurveys()
})
</script>

<style scoped>
/* ===== Dashboard Layout ===== */
.dashboard-layout {
  min-height: 100vh;
  background: #F1F5F9;
  display: flex;
  flex-direction: column;
}

/* ===== Top Navigation Bar ===== */
.top-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  height: 60px;
  background: #FFFFFF;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 1px 2px rgba(0, 0, 0, 0.04);
}

.nav-inner {
  max-width: 1280px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563EB, #7C3AED);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.logo-icon svg {
  width: 20px;
  height: 20px;
}

.nav-title {
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #2563EB, #7C3AED);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.5px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-right: 8px;
  padding-right: 16px;
  border-right: 1px solid #E2E8F0;
}

.user-info.clickable {
  cursor: pointer;
  border-radius: 8px;
  padding: 4px 16px 4px 8px;
  transition: all 0.2s ease;
}

.user-info.clickable:hover {
  background: #EFF6FF;
}

.user-info.clickable:hover .user-name {
  color: #2563EB;
}

.avatar-circle {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563EB, #3B82F6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.avatar-img-nav {
  object-fit: cover;
  padding: 0 !important;
  background: none !important;
}

.user-name {
  color: #1E293B;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
}

.nav-btn {
  font-size: 13px;
  color: #475569 !important;
  font-weight: 500;
  display: flex;
  align-items: center;
  padding: 6px 12px !important;
  border-radius: 8px !important;
  transition: all 0.2s ease;
}

.nav-btn:hover {
  color: #2563EB !important;
  background: #EFF6FF !important;
}

.nav-btn-logout:hover {
  color: #EF4444 !important;
  background: #FEF2F2 !important;
}

.nav-admin-btn {
  font-size: 13px;
  font-weight: 600;
  border-radius: 8px !important;
  padding: 8px 16px !important;
}

/* ===== Main Content ===== */
.main-content {
  margin-top: 60px;
  flex: 1;
  padding: 28px 32px 40px;
  max-width: 1280px;
  width: 100%;
  margin-left: auto;
  margin-right: auto;
  box-sizing: border-box;
}

/* ===== Filter Bar ===== */
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.filter-left {
  display: flex;
  align-items: center;
}

.pill-radio-group {
  display: flex;
  background: #FFFFFF;
  border-radius: 12px;
  padding: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
  gap: 2px;
}

.pill-btn {
  padding: 8px 24px;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: #475569;
  background: transparent;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
  white-space: nowrap;
}

.pill-btn:hover {
  color: #2563EB;
  background: #EFF6FF;
}

.pill-btn.active {
  color: #FFFFFF;
  background: #2563EB;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.create-btn {
  font-weight: 600;
  border-radius: 10px !important;
  padding: 10px 24px !important;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25);
  transition: all 0.25s ease;
}

.create-btn:hover {
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.35);
  transform: translateY(-1px);
}

/* ===== Survey Card List ===== */
.survey-list {
  min-height: 300px;
}

.card-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
  position: relative;
}

.survey-card {
  background: #FFFFFF;
  border-radius: 14px;
  border: 1px solid #E2E8F0;
  border-left: 4px solid #E2E8F0;
  padding: 20px 24px;
  transition: box-shadow 0.3s ease, border-color 0.3s ease;
  cursor: default;
}

.survey-card:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border-color: #CBD5E1;
}

/* Status border colors */
.survey-card.status-border-0 {
  border-left-color: #2563EB;
}

.survey-card.status-border-1 {
  border-left-color: #22C55E;
}

.survey-card.status-border-2 {
  border-left-color: #EF4444;
}

.card-main {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
}

.card-info {
  flex: 1;
  min-width: 0;
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  color: #1E293B;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 500px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  flex-shrink: 0;
  letter-spacing: 0.3px;
}

.status-badge.status-0 {
  background: #EFF6FF;
  color: #2563EB;
  border: 1px solid #BFDBFE;
}

.status-badge.status-1 {
  background: #F0FDF4;
  color: #16A34A;
  border: 1px solid #BBF7D0;
}

.status-badge.status-2 {
  background: #FEF2F2;
  color: #DC2626;
  border: 1px solid #FECACA;
}

.card-desc {
  font-size: 13px;
  color: #475569;
  margin: 0 0 8px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #94A3B8;
  white-space: nowrap;
}

.meta-item svg {
  color: #CBD5E1;
  flex-shrink: 0;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
  flex-wrap: wrap;
  justify-content: flex-end;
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

/* 填写 - 蓝色主色调 */
.action-fill {
  color: #2563EB;
  background: #EFF6FF;
  border-color: #BFDBFE;
}
.action-fill:hover {
  background: #2563EB;
  color: #fff;
  border-color: #2563EB;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
  transform: translateY(-1px);
}

/* 编辑 - 靛蓝 */
.action-edit {
  color: #4F46E5;
  background: #EEF2FF;
  border-color: #C7D2FE;
}
.action-edit:hover {
  background: #4F46E5;
  color: #fff;
  border-color: #4F46E5;
  box-shadow: 0 2px 8px rgba(79, 70, 229, 0.3);
  transform: translateY(-1px);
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

/* 统计 - 青色 */
.action-stats {
  color: #0891B2;
  background: #ECFEFF;
  border-color: #A5F3FC;
}
.action-stats:hover {
  background: #0891B2;
  color: #fff;
  border-color: #0891B2;
  box-shadow: 0 2px 8px rgba(8, 145, 178, 0.3);
  transform: translateY(-1px);
}

/* 明细 - 紫色 */
.action-detail {
  color: #7C3AED;
  background: #F5F3FF;
  border-color: #C4B5FD;
}
.action-detail:hover {
  background: #7C3AED;
  color: #fff;
  border-color: #7C3AED;
  box-shadow: 0 2px 8px rgba(124, 58, 237, 0.3);
  transform: translateY(-1px);
}

/* 发布设置 - 蓝绿 */
.action-setting {
  color: #0D9488;
  background: #F0FDFA;
  border-color: #99F6E4;
}
.action-setting:hover {
  background: #0D9488;
  color: #fff;
  border-color: #0D9488;
  box-shadow: 0 2px 8px rgba(13, 148, 136, 0.3);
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

/* ===== Card Transition ===== */
.card-list-move {
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.card-list-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.card-list-leave-active {
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  left: 0;
  right: 0;
}

.card-list-enter-from {
  opacity: 0;
  transform: translateY(16px);
}

.card-list-leave-to {
  opacity: 0;
  transform: translateX(-30px) scale(0.97);
}

/* ===== Empty State ===== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.empty-text {
  font-size: 16px;
  font-weight: 600;
  color: #475569;
  margin: 0 0 4px 0;
}

.empty-sub {
  font-size: 13px;
  color: #94A3B8;
  margin: 0;
}

/* ===== Pagination ===== */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 28px;
  padding: 16px 0;
}

.pagination-wrapper :deep(.el-pagination) {
  gap: 4px;
}

.pagination-wrapper :deep(.el-pager li) {
  border-radius: 8px;
  font-weight: 500;
}

.pagination-wrapper :deep(.el-pagination .btn-prev),
.pagination-wrapper :deep(.el-pagination .btn-next) {
  border-radius: 8px;
}

/* ===== Create Dialog ===== */
.create-dialog :deep(.el-dialog) {
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.12);
}

.create-dialog :deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
}

.create-dialog :deep(.el-dialog__body) {
  padding: 20px 28px 8px;
}

.create-dialog :deep(.el-dialog__footer) {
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
  background: #EFF6FF;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.dialog-title {
  font-size: 18px;
  font-weight: 700;
  color: #1E293B;
}

.create-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #475569;
}

.create-form :deep(.el-input__wrapper),
.create-form :deep(.el-textarea__inner) {
  border-radius: 10px;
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

/* ===== Responsive ===== */
@media (max-width: 768px) {
  .nav-inner {
    padding: 0 16px;
  }

  .main-content {
    padding: 20px 16px;
  }

  .filter-bar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .filter-right {
    display: flex;
    justify-content: flex-end;
  }

  .card-main {
    flex-direction: column;
    gap: 12px;
  }

  .card-actions {
    justify-content: flex-start;
    border-top: 1px solid #F1F5F9;
    padding-top: 12px;
  }

  .card-title {
    max-width: 100%;
  }

  .user-info {
    display: none;
  }
}
</style>
