<template>
  <el-card class="question-edit-card" :class="'type-' + question.questionType" shadow="hover">
    <div class="card-header">
      <div class="header-left">
        <span class="question-index-badge">{{ index + 1 }}</span>
        <el-tag :type="typeTagColor" size="small" disable-transitions effect="plain" class="type-tag">{{ typeLabel }}</el-tag>
      </div>
      <div class="header-right">
        <el-button :icon="Top" circle size="small" :disabled="index === 0" @click="$emit('moveUp')" title="上移" />
        <el-button :icon="Bottom" circle size="small" :disabled="index === total - 1" @click="$emit('moveDown')" title="下移" />
        <el-button :icon="Delete" circle size="small" type="danger" @click="$emit('delete')" title="删除" />
      </div>
    </div>

    <el-form label-position="top" class="question-form">
      <el-form-item label="题干">
        <el-input
          :model-value="question.content"
          @update:model-value="updateField('content', $event)"
          placeholder="请输入题干内容"
        />
      </el-form-item>

      <!-- 单选/多选：选项编辑 -->
      <el-form-item v-if="question.questionType === 1 || question.questionType === 2" label="选项">
        <div class="option-list">
          <div v-for="(opt, i) in localOptions" :key="i" class="option-item">
            <span class="option-letter" :class="'letter-' + (i % 6)">{{ String.fromCharCode(65 + i) }}</span>
            <el-input
              :model-value="opt"
              @update:model-value="updateOption(i, $event)"
              placeholder="请输入选项内容"
              class="option-input"
            />
            <el-button
              :icon="Minus"
              circle
              size="small"
              type="danger"
              @click="removeOption(i)"
              :disabled="localOptions.length <= 2"
            />
          </div>
          <el-button :icon="Plus" size="small" @click="addOption" class="add-option-btn">
            添加选项
          </el-button>
        </div>
      </el-form-item>

      <!-- 评分题：最高分设置 -->
      <el-form-item v-if="question.questionType === 4" label="最高分">
        <el-input-number
          :model-value="maxScore"
          @update:model-value="updateMaxScore"
          :min="1"
          :max="100"
        />
      </el-form-item>

      <!-- 必填开关 -->
      <el-form-item label="必填">
        <el-switch
          :model-value="question.isRequired"
          @update:model-value="updateField('isRequired', $event)"
        />
      </el-form-item>

      <!-- 逻辑跳题配置 -->
      <el-form-item v-if="question.questionType === 1 || question.questionType === 2">
        <el-button size="small" @click="jumpRuleVisible = !jumpRuleVisible">
          {{ jumpRuleVisible ? '收起跳题规则' : '配置跳题规则' }}
        </el-button>
        <div v-if="jumpRuleVisible" class="jump-rules">
          <p class="jump-hint">为每个选项配置跳转目标题号（"不跳转"表示按顺序作答）</p>
          <div v-for="(opt, i) in localOptions" :key="i" class="jump-rule-item">
            <span class="jump-option-label">{{ opt }}：</span>
            <el-select
              :model-value="getJumpTarget(opt)"
              @update:model-value="setJumpTarget(opt, $event)"
              placeholder="不跳转"
              clearable
              class="jump-select"
            >
              <el-option label="不跳转" :value="0" />
              <el-option
                v-for="n in total"
                :key="n"
                :label="`跳到第 ${n} 题`"
                :value="n"
                :disabled="n === index + 1"
              />
            </el-select>
          </div>
        </div>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Top, Bottom, Delete, Plus, Minus } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  index: { type: Number, required: true },
  total: { type: Number, required: true }
})

const emit = defineEmits(['update', 'delete', 'moveUp', 'moveDown'])

const jumpRuleVisible = ref(false)

const typeLabel = computed(() => {
  const map = { 1: '单选题', 2: '多选题', 3: '填空题', 4: '评分题' }
  return map[props.question.questionType] || '未知'
})

const typeTagColor = computed(() => {
  const map = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }
  return map[props.question.questionType] || 'info'
})

const localOptions = computed(() => {
  try {
    return JSON.parse(props.question.options || '[]')
  } catch {
    return []
  }
})

const maxScore = computed(() => {
  try {
    const opts = JSON.parse(props.question.options || '{}')
    return opts.maxScore || 10
  } catch {
    return 10
  }
})

const jumpRules = computed(() => {
  try {
    return JSON.parse(props.question.jumpRules || '{}')
  } catch {
    return {}
  }
})

const updateField = (field, value) => {
  emit('update', { ...props.question, [field]: value })
}

const updateOption = (i, value) => {
  const opts = [...localOptions.value]
  const oldOpt = opts[i]
  opts[i] = value
  // 更新跳题规则中的 key
  const rules = { ...jumpRules.value }
  if (rules[oldOpt] !== undefined) {
    rules[value] = rules[oldOpt]
    delete rules[oldOpt]
  }
  emit('update', {
    ...props.question,
    options: JSON.stringify(opts),
    jumpRules: JSON.stringify(rules)
  })
}

const addOption = () => {
  const opts = [...localOptions.value, '新选项']
  emit('update', { ...props.question, options: JSON.stringify(opts) })
}

const removeOption = (i) => {
  const opts = [...localOptions.value]
  const removed = opts.splice(i, 1)[0]
  const rules = { ...jumpRules.value }
  delete rules[removed]
  emit('update', {
    ...props.question,
    options: JSON.stringify(opts),
    jumpRules: JSON.stringify(rules)
  })
}

const updateMaxScore = (value) => {
  emit('update', {
    ...props.question,
    options: JSON.stringify({ maxScore: value })
  })
}

const getJumpTarget = (optionText) => {
  const rules = jumpRules.value
  return rules[optionText] || 0
}

const setJumpTarget = (optionText, target) => {
  const rules = { ...jumpRules.value }
  if (target && target > 0) {
    rules[optionText] = target
  } else {
    delete rules[optionText]
  }
  emit('update', { ...props.question, jumpRules: JSON.stringify(rules) })
}
</script>

<style scoped>
.question-edit-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border-left: 4px solid #e5e6eb;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.question-edit-card:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

/* 左侧边框按题型着色 */
.question-edit-card.type-1 {
  border-left-color: #165dff;
}

.question-edit-card.type-2 {
  border-left-color: #00b42a;
}

.question-edit-card.type-3 {
  border-left-color: #ff7d00;
}

.question-edit-card.type-4 {
  border-left-color: #f53f3f;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f2f3f5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.question-index-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 8px;
  font-weight: 700;
  font-size: 14px;
  color: #ffffff;
  background: linear-gradient(135deg, #165dff 0%, #4080ff 100%);
  box-shadow: 0 2px 8px rgba(22, 93, 255, 0.25);
  flex-shrink: 0;
}

.type-2 .question-index-badge {
  background: linear-gradient(135deg, #00b42a 0%, #23c343 100%);
  box-shadow: 0 2px 8px rgba(0, 180, 42, 0.25);
}

.type-3 .question-index-badge {
  background: linear-gradient(135deg, #ff7d00 0%, #ff9a2e 100%);
  box-shadow: 0 2px 8px rgba(255, 125, 0, 0.25);
}

.type-4 .question-index-badge {
  background: linear-gradient(135deg, #f53f3f 0%, #f76560 100%);
  box-shadow: 0 2px 8px rgba(245, 63, 63, 0.25);
}

.type-tag {
  font-weight: 500;
  letter-spacing: 0.3px;
}

.header-right {
  display: flex;
  gap: 6px;
}

.question-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.question-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #4e5969;
  font-size: 14px;
}

.question-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.question-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c9cdd4 inset;
}

.question-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #165dff inset, 0 0 0 3px rgba(22, 93, 255, 0.1);
}

.option-list {
  width: 100%;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #f7f8fa;
  border: 1.5px solid #e5e6eb;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.option-item:hover {
  border-color: #c9cdd4;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.option-letter {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 7px;
  font-size: 13px;
  font-weight: 700;
  color: #ffffff;
  flex-shrink: 0;
  letter-spacing: 0;
}

.option-letter.letter-0 {
  background: linear-gradient(135deg, #165dff 0%, #4080ff 100%);
}

.option-letter.letter-1 {
  background: linear-gradient(135deg, #0fc6c2 0%, #14c9c9 100%);
}

.option-letter.letter-2 {
  background: linear-gradient(135deg, #722ed1 0%, #9254de 100%);
}

.option-letter.letter-3 {
  background: linear-gradient(135deg, #f77234 0%, #f9915b 100%);
}

.option-letter.letter-4 {
  background: linear-gradient(135deg, #0b9b6b 0%, #17b374 100%);
}

.option-letter.letter-5 {
  background: linear-gradient(135deg, #d91ad9 0%, #e653e6 100%);
}

.option-input {
  flex: 1;
}

.add-option-btn {
  margin-top: 6px;
  border-style: dashed;
  border-radius: 8px;
}

.jump-rules {
  margin-top: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #e8f3ff 0%, #f0f5ff 100%);
  border-radius: 10px;
  border: 1px solid #bedaff;
  width: 100%;
}

.jump-hint {
  margin: 0 0 12px 0;
  font-size: 13px;
  color: #4e5969;
  font-weight: 500;
}

.jump-rule-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  padding: 6px 10px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.6);
  transition: background 0.2s;
}

.jump-rule-item:hover {
  background: rgba(255, 255, 255, 0.9);
}

.jump-option-label {
  min-width: 100px;
  font-size: 14px;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.jump-select {
  flex: 1;
}
</style>
