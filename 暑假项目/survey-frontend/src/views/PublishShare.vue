<template>
  <div class="publish-share" v-loading="loading">
    <div class="page-card">
      <div class="page-header">
        <el-button :icon="ArrowLeft" @click="goBack">返回我的问卷</el-button>
        <h2 class="page-title">发布与分享</h2>
      </div>

      <el-divider />

      <!-- 问卷基本信息 -->
      <div class="survey-info">
        <h3 class="survey-title">{{ survey.title || '未命名问卷' }}</h3>
        <p class="survey-desc">{{ survey.description || '暂无描述' }}</p>
        <div class="status-row">
          <span class="status-label">当前状态：</span>
          <el-tag :type="statusTagType" size="large" disable-transitions>{{ statusLabel }}</el-tag>
        </div>
      </div>

      <!-- 状态切换 -->
      <div class="action-section">
        <h4 class="section-title">状态管理</h4>
        <div class="status-actions">
          <el-button
            v-if="survey.status === 0"
            type="success"
            size="large"
            :icon="Promotion"
            :loading="statusChanging"
            @click="handleChangeStatus(1)"
          >发布问卷</el-button>
          <template v-if="survey.status === 1">
            <el-button
              type="warning"
              size="large"
              :icon="SwitchButton"
              :loading="statusChanging"
              @click="handleChangeStatus(2)"
            >关闭问卷</el-button>
          </template>
          <el-button
            v-if="survey.status === 2"
            type="success"
            size="large"
            :icon="Promotion"
            :loading="statusChanging"
            @click="handleChangeStatus(1)"
          >重新发布</el-button>
        </div>
      </div>

      <!-- 分享链接 -->
      <div v-if="survey.status === 1" class="action-section">
        <h4 class="section-title">分享链接</h4>
        <div class="share-link-box">
          <el-input
            :model-value="shareLink"
            readonly
            size="large"
            class="share-input"
          >
            <template #append>
              <el-button :icon="CopyDocument" @click="copyLink">复制</el-button>
            </template>
          </el-input>
        </div>
        <div class="qr-hint">
          <el-icon><Link /></el-icon>
          <span>将以上链接发送给受访者即可开始收集答卷</span>
        </div>
      </div>

      <div v-else class="action-section">
        <el-alert
          title="问卷尚未发布"
          description="发布问卷后，将生成分享链接供受访者填写。"
          type="info"
          show-icon
          :closable="false"
        />
      </div>

      <!-- 快捷操作 -->
      <div class="action-section">
        <h4 class="section-title">快捷操作</h4>
        <div class="quick-actions">
          <el-button :icon="Edit" @click="goDesigner" :disabled="survey.status !== 0">编辑问卷</el-button>
          <el-button :icon="DataAnalysis" @click="goStatistics" :disabled="survey.status === 0">查看统计</el-button>
          <el-button :icon="Document" @click="goAnswers" :disabled="survey.status === 0">查看明细</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft, Promotion, SwitchButton, Edit,
  CopyDocument, Link, DataAnalysis, Document
} from '@element-plus/icons-vue'
import { getSurvey, publishSurvey, closeSurvey, updateSurvey } from '@/api/survey'

const route = useRoute()
const router = useRouter()
const surveyId = route.params.id

const loading = ref(false)
const statusChanging = ref(false)

const survey = reactive({
  title: '',
  description: '',
  status: 0
})

const shareLink = computed(() => {
  return `${window.location.origin}/fill/${surveyId}`
})

const statusTagType = computed(() => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[survey.status] || 'info'
})

const statusLabel = computed(() => {
  const map = { 0: '草稿', 1: '已发布', 2: '已关闭' }
  return map[survey.status] || '未知'
})

const handleChangeStatus = async (target) => {
  const actionMap = {
    1: { msg: '确定要发布此问卷吗？发布后即可开始收集答卷。', api: () => publishSurvey(surveyId) },
    2: { msg: '确定要关闭此问卷吗？关闭后将不再接受新答卷。', api: () => closeSurvey(surveyId) }
  }

  const config = actionMap[target]
  if (!config) return

  try {
    await ElMessageBox.confirm(config.msg, '状态变更确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    statusChanging.value = true
    await config.api()
    ElMessage.success('状态已更新')
    await loadSurvey()
  } catch {
    // cancelled or error
  } finally {
    statusChanging.value = false
  }
}

const copyLink = async () => {
  try {
    await navigator.clipboard.writeText(shareLink.value)
    ElMessage.success('链接已复制到剪贴板')
  } catch {
    // fallback
    const input = document.createElement('input')
    input.value = shareLink.value
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制到剪贴板')
  }
}

const goBack = () => {
  router.push({ name: 'MySurveys' })
}

const goDesigner = () => {
  router.push({ name: 'Designer', params: { id: surveyId } })
}

const goStatistics = () => {
  router.push({ name: 'Statistics', params: { id: surveyId } })
}

const goAnswers = () => {
  router.push({ name: 'Answers', params: { id: surveyId } })
}

const loadSurvey = async () => {
  loading.value = true
  try {
    const res = await getSurvey(surveyId)
    const data = res.data || res
    survey.title = data.title || ''
    survey.description = data.description || ''
    survey.status = data.status !== undefined ? data.status : 0
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadSurvey()
})
</script>

<style scoped>
.publish-share {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  min-height: 100vh;
}

.page-card {
  background: #fff;
  border-radius: 10px;
  padding: 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.survey-info {
  margin-bottom: 24px;
}

.survey-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.survey-desc {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #909399;
}

.status-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-label {
  font-size: 14px;
  color: #606266;
}

.action-section {
  margin-bottom: 28px;
}

.section-title {
  margin: 0 0 14px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.status-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.share-link-box {
  margin-bottom: 12px;
}

.share-input :deep(.el-input-group__append) {
  cursor: pointer;
}

.qr-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.quick-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
