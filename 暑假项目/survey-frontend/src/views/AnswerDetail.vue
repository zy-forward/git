<template>
  <div class="answer-detail-page" v-loading="pageLoading">
    <div class="page-container">
      <!-- 顶部基本信息卡片 -->
      <div class="detail-header">
        <div class="header-gradient-bar"></div>
        <div class="header-content">
          <h2 class="page-title">答卷详情</h2>
          <div class="info-cards">
            <div class="info-card">
              <div class="info-card-icon info-icon-user">
                <el-icon><User /></el-icon>
              </div>
              <div class="info-card-body">
                <span class="info-label">填写人</span>
                <span v-if="answerInfo.userId" class="info-value">{{ answerInfo.user?.username || answerInfo.user?.nickname || `用户${answerInfo.userId}` }}</span>
                <span v-else class="info-value anonymous">匿名用户</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-card-icon info-icon-ip">
                <el-icon><Location /></el-icon>
              </div>
              <div class="info-card-body">
                <span class="info-label">填写IP</span>
                <span class="info-value">{{ answerInfo.ip || '-' }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-card-icon info-icon-time">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="info-card-body">
                <span class="info-label">提交时间</span>
                <span class="info-value">{{ answerInfo.submitTime || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 逐题展示答案 -->
      <div class="answers-section">
        <div v-if="detailList.length === 0 && !pageLoading" class="empty-hint">
          <el-empty description="暂无答题数据" />
        </div>

        <transition-group name="card-stagger" tag="div" class="answers-list">
          <div
            v-for="(item, i) in detailList"
            :key="item.questionId || i"
            class="answer-card"
            :class="'type-' + (item.questionType || 1)"
            :style="{ animationDelay: i * 0.08 + 's' }"
          >
            <div class="card-header">
              <span class="question-number-badge" :class="'badge-type-' + (item.questionType || 1)">
                第 {{ i + 1 }} 题
              </span>
              <el-tag :type="typeTagColor(item.questionType)" size="small" disable-transitions effect="light" round>
                {{ typeLabel(item.questionType) }}
              </el-tag>
            </div>
            <div class="card-content">{{ item.content }}</div>
            <div class="card-answer" :class="'answer-type-' + (item.questionType || 1)">
              <!-- 单选/多选答案：标签展示 -->
              <template v-if="item.questionType === 1 || item.questionType === 2">
                <span class="answer-icon">
                  <el-icon v-if="item.questionType === 1"><Check /></el-icon>
                  <el-icon v-else><Grid /></el-icon>
                </span>
                <div class="answer-tags" v-if="item.answerContent">
                  <span
                    v-for="opt in item.answerContent.split(',')"
                    :key="opt"
                    class="answer-tag"
                    :class="item.questionType === 1 ? 'tag-radio' : 'tag-checkbox'"
                  >{{ opt.trim() }}</span>
                </div>
                <span v-else class="answer-empty">未作答</span>
              </template>
              <!-- 填空题：引用块样式 -->
              <template v-else-if="item.questionType === 3">
                <span class="answer-icon">
                  <el-icon><EditPen /></el-icon>
                </span>
                <div class="answer-blockquote" v-if="item.answerContent">{{ item.answerContent }}</div>
                <span v-else class="answer-empty">未作答</span>
              </template>
              <!-- 评分题：大号分数 + 星级 -->
              <template v-else-if="item.questionType === 4">
                <span class="answer-icon">
                  <el-icon><Star /></el-icon>
                </span>
                <div class="answer-rate-wrapper" v-if="item.answerContent">
                  <span class="rate-score">{{ item.answerContent }}</span>
                  <span class="rate-max">/ {{ getRateMax(item) }}</span>
                  <el-rate
                    :model-value="Number(item.answerContent) || 0"
                    :max="getRateMax(item)"
                    disabled
                    class="rate-stars"
                  />
                </div>
                <span v-else class="answer-empty">未作答</span>
              </template>
              <!-- 默认 -->
              <template v-else>
                <span class="answer-icon">
                  <el-icon><Document /></el-icon>
                </span>
                <span class="answer-text">{{ item.answerContent || '未作答' }}</span>
              </template>
            </div>
          </div>
        </transition-group>
      </div>

      <!-- 底部操作 -->
      <div class="bottom-actions">
        <button class="action-btn action-back" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>返回答卷列表
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, User, Location, Clock, Check, Grid, EditPen, Star, Document } from '@element-plus/icons-vue'
import { getAnswerDetail } from '@/api/answer'

const route = useRoute()
const router = useRouter()
const answerId = route.params.id

const pageLoading = ref(false)
const answerInfo = ref({})
const detailList = ref([])

// 题型标签
const typeLabel = (type) => {
  const map = { 1: '单选题', 2: '多选题', 3: '填空题', 4: '评分题' }
  return map[type] || '未知'
}

const typeTagColor = (type) => {
  const map = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }
  return map[type] || 'info'
}

// 获取评分题最大分值
const getRateMax = (item) => {
  try {
    const opts = JSON.parse(item.options || '{}')
    return opts.maxScore || 10
  } catch {
    return 10
  }
}

// 加载答卷详情
const loadDetail = async () => {
  pageLoading.value = true
  try {
    const res = await getAnswerDetail(answerId)
    const result = res.data || res

    // 主表信息
    const answerData = result.answer || {}
    answerInfo.value = {
      answerId: answerData.answerId,
      userId: answerData.userId,
      user: answerData.user || null,
      ip: answerData.fillIp,
      submitTime: answerData.submitTime
    }

    // 明细列表
    detailList.value = (result.items || []).sort(
      (a, b) => (a.sortOrder || 0) - (b.sortOrder || 0)
    )
  } catch {
    // error handled by interceptor
  } finally {
    pageLoading.value = false
  }
}

// 返回答卷列表
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.answer-detail-page {
  min-height: 100vh;
  background: #F1F5F9;
  padding: 28px 24px;
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
}

/* ===== 顶部信息卡片 ===== */
.detail-header {
  background: #FFFFFF;
  border-radius: 14px;
  overflow: hidden;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
}

.header-gradient-bar {
  height: 4px;
  background: linear-gradient(90deg, #2563EB, #7C3AED);
}

.header-content {
  padding: 24px 28px;
}

.page-title {
  margin: 0 0 20px;
  font-size: 22px;
  font-weight: 700;
  color: #1E293B;
}

.info-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: #F8FAFC;
  border-radius: 12px;
  border: 1px solid #F1F5F9;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.info-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
}

.info-card-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  flex-shrink: 0;
}

.info-icon-user {
  background: linear-gradient(135deg, #2563EB, #3B82F6);
}

.info-icon-ip {
  background: linear-gradient(135deg, #7C3AED, #A78BFA);
}

.info-icon-time {
  background: linear-gradient(135deg, #0891B2, #22D3EE);
}

.info-card-body {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.info-label {
  font-size: 12px;
  color: #94A3B8;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 14px;
  color: #1E293B;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-value.anonymous {
  color: #94A3B8;
  font-style: italic;
  font-weight: 400;
}

/* ===== 答案区域 ===== */
.answers-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.answers-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.answer-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 24px 28px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  position: relative;
  overflow: hidden;
  animation: cardFadeInUp 0.4s ease both;
}

.answer-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  border-radius: 0 2px 2px 0;
}

.answer-card.type-1::before { background: linear-gradient(180deg, #2563EB, #3B82F6); }
.answer-card.type-2::before { background: linear-gradient(180deg, #059669, #10B981); }
.answer-card.type-3::before { background: linear-gradient(180deg, #D97706, #F59E0B); }
.answer-card.type-4::before { background: linear-gradient(180deg, #DC2626, #EF4444); }

.answer-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.06), 0 2px 8px rgba(0, 0, 0, 0.04);
}

@keyframes cardFadeInUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

/* 渐变圆角方块徽章 - 与 FillSurvey 一致 */
.question-number-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 3px 14px;
  font-size: 13px;
  font-weight: 700;
  border-radius: 20px;
  color: #FFFFFF;
  letter-spacing: 0.5px;
}

.badge-type-1 { background: linear-gradient(135deg, #2563EB, #3B82F6); }
.badge-type-2 { background: linear-gradient(135deg, #22C55E, #4ADE80); }
.badge-type-3 { background: linear-gradient(135deg, #F59E0B, #FBBF24); }
.badge-type-4 { background: linear-gradient(135deg, #EF4444, #F87171); }

.card-content {
  font-size: 15px;
  color: #1E293B;
  font-weight: 600;
  line-height: 1.7;
  margin-bottom: 14px;
}

.card-answer {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px 18px;
  background: #F8FAFC;
  border-radius: 10px;
  border: 1px solid #F1F5F9;
}

.answer-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  flex-shrink: 0;
  font-size: 14px;
  margin-top: 1px;
}

.answer-type-1 .answer-icon {
  background: #EFF6FF;
  color: #2563EB;
}

.answer-type-2 .answer-icon {
  background: #ECFDF5;
  color: #059669;
}

.answer-type-3 .answer-icon {
  background: #FFFBEB;
  color: #D97706;
}

.answer-type-4 .answer-icon {
  background: #FEF2F2;
  color: #EF4444;
}

/* 单选/多选标签 */
.answer-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.answer-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.tag-radio {
  background: #EFF6FF;
  color: #2563EB;
  border: 1px solid #BFDBFE;
}

.tag-checkbox {
  background: #ECFDF5;
  color: #059669;
  border: 1px solid #A7F3D0;
}

/* 填空题引用块 */
.answer-blockquote {
  position: relative;
  padding: 10px 16px;
  background: #FFFBEB;
  border-left: 3px solid #F59E0B;
  border-radius: 0 8px 8px 0;
  font-size: 14px;
  color: #1E293B;
  line-height: 1.7;
  font-weight: 400;
  flex: 1;
  min-width: 0;
}

/* 评分题 */
.answer-rate-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.rate-score {
  font-size: 28px;
  font-weight: 800;
  color: #EF4444;
  line-height: 1;
}

.rate-max {
  font-size: 14px;
  color: #94A3B8;
  font-weight: 500;
}

.rate-stars {
  margin-left: 4px;
}

.answer-empty {
  font-size: 13px;
  color: #CBD5E1;
  font-style: italic;
}

.answer-text {
  font-size: 14px;
  color: #1E293B;
  line-height: 1.6;
  font-weight: 500;
}

.empty-hint {
  padding: 48px 0;
}

/* 交错入场动画 */
.card-stagger-enter-active {
  transition: all 0.4s ease;
}

.card-stagger-leave-active {
  transition: all 0.3s ease;
}

.card-stagger-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.card-stagger-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* ===== 底部操作 ===== */
.bottom-actions {
  display: flex;
  justify-content: center;
  padding: 36px 0 16px;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 8px 22px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  line-height: 1.5;
  background: transparent;
}

.action-btn .el-icon {
  font-size: 15px;
}

.action-back {
  color: #2563EB;
  background: #EFF6FF;
  border-color: #BFDBFE;
}

.action-back:hover {
  background: #2563EB;
  color: #fff;
  border-color: #2563EB;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
  transform: translateY(-1px);
}

@media (max-width: 768px) {
  .info-cards {
    grid-template-columns: 1fr;
  }
  .info-card {
    padding: 12px 14px;
  }
}
</style>
