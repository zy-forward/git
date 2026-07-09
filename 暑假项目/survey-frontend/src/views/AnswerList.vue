<template>
  <div class="answer-list-page">
    <div class="page-container">
      <!-- 面包屑导航 + 标题 -->
      <div class="page-header">
        <div class="header-left">
          <div class="breadcrumb">
            <span class="breadcrumb-item" @click="goBack">
              <el-icon><ArrowLeft /></el-icon>我的问卷
            </span>
            <span class="breadcrumb-sep">/</span>
            <span class="breadcrumb-current">答卷明细</span>
          </div>
          <h2 class="survey-title" v-if="survey.title">{{ survey.title }}</h2>
        </div>
        <div class="header-right">
          <el-button type="success" :icon="Download" :loading="exporting" @click="handleExport" class="export-btn">导出Excel</el-button>
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="stat-cards">
        <div class="stat-card stat-card-total">
          <div class="stat-card-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-card-info">
            <span class="stat-card-value">{{ total }}</span>
            <span class="stat-card-label">答卷总数</span>
          </div>
        </div>
        <div class="stat-card stat-card-today">
          <div class="stat-card-icon">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-card-info">
            <span class="stat-card-value">--</span>
            <span class="stat-card-label">今日提交</span>
          </div>
        </div>
        <div class="stat-card stat-card-duration">
          <div class="stat-card-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-card-info">
            <span class="stat-card-value">--</span>
            <span class="stat-card-label">平均时长</span>
          </div>
        </div>
      </div>

      <!-- 答卷列表 -->
      <div class="table-card">
        <el-table :data="answerList" v-loading="loading" stripe style="width: 100%">
          <el-table-column type="index" label="序号" width="70" align="center" />
          <el-table-column prop="answerId" label="答卷ID" width="100" align="center" />
          <el-table-column label="填写人" min-width="160">
            <template #default="{ row }">
              <div class="user-cell" v-if="row.userId">
                <div class="user-avatar">
                  {{ (row.user?.username || row.user?.nickname || `用`)[0] }}
                </div>
                <span class="user-text">{{ row.user?.username || row.user?.nickname || `用户${row.userId}` }}</span>
              </div>
              <div class="user-cell" v-else>
                <div class="user-avatar anonymous-avatar">?</div>
                <span class="anonymous-text">匿名用户</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="ip" label="填写IP" width="150" />
          <el-table-column prop="submitTime" label="提交时间" width="180" />
          <el-table-column label="操作" width="130" align="center" fixed="right">
            <template #default="{ row }">
              <button class="action-btn action-detail" @click="goDetail(row.answerId)">
                <el-icon><View /></el-icon>查看详情
              </button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchAnswers"
            @current-change="fetchAnswers"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Download, Document, Calendar, Timer, View } from '@element-plus/icons-vue'
import { getSurvey } from '@/api/survey'
import { getAnswerList } from '@/api/answer'
import { exportAnswers } from '@/api/statistics'
import service from '@/api/request'

const route = useRoute()
const router = useRouter()
const surveyId = route.params.id

const loading = ref(false)
const exporting = ref(false)
const answerList = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const survey = reactive({
  title: ''
})

// 加载问卷信息
const loadSurvey = async () => {
  try {
    const res = await getSurvey(surveyId)
    const data = res.data || res
    survey.title = data.title || ''
  } catch {
    // error handled by interceptor
  }
}

// 加载答卷列表
const fetchAnswers = async () => {
  loading.value = true
  try {
    const res = await getAnswerList(surveyId, page.value, size.value)
    const data = res.data || res
    answerList.value = data.records || []
    total.value = data.total || 0
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

// 导出Excel
const handleExport = async () => {
  exporting.value = true
  try {
    const res = await exportAnswers(surveyId)
    // 处理二进制流下载
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `答卷数据_${survey.title || surveyId}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    // 如果API返回的是URL而非二进制流，尝试使用axios直接下载
    try {
      const response = await service.get(`/export/${surveyId}/answers`, {
        responseType: 'blob'
      })
      const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `答卷数据_${survey.title || surveyId}.xlsx`
      link.click()
      window.URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    } catch {
      ElMessage.error('导出失败，请稍后重试')
    }
  } finally {
    exporting.value = false
  }
}

// 查看答卷详情
const goDetail = (answerId) => {
  router.push({ name: 'AnswerDetail', params: { id: answerId } })
}

// 返回
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadSurvey()
  fetchAnswers()
})
</script>

<style scoped>
.answer-list-page {
  min-height: 100vh;
  background: #F1F5F9;
  padding: 28px 24px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
}

/* ===== 面包屑导航 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.breadcrumb-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #94A3B8;
  cursor: pointer;
  transition: color 0.2s;
}

.breadcrumb-item:hover {
  color: #2563EB;
}

.breadcrumb-item .el-icon {
  font-size: 14px;
}

.breadcrumb-sep {
  color: #CBD5E1;
  font-weight: 300;
}

.breadcrumb-current {
  color: #2563EB;
  font-weight: 600;
}

.survey-title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: #1E293B;
  line-height: 1.3;
}

.export-btn {
  border-radius: 10px;
  font-weight: 600;
  background: linear-gradient(135deg, #059669, #10B981);
  border: none;
  transition: all 0.3s ease;
}

.export-btn:hover {
  background: linear-gradient(135deg, #047857, #059669);
  box-shadow: 0 4px 16px rgba(5, 150, 105, 0.3);
  transform: translateY(-1px);
}

/* ===== 统计卡片 ===== */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 20px 22px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.stat-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
  flex-shrink: 0;
}

.stat-card-total .stat-card-icon {
  background: linear-gradient(135deg, #2563EB, #3B82F6);
}

.stat-card-today .stat-card-icon {
  background: linear-gradient(135deg, #7C3AED, #A78BFA);
}

.stat-card-duration .stat-card-icon {
  background: linear-gradient(135deg, #0891B2, #22D3EE);
}

.stat-card-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-card-value {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
  line-height: 1.2;
}

.stat-card-label {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 500;
}

/* ===== 表格卡片 ===== */
.table-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2563EB, #7C3AED);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.anonymous-avatar {
  background: #E2E8F0;
  color: #94A3B8;
}

.user-text {
  color: #1E293B;
  font-weight: 500;
}

.anonymous-text {
  color: #94A3B8;
  font-style: italic;
  font-weight: 400;
}

/* 胶囊 action-btn 样式 */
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

.action-detail {
  color: #2563EB;
  background: #EFF6FF;
  border-color: #BFDBFE;
}

.action-detail:hover {
  background: #2563EB;
  color: #fff;
  border-color: #2563EB;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
  transform: translateY(-1px);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .stat-cards {
    grid-template-columns: 1fr;
  }
}
</style>
