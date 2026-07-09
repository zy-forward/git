<template>
  <div class="fill-survey" v-loading="pageLoading">
    <div class="survey-container">
      <!-- 问卷标题区 -->
      <div class="survey-header">
        <h1 class="survey-title">{{ survey.title }}</h1>
        <div class="title-underline"></div>
        <p class="survey-desc" v-if="survey.description">{{ survey.description }}</p>
        <div class="header-divider"></div>
      </div>

      <!-- 加载失败提示 -->
      <div v-if="loadError" class="error-block">
        <el-result icon="warning" :title="loadError">
          <template #extra>
            <el-button type="primary" @click="loadData" class="reload-btn">重新加载</el-button>
          </template>
        </el-result>
      </div>

      <!-- 题目区 -->
      <div v-else class="questions-area">
        <div v-if="visibleQuestions.length === 0" class="empty-hint">
          <el-empty description="暂无题目" />
        </div>

        <transition-group name="question-fade" tag="div" class="questions-list">
          <div
            v-for="(q, i) in visibleQuestions"
            :key="q.questionId || q._uid"
            class="question-card"
            :class="[
              'question-type-' + q.questionType,
              { 'question-required-invalid': invalidSet.has(q.questionId) }
            ]"
            :style="{ animationDelay: i * 0.08 + 's' }"
          >
            <div class="question-card-header">
              <span class="question-number-badge" :class="'badge-type-' + q.questionType">
                第 {{ getVisibleIndex(q) }} 题
              </span>
              <span class="question-type-label" :class="'label-type-' + q.questionType">
                {{ q.questionType === 1 ? '单选' : q.questionType === 2 ? '多选' : q.questionType === 3 ? '填空' : '评分' }}
              </span>
            </div>
            <QuestionRenderer
              :question="q"
              v-model="answers[q.questionId]"
            />
          </div>
        </transition-group>

        <!-- 提交区 -->
        <div class="submit-area" v-if="visibleQuestions.length > 0">
          <button
            class="submit-btn"
            :class="{ 'submit-btn-loading': submitting }"
            :disabled="submitting"
            @click="handleSubmit"
          >
            <span v-if="submitting" class="submit-spinner"></span>
            <span>{{ submitting ? '提交中...' : '提交问卷' }}</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPublicSurvey } from '@/api/survey'
import { getQuestions } from '@/api/question'
import { submitAnswer } from '@/api/answer'
import QuestionRenderer from '@/components/QuestionRenderer.vue'

const route = useRoute()
const router = useRouter()
const surveyId = route.params.id

const pageLoading = ref(false)
const loadError = ref('')
const submitting = ref(false)

const survey = reactive({
  title: '',
  description: ''
})

const allQuestions = ref([])
const answers = reactive({})
const invalidSet = ref(new Set())

// 解析跳题规则
const parseJumpRules = (jumpRulesStr) => {
  try {
    return JSON.parse(jumpRulesStr || '{}')
  } catch {
    return {}
  }
}

// 计算可见题目（逻辑跳题核心）
const visibleQuestions = computed(() => {
  const questions = allQuestions.value
  if (questions.length === 0) return []

  // 记录被跳过的题号集合（题号从1开始）
  const skippedNumbers = new Set()

  // 按顺序遍历所有题目，根据当前答案判断跳题
  for (let i = 0; i < questions.length; i++) {
    const q = questions[i]
    const questionNumber = i + 1 // 题号从1开始

    // 如果当前题被跳过，则跳过判断（被跳过的题答案不参与逻辑）
    if (skippedNumbers.has(questionNumber)) continue

    // 获取当前题的答案
    const currentAnswer = answers[q.questionId]
    if (!currentAnswer) continue

    // 获取跳题规则
    const rules = parseJumpRules(q.jumpRules)

    // 单选题：答案就是选中的选项文字
    if (q.questionType === 1) {
      const target = rules[currentAnswer]
      if (target && target > 0) {
        // 跳过当前题到目标题之间的所有题目
        for (let n = questionNumber + 1; n < target; n++) {
          skippedNumbers.add(n)
        }
      }
    }

    // 多选题：答案用逗号分隔，取最后一个触发跳题的规则
    if (q.questionType === 2) {
      const selectedOptions = currentAnswer.split(',').filter(Boolean)
      let maxTarget = 0
      for (const opt of selectedOptions) {
        const target = rules[opt]
        if (target && target > 0 && target > maxTarget) {
          maxTarget = target
        }
      }
      if (maxTarget > 0) {
        for (let n = questionNumber + 1; n < maxTarget; n++) {
          skippedNumbers.add(n)
        }
      }
    }
  }

  // 返回未被跳过的题目
  return questions.filter((q, i) => !skippedNumbers.has(i + 1))
})

// 获取题目在可见列表中的序号
const getVisibleIndex = (question) => {
  const idx = visibleQuestions.value.findIndex(q => q.questionId === question.questionId)
  return idx >= 0 ? idx + 1 : 1
}

// 加载数据
const loadData = async () => {
  pageLoading.value = true
  loadError.value = ''
  try {
    const [surveyRes, questionsRes] = await Promise.all([
      getPublicSurvey(surveyId),
      getQuestions(surveyId)
    ])

    const surveyData = surveyRes.data || surveyRes
    survey.title = surveyData.title || ''
    survey.description = surveyData.description || ''

    const questionsData = questionsRes.data || questionsRes || []
    const qList = Array.isArray(questionsData) ? questionsData : []
    allQuestions.value = qList.map(q => ({
      ...q,
      _uid: q.questionId
    })).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))

    // 初始化answers
    allQuestions.value.forEach(q => {
      if (answers[q.questionId] === undefined) {
        answers[q.questionId] = ''
      }
    })
  } catch (e) {
    loadError.value = '问卷加载失败，请检查链接是否正确'
  } finally {
    pageLoading.value = false
  }
}

// 必填校验
const validateRequired = () => {
  invalidSet.value = new Set()
  let valid = true

  for (const q of visibleQuestions.value) {
    if (q.isRequired) {
      const answer = answers[q.questionId]
      if (!answer || (typeof answer === 'string' && !answer.trim())) {
        invalidSet.value.add(q.questionId)
        valid = false
      }
    }
  }

  if (!valid) {
    ElMessage.warning('请完成所有必填题目')
  }
  return valid
}

// 提交问卷
const handleSubmit = async () => {
  if (!validateRequired()) return

  submitting.value = true
  try {
    const items = []
    for (const q of visibleQuestions.value) {
      const answer = answers[q.questionId]
      items.push({
        questionId: q.questionId,
        answerContent: answer || ''
      })
    }

    await submitAnswer({
      surveyId: Number(surveyId),
      items
    })

    ElMessage.success('提交成功')
    router.push('/success')
  } catch {
    // error handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* ===== 页面背景 ===== */
.fill-survey {
  min-height: 100vh;
  background: linear-gradient(160deg, #EFF6FF 0%, #F8FAFC 50%, #FFFFFF 100%);
  padding: 40px 20px 60px;
}

/* ===== 问卷容器 ===== */
.survey-container {
  max-width: 800px;
  margin: 0 auto;
  background: #FFFFFF;
  border-radius: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 20px 50px -12px rgba(37, 99, 235, 0.12);
  padding: 48px 44px;
  position: relative;
  overflow: hidden;
}

.survey-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #2563EB, #7C3AED, #2563EB);
  border-radius: 20px 20px 0 0;
}

/* ===== 标题区域 ===== */
.survey-header {
  text-align: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
}

.survey-title {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 800;
  color: #1E293B;
  letter-spacing: 0.5px;
  line-height: 1.3;
}

.title-underline {
  width: 80px;
  height: 4px;
  margin: 0 auto 16px;
  border-radius: 2px;
  background: linear-gradient(90deg, #2563EB, #7C3AED);
}

.survey-desc {
  margin: 0 0 20px;
  font-size: 15px;
  color: #94A3B8;
  line-height: 1.7;
}

.header-divider {
  height: 1px;
  margin: 0 0 28px;
  background: linear-gradient(90deg, transparent, #CBD5E1, #2563EB, #CBD5E1, transparent);
  border: none;
}

/* ===== 题目列表 ===== */
.questions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.questions-area {
  padding: 0;
}

/* ===== 题目卡片 ===== */
.question-card {
  padding: 24px 28px;
  border: 1px solid #F1F5F9;
  border-radius: 14px;
  background: #FFFFFF;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  animation: cardFadeIn 0.5s ease both;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.question-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 12px;
  bottom: 12px;
  width: 4px;
  border-radius: 0 4px 4px 0;
  transition: all 0.3s ease;
}

/* 题目类型左侧色条 */
.question-type-1::before { background: #2563EB; }
.question-type-2::before { background: #22C55E; }
.question-type-3::before { background: #F59E0B; }
.question-type-4::before { background: #EF4444; }

.question-card:hover {
  border-color: #E2E8F0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  transform: translateY(-1px);
}

/* ===== 题目卡片头部 ===== */
.question-card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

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

.question-type-label {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
  letter-spacing: 0.5px;
}

.label-type-1 {
  color: #2563EB;
  background: #EFF6FF;
}

.label-type-2 {
  color: #22C55E;
  background: #F0FDF4;
}

.label-type-3 {
  color: #F59E0B;
  background: #FFFBEB;
}

.label-type-4 {
  color: #EF4444;
  background: #FEF2F2;
}

/* ===== 必填校验无效状态 ===== */
.question-card.question-required-invalid {
  border-color: #FCA5A5;
  background: #FEF2F2;
  animation: shakeHighlight 0.5s ease;
}

.question-card.question-required-invalid::before {
  background: #EF4444 !important;
}

.question-card.question-required-invalid:hover {
  border-color: #F87171;
  box-shadow: 0 4px 16px rgba(239, 68, 68, 0.12);
}

/* ===== 空状态 ===== */
.empty-hint {
  padding: 60px 0;
}

/* ===== 提交区域 ===== */
.submit-area {
  text-align: center;
  padding: 40px 0 16px;
}

.submit-btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-width: 240px;
  height: 52px;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
  color: #FFFFFF;
  background: linear-gradient(135deg, #2563EB, #4F46E5);
  border: none;
  border-radius: 14px;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.35);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #1D4ED8, #4338CA);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.submit-btn:hover:not(:disabled)::before {
  opacity: 1;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(37, 99, 235, 0.4);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.submit-btn:disabled {
  cursor: not-allowed;
  opacity: 0.85;
}

.submit-btn span {
  position: relative;
  z-index: 1;
}

.submit-spinner {
  width: 18px;
  height: 18px;
  border: 2.5px solid rgba(255, 255, 255, 0.3);
  border-top-color: #FFFFFF;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

/* ===== 重新加载按钮 ===== */
.reload-btn {
  background: linear-gradient(135deg, #2563EB, #4F46E5) !important;
  border: none !important;
  border-radius: 10px !important;
  padding: 10px 28px !important;
  font-weight: 600 !important;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

/* ===== 错误区块 ===== */
.error-block {
  padding: 24px 0;
}

/* ===== 卡片淡入动画（交错出现） ===== */
@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ===== 必填校验抖动高亮动画 ===== */
@keyframes shakeHighlight {
  0%, 100% { transform: translateX(0); }
  15% { transform: translateX(-4px); }
  30% { transform: translateX(4px); }
  45% { transform: translateX(-3px); }
  60% { transform: translateX(3px); }
  75% { transform: translateX(-1px); }
}

/* ===== 加载旋转动画 ===== */
@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ===== 题目淡入淡出动画（transition-group） ===== */
.question-fade-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.question-fade-leave-active {
  transition: all 0.25s ease;
}

.question-fade-enter-from {
  opacity: 0;
  transform: translateY(16px);
}

.question-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* ===== QuestionRenderer 子组件样式覆盖 ===== */
.question-card :deep(.question-renderer) {
  padding: 12px 0 4px;
}

.question-card :deep(.question-title) {
  font-size: 15px;
  color: #1E293B;
  margin-bottom: 14px;
  line-height: 1.7;
}

.question-card :deep(.question-index) {
  display: none;
}

.question-card :deep(.required-mark) {
  color: #EF4444;
  font-weight: 800;
  font-size: 18px;
  margin: 0 3px;
  vertical-align: middle;
}

.question-card :deep(.question-content) {
  font-weight: 600;
  color: #1E293B;
}

/* 单选/多选选项卡片化 */
.question-card :deep(.question-options) {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.question-card :deep(.option-radio),
.question-card :deep(.option-checkbox) {
  display: flex;
  align-items: center;
  margin: 0;
  margin-left: 0 !important;
  padding: 12px 18px;
  border: 1px solid #E2E8F0;
  border-radius: 10px;
  background: #F8FAFC;
  transition: all 0.2s ease;
  cursor: pointer;
}

.question-card :deep(.option-radio:hover),
.question-card :deep(.option-checkbox:hover) {
  border-color: #93C5FD;
  background: #EFF6FF;
  transform: translateX(4px);
}

.question-card :deep(.option-radio.is-checked),
.question-card :deep(.option-checkbox.is-checked) {
  border-color: #2563EB;
  background: #EFF6FF;
  box-shadow: 0 0 0 1px #2563EB;
}

/* 填空题文本框 */
.question-card :deep(.el-textarea__inner) {
  border-radius: 10px;
  border: 1px solid #E2E8F0;
  background: #F8FAFC;
  padding: 14px 16px;
  font-size: 14px;
  line-height: 1.7;
  transition: all 0.2s ease;
}

.question-card :deep(.el-textarea__inner:focus) {
  border-color: #2563EB;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
  background: #FFFFFF;
}

/* 评分组件 */
.question-card :deep(.rate-wrapper) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 4px;
}

.question-card :deep(.el-rate) {
  height: 32px;
}

.question-card :deep(.el-rate__icon) {
  font-size: 28px;
}

.question-card :deep(.rate-label) {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 500;
}

.question-card :deep(.required-tip) {
  margin-top: 10px;
  font-size: 13px;
  color: #EF4444;
  font-weight: 500;
  padding-left: 2px;
}

/* ===== 响应式适配 ===== */
@media (max-width: 640px) {
  .fill-survey {
    padding: 16px 10px 40px;
  }

  .survey-container {
    padding: 28px 20px;
    border-radius: 16px;
  }

  .survey-title {
    font-size: 22px;
  }

  .question-card {
    padding: 18px 18px;
    border-radius: 12px;
  }

  .submit-btn {
    min-width: 200px;
    height: 48px;
    font-size: 16px;
  }
}
</style>
