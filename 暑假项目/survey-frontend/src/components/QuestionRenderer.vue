<template>
  <div class="question-renderer">
    <div class="question-title">
      <span class="required-mark" v-if="question.isRequired">*</span>
      <span class="question-content">{{ question.content }}</span>
    </div>

    <!-- 单选题 -->
    <el-radio-group
      v-if="question.questionType === 1"
      :model-value="modelValue"
      @update:model-value="$emit('update:modelValue', $event)"
      class="question-options"
    >
      <el-radio
        v-for="(opt, i) in parsedOptions"
        :key="i"
        :value="opt"
        class="option-item"
        :class="{ 'option-checked': modelValue === opt }"
      >{{ opt }}</el-radio>
    </el-radio-group>

    <!-- 多选题 -->
    <el-checkbox-group
      v-if="question.questionType === 2"
      :model-value="multiValue"
      @update:model-value="$emit('update:modelValue', $event.join(','))"
      class="question-options"
    >
      <el-checkbox
        v-for="(opt, i) in parsedOptions"
        :key="i"
        :value="opt"
        class="option-item"
        :class="{ 'option-checked': multiValue.includes(opt) }"
      >{{ opt }}</el-checkbox>
    </el-checkbox-group>

    <!-- 填空题 -->
    <el-input
      v-if="question.questionType === 3"
      type="textarea"
      :rows="3"
      :model-value="modelValue"
      @update:model-value="$emit('update:modelValue', $event)"
      placeholder="请输入您的答案"
      class="textarea-input"
    />

    <!-- 评分题 -->
    <div v-if="question.questionType === 4" class="rate-wrapper">
      <el-rate
        :model-value="Number(modelValue) || 0"
        @update:model-value="$emit('update:modelValue', String($event))"
        :max="rateMax"
        show-score
        size="large"
      />
      <span class="rate-label">（满分 {{ rateMax }} 分）</span>
    </div>

    <!-- 必填校验提示 -->
    <div v-if="showRequiredTip" class="required-tip">
      <svg class="tip-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M12 2L1 21h22L12 2z" fill="#f56c6c" opacity="0.15"/>
        <path d="M12 2L1 21h22L12 2z" stroke="#f56c6c" stroke-width="2" stroke-linejoin="round" fill="none"/>
        <path d="M12 9v5" stroke="#f56c6c" stroke-width="2" stroke-linecap="round"/>
        <circle cx="12" cy="17" r="1" fill="#f56c6c"/>
      </svg>
      <span>此题为必填项，请作答</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: String, default: '' }
})

defineEmits(['update:modelValue'])

const parsedOptions = computed(() => {
  try {
    return JSON.parse(props.question.options || '[]')
  } catch {
    return []
  }
})

const multiValue = computed(() => {
  if (!props.modelValue) return []
  return props.modelValue.split(',').filter(Boolean)
})

const rateMax = computed(() => {
  try {
    const opts = JSON.parse(props.question.options || '{}')
    return opts.maxScore || 10
  } catch {
    return 10
  }
})

const showRequiredTip = computed(() => {
  return props.question.isRequired && !props.modelValue
})
</script>

<style scoped>
.question-renderer {
  padding: 20px 0;
}

.question-title {
  font-size: 16px;
  color: #1d2129;
  margin-bottom: 16px;
  line-height: 1.7;
  font-weight: 500;
  letter-spacing: 0.2px;
}

.required-mark {
  color: #f53f3f;
  font-weight: 700;
  margin-right: 4px;
  font-size: 18px;
}

.question-content {
  font-weight: 500;
}

.question-options {
  width: 100%;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 0;
  margin-left: 0;
  padding: 12px 16px;
  border-radius: 10px;
  border: 1.5px solid #e5e6eb;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  margin-top: 8px;
  min-height: 48px;
  box-sizing: border-box;
  width: 100%;
}

.option-item:hover {
  border-color: #c0c4cc;
  background: #f7f8fa;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.option-item.option-checked {
  border-color: #2563EB;
  background: linear-gradient(135deg, #e8f3ff 0%, #f0f5ff 100%);
  box-shadow: 0 2px 12px rgba(37, 99, 235, 0.12);
}

.option-item :deep(.el-radio__label),
.option-item :deep(.el-checkbox__label) {
  font-size: 14px;
  color: #4e5969;
  line-height: 1.5;
}

.option-item.option-checked :deep(.el-radio__label),
.option-item.option-checked :deep(.el-checkbox__label) {
  color: #2563EB;
  font-weight: 500;
}

.textarea-input :deep(.el-textarea__inner) {
  border-radius: 10px;
  border: 1.5px solid #e5e6eb;
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.6;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  resize: vertical;
}

.textarea-input :deep(.el-textarea__inner):hover {
  border-color: #c0c4cc;
}

.textarea-input :deep(.el-textarea__inner):focus {
  border-color: #165dff;
  box-shadow: 0 0 0 3px rgba(22, 93, 255, 0.1);
  outline: none;
}

.rate-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #fff7e6 0%, #fffbe6 100%);
  border-radius: 10px;
  border: 1px solid #ffe4ba;
}

.rate-wrapper :deep(.el-rate) {
  height: 32px;
}

.rate-wrapper :deep(.el-rate__icon) {
  font-size: 28px;
}

.rate-wrapper :deep(.el-rate .el-rate__item .el-icon) {
  color: #ff7d00;
}

.rate-label {
  font-size: 14px;
  color: #8c8c8c;
  font-weight: 400;
}

.required-tip {
  margin-top: 12px;
  padding: 8px 14px;
  font-size: 13px;
  color: #cb2634;
  background: linear-gradient(135deg, #ffece8 0%, #fff1f0 100%);
  border: 1px solid #fdcdc5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.tip-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}
</style>
