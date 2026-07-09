<template>
  <div class="success-page">
    <!-- 装饰元素 -->
    <div class="deco-circle deco-1"></div>
    <div class="deco-circle deco-2"></div>
    <div class="deco-circle deco-3"></div>
    <div class="deco-ring deco-4"></div>
    <div class="deco-dot deco-5"></div>
    <div class="deco-dot deco-6"></div>
    <div class="deco-dot deco-7"></div>
    <div class="deco-dot deco-8"></div>

    <div class="success-card">
      <!-- 动画对勾 -->
      <div class="check-circle">
        <svg class="check-svg" viewBox="0 0 52 52">
          <circle class="check-circle-bg" cx="26" cy="26" r="24" />
          <path class="check-mark" d="M14 27l8 8 16-16" />
        </svg>
      </div>

      <h2 class="success-title">提交成功</h2>
      <p class="success-subtitle">感谢您的参与！</p>

      <div class="success-actions">
        <el-button type="primary" @click="goHome" class="btn-primary">返回首页</el-button>
        <el-button @click="goFillAnother" class="btn-secondary">继续填写其他问卷</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goFillAnother = () => {
  router.push('/')
}
</script>

<style scoped>
.success-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #2563EB 0%, #06B6D4 50%, #10B981 100%);
  position: relative;
  overflow: hidden;
}

/* ===== 装饰元素 ===== */
.deco-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.08;
  background: #fff;
  pointer-events: none;
}
.deco-1 { width: 400px; height: 400px; top: -120px; right: -80px; }
.deco-2 { width: 250px; height: 250px; bottom: -60px; left: -40px; }
.deco-3 { width: 160px; height: 160px; top: 30%; left: 8%; }

.deco-ring {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.1);
  pointer-events: none;
}
.deco-4 { width: 200px; height: 200px; bottom: 15%; right: 6%; }

.deco-dot {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  pointer-events: none;
}
.deco-5 { top: 12%; left: 15%; }
.deco-6 { top: 20%; right: 18%; }
.deco-7 { bottom: 25%; left: 20%; }
.deco-8 { bottom: 10%; right: 25%; }

/* ===== 成功卡片 ===== */
.success-card {
  position: relative;
  z-index: 1;
  background: #FFFFFF;
  border-radius: 20px;
  padding: 56px 64px 48px;
  text-align: center;
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.15), 0 4px 16px rgba(0, 0, 0, 0.05);
  animation: cardIn 0.7s cubic-bezier(0.34, 1.56, 0.64, 1) both;
  max-width: 440px;
  width: 90%;
}

@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* ===== 动画对勾 ===== */
.check-circle {
  margin: 0 auto 28px;
  width: 72px;
  height: 72px;
}

.check-svg {
  width: 72px;
  height: 72px;
}

.check-circle-bg {
  fill: none;
  stroke: #10B981;
  stroke-width: 3;
  stroke-dasharray: 166;
  stroke-dashoffset: 166;
  animation: circleIn 0.6s ease-in-out 0.2s forwards;
}

.check-mark {
  fill: none;
  stroke: #10B981;
  stroke-width: 3;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-dasharray: 48;
  stroke-dashoffset: 48;
  animation: checkIn 0.4s ease-in-out 0.7s forwards;
}

@keyframes circleIn {
  to { stroke-dashoffset: 0; }
}

@keyframes checkIn {
  to { stroke-dashoffset: 0; }
}

.success-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: #1E293B;
}

.success-subtitle {
  margin: 0 0 36px;
  font-size: 16px;
  color: #64748B;
  line-height: 1.6;
}

/* ===== 按钮 ===== */
.success-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.success-actions :deep(.btn-primary) {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  background: linear-gradient(135deg, #2563EB, #3B82F6);
  border: none;
  transition: all 0.3s ease;
}

.success-actions :deep(.btn-primary:hover) {
  background: linear-gradient(135deg, #1D4ED8, #2563EB);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.35);
  transform: translateY(-1px);
}

.success-actions :deep(.btn-secondary) {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  color: #475569;
  border: 1.5px solid #E2E8F0;
  background: #F8FAFC;
  transition: all 0.3s ease;
}

.success-actions :deep(.btn-secondary:hover) {
  color: #2563EB;
  border-color: #2563EB;
  background: #EFF6FF;
}
</style>
