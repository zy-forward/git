<template>
  <div class="survey-designer" v-loading="pageLoading">
    <!-- 顶部区域 -->
    <div class="designer-header">
      <div class="header-top">
        <button class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
        <h2 class="page-title">问卷设计器</h2>
        <div class="header-actions">
          <el-button class="preview-btn" @click="handlePreview">预览</el-button>
          <el-button class="save-btn" :loading="saving" @click="handleSave">保存</el-button>
        </div>
      </div>
      <div class="survey-meta">
        <el-input
          v-model="survey.title"
          placeholder="请输入问卷标题"
          class="title-input"
          size="large"
        />
        <el-input
          v-model="survey.description"
          type="textarea"
          :rows="2"
          placeholder="请输入问卷描述（选填）"
          class="desc-input"
        />
      </div>
    </div>

    <!-- 主体区域 -->
    <div class="designer-body">
      <!-- 左侧：题目列表 -->
      <div class="questions-panel">
        <div class="panel-header">
          <span class="panel-title">题目列表（{{ questions.length }}题）</span>
          <el-dropdown @command="addQuestion" trigger="click">
            <el-button class="add-question-btn" :icon="Plus">添加题目</el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="1">单选题</el-dropdown-item>
                <el-dropdown-item :command="2">多选题</el-dropdown-item>
                <el-dropdown-item :command="3">填空题</el-dropdown-item>
                <el-dropdown-item :command="4">评分题</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <div v-if="questions.length === 0" class="empty-hint">
          <el-empty description="暂无题目，请点击上方按钮添加" />
        </div>

        <transition-group name="question-list" tag="div" class="question-list-wrapper">
          <QuestionEdit
            v-for="(q, i) in questions"
            :key="q._uid"
            :question="q"
            :index="i"
            :total="questions.length"
            @update="updateQuestion(i, $event)"
            @delete="deleteQuestion(i)"
            @move-up="moveUp(i)"
            @move-down="moveDown(i)"
          />
        </transition-group>
      </div>

      <!-- 右侧：预览 -->
      <div class="preview-panel">
        <div class="preview-header">
          <div class="preview-header-accent"></div>
          <span class="preview-header-text">题目预览</span>
        </div>
        <div class="preview-content">
          <div v-if="questions.length === 0" class="preview-empty">
            <el-empty description="添加题目后可在此预览" :image-size="80" />
          </div>
          <div v-else class="preview-survey">
            <h3 class="preview-title">{{ survey.title || '未命名问卷' }}</h3>
            <p class="preview-desc">{{ survey.description }}</p>
            <el-divider />
            <QuestionRenderer
              v-for="q in questions"
              :key="q._uid"
              :question="q"
              v-model="previewAnswers[q._uid]"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="问卷预览"
      width="700px"
      destroy-on-close
      class="preview-dialog"
      :append-to-body="true"
    >
      <div class="preview-dialog-body">
        <h2 class="preview-dialog-title">{{ survey.title || '未命名问卷' }}</h2>
        <p class="preview-dialog-desc">{{ survey.description }}</p>
        <el-divider />
        <QuestionRenderer
          v-for="q in questions"
          :key="q._uid"
          :question="q"
          v-model="dialogAnswers[q._uid]"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getSurvey, updateSurvey } from '@/api/survey'
import { getQuestions, batchSaveQuestions } from '@/api/question'
import QuestionEdit from '@/components/QuestionEdit.vue'
import QuestionRenderer from '@/components/QuestionRenderer.vue'

const route = useRoute()
const router = useRouter()
const surveyId = route.params.id

const pageLoading = ref(false)
const saving = ref(false)

const survey = reactive({
  title: '',
  description: ''
})

const questions = ref([])
let uidCounter = 0

const previewAnswers = reactive({})
const dialogAnswers = reactive({})
const previewDialogVisible = ref(false)

const getDefaultOptions = (type) => {
  if (type === 1 || type === 2) return JSON.stringify(['选项1', '选项2'])
  if (type === 3) return JSON.stringify([])
  if (type === 4) return JSON.stringify({ maxScore: 10 })
  return JSON.stringify([])
}

const addQuestion = (type) => {
  const q = {
    _uid: ++uidCounter,
    questionId: null,
    questionType: type,
    content: '',
    options: getDefaultOptions(type),
    sortOrder: questions.value.length,
    isRequired: false,
    jumpRules: JSON.stringify({})
  }
  questions.value.push(q)
}

const updateQuestion = (index, updated) => {
  questions.value[index] = updated
}

const deleteQuestion = async (index) => {
  try {
    await ElMessageBox.confirm('确定删除此题吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    questions.value.splice(index, 1)
    // 重新编号sortOrder
    questions.value.forEach((q, i) => { q.sortOrder = i })
  } catch {
    // cancelled
  }
}

const moveUp = (index) => {
  if (index <= 0) return
  const list = [...questions.value]
  const temp = list[index]
  list[index] = list[index - 1]
  list[index - 1] = temp
  list.forEach((q, i) => { q.sortOrder = i })
  questions.value = list
}

const moveDown = (index) => {
  if (index >= questions.value.length - 1) return
  const list = [...questions.value]
  const temp = list[index]
  list[index] = list[index + 1]
  list[index + 1] = temp
  list.forEach((q, i) => { q.sortOrder = i })
  questions.value = list
}

const handleSave = async () => {
  if (!survey.title.trim()) {
    ElMessage.warning('请输入问卷标题')
    return
  }

  const invalidQ = questions.value.find(q => !q.content.trim())
  if (invalidQ) {
    ElMessage.warning('请填写所有题目的题干内容')
    return
  }

  saving.value = true
  try {
    await updateSurvey(surveyId, {
      title: survey.title,
      description: survey.description
    })

    const questionItems = questions.value.map((q, i) => ({
      questionId: q.questionId,
      questionType: q.questionType,
      content: q.content,
      options: q.options,
      sortOrder: i,
      isRequired: q.isRequired ? 1 : 0,
      jumpRules: q.jumpRules
    }))

    await batchSaveQuestions({
      surveyId: Number(surveyId),
      questions: questionItems
    })
    ElMessage.success('保存成功')
    await loadData()
  } catch {
  } finally {
    saving.value = false
  }
}

const handlePreview = () => {
  previewDialogVisible.value = true
}

const goBack = () => {
  router.push({ name: 'MySurveys' })
}

const loadData = async () => {
  pageLoading.value = true
  try {
    const [surveyRes, questionsRes] = await Promise.all([
      getSurvey(surveyId),
      getQuestions(surveyId)
    ])

    const surveyData = surveyRes.data || surveyRes
    survey.title = surveyData.title || ''
    survey.description = surveyData.description || ''

    const questionsData = questionsRes.data || questionsRes || []
    const qList = Array.isArray(questionsData) ? questionsData : []
    questions.value = qList.map(q => ({
      _uid: ++uidCounter,
      questionId: q.questionId,
      questionType: q.questionType,
      content: q.content || '',
      options: q.options || '[]',
      sortOrder: q.sortOrder || 0,
      isRequired: q.isRequired || false,
      jumpRules: q.jumpRules || '{}'
    }))

    questions.value.sort((a, b) => a.sortOrder - b.sortOrder)
  } catch {
  } finally {
    pageLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* ========== 全局变量 ========== */
.survey-designer {
  --primary: #2563EB;
  --primary-light: #3B82F6;
  --accent: #7C3AED;
  --bg: #F1F5F9;
  --card: #FFFFFF;
  --text-primary: #1E293B;
  --text-secondary: #64748B;
  --text-muted: #94A3B8;
  --border: #E2E8F0;
  --shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04), 0 1px 2px rgba(0, 0, 0, 0.06);
  --shadow-md: 0 4px 12px rgba(0, 0, 0, 0.06), 0 2px 4px rgba(0, 0, 0, 0.04);
  --shadow-lg: 0 10px 25px rgba(0, 0, 0, 0.08), 0 4px 10px rgba(0, 0, 0, 0.04);
  --radius: 12px;
  --radius-sm: 8px;
  --gradient: linear-gradient(135deg, #2563EB 0%, #7C3AED 100%);

  max-width: 1440px;
  margin: 0 auto;
  padding: 24px;
  min-height: 100vh;
  background: var(--bg);
}

/* ========== 顶部区域 ========== */
.designer-header {
  background: var(--card);
  border-radius: var(--radius);
  padding: 24px 28px;
  margin-bottom: 24px;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border);
}

.header-top {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  background: transparent;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  color: var(--primary);
  border-color: var(--primary);
  background: rgba(37, 99, 235, 0.04);
}

.page-title {
  flex: 1;
  margin: 0 0 0 16px;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.preview-btn {
  border: 1.5px solid var(--primary) !important;
  color: var(--primary) !important;
  background: transparent !important;
  border-radius: var(--radius-sm) !important;
  font-weight: 500 !important;
  padding: 8px 18px !important;
  height: 36px !important;
  transition: all 0.2s ease !important;
}

.preview-btn:hover {
  background: rgba(37, 99, 235, 0.06) !important;
  border-color: var(--primary) !important;
}

.save-btn {
  background: var(--gradient) !important;
  border: none !important;
  border-radius: var(--radius-sm) !important;
  color: #fff !important;
  font-weight: 600 !important;
  padding: 8px 22px !important;
  height: 36px !important;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3) !important;
  transition: all 0.2s ease !important;
}

.save-btn:hover {
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4) !important;
  transform: translateY(-1px);
}

/* ========== 问卷元信息输入 ========== */
.survey-meta {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.title-input :deep(.el-input__wrapper) {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  border-radius: var(--radius-sm);
  box-shadow: 0 0 0 1px var(--border) !important;
  padding: 8px 14px;
  transition: all 0.2s ease;
}

.title-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary) !important;
}

.title-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--primary) !important;
}

.title-input :deep(.el-input__inner) {
  color: var(--text-primary);
}

.title-input :deep(.el-input__inner::placeholder) {
  color: var(--text-muted);
  font-weight: 400;
}

.desc-input :deep(.el-textarea__inner) {
  border-radius: var(--radius-sm);
  border-color: var(--border);
  font-size: 14px;
  color: var(--text-secondary);
  padding: 10px 14px;
  transition: all 0.2s ease;
}

.desc-input :deep(.el-textarea__inner:hover) {
  border-color: var(--primary);
}

.desc-input :deep(.el-textarea__inner:focus) {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.12);
}

.desc-input :deep(.el-textarea__inner::placeholder) {
  color: var(--text-muted);
}

/* ========== 主体两栏布局 ========== */
.designer-body {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

/* ========== 左侧题目面板 ========== */
.questions-panel {
  flex: 1;
  min-width: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.panel-title {
  font-weight: 700;
  font-size: 17px;
  color: var(--text-primary);
  letter-spacing: -0.01em;
}

.add-question-btn {
  background: var(--gradient) !important;
  border: none !important;
  border-radius: var(--radius-sm) !important;
  color: #fff !important;
  font-weight: 600 !important;
  padding: 9px 20px !important;
  height: 38px !important;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25) !important;
  transition: all 0.2s ease !important;
}

.add-question-btn:hover {
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.35) !important;
  transform: translateY(-1px);
}

.question-list-wrapper {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.empty-hint {
  padding: 60px 0;
  background: var(--card);
  border-radius: var(--radius);
  border: 1px dashed var(--border);
}

/* ========== 右侧预览面板 ========== */
.preview-panel {
  width: 400px;
  flex-shrink: 0;
  background: var(--card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border);
  position: sticky;
  top: 24px;
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  overflow-x: hidden;
}

.preview-panel::-webkit-scrollbar {
  width: 4px;
}

.preview-panel::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 4px;
}

.preview-panel::-webkit-scrollbar-track {
  background: transparent;
}

.preview-header {
  position: relative;
  padding: 16px 20px;
  font-weight: 600;
  font-size: 15px;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border);
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.04) 0%, rgba(124, 58, 237, 0.04) 100%);
  border-radius: var(--radius) var(--radius) 0 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.preview-header-accent {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient);
  border-radius: var(--radius) var(--radius) 0 0;
}

.preview-header-text {
  margin-top: 2px;
}

.preview-content {
  padding: 20px;
}

.preview-empty {
  padding: 24px 0;
}

.preview-survey {
  animation: fadeIn 0.3s ease;
}

.preview-title {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.preview-desc {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.preview-survey :deep(.el-divider) {
  margin: 16px 0;
  border-color: var(--border);
}

/* ========== 过渡动画 ========== */
.question-list-move {
  transition: transform 0.35s ease;
}

.question-list-enter-active,
.question-list-leave-active {
  transition: all 0.35s ease;
}

.question-list-enter-from {
  opacity: 0;
  transform: translateY(-12px);
}

.question-list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

/* ========== 预览对话框 ========== */
:deep(.preview-dialog .el-dialog) {
  border-radius: 16px !important;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.12), 0 8px 20px rgba(0, 0, 0, 0.06);
}

:deep(.preview-dialog .el-dialog__header) {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.06) 0%, rgba(124, 58, 237, 0.06) 100%);
  border-bottom: 1px solid var(--border);
  padding: 18px 24px;
  margin-right: 0;
}

:deep(.preview-dialog .el-dialog__title) {
  font-weight: 700;
  font-size: 17px;
  color: var(--text-primary);
}

:deep(.preview-dialog .el-dialog__body) {
  padding: 24px;
}

:deep(.preview-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: var(--text-secondary);
}

.preview-dialog-body {
  max-height: 65vh;
  overflow-y: auto;
  padding: 4px;
}

.preview-dialog-body::-webkit-scrollbar {
  width: 4px;
}

.preview-dialog-body::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 4px;
}

.preview-dialog-title {
  margin: 0 0 8px 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
}

.preview-dialog-desc {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.preview-dialog-body :deep(.el-divider) {
  margin: 18px 0;
  border-color: var(--border);
}

/* ========== 响应式 ========== */
@media (max-width: 900px) {
  .survey-designer {
    padding: 16px;
  }

  .designer-body {
    flex-direction: column;
  }

  .preview-panel {
    width: 100%;
    position: static;
    max-height: none;
  }

  .designer-header {
    padding: 18px 20px;
  }

  .header-top {
    flex-wrap: wrap;
    gap: 10px;
  }

  .page-title {
    margin-left: 12px;
    font-size: 18px;
  }
}

/* ========== 动画 ========== */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
