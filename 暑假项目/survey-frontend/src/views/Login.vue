<template>
  <div class="login-container">
    <!-- 背景装饰元素 -->
    <div class="bg-shape bg-shape-1"></div>
    <div class="bg-shape bg-shape-2"></div>
    <div class="bg-shape bg-shape-3"></div>
    <div class="floating-dots">
      <span class="dot dot-1"></span>
      <span class="dot dot-2"></span>
      <span class="dot dot-3"></span>
      <span class="dot dot-4"></span>
      <span class="dot dot-5"></span>
      <span class="dot dot-6"></span>
    </div>

    <div class="login-card">
      <div class="login-header">
        <div class="icon-wrapper">
          <el-icon :size="48"><DataAnalysis /></el-icon>
        </div>
        <h2>问卷调查系统</h2>
        <p>欢迎登录，开启您的调查之旅</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" class="custom-input" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password @keyup.enter="handleLogin" class="custom-input" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>

      <div class="divider-wrapper">
        <span class="divider-line"></span>
        <span class="divider-text">或者</span>
        <span class="divider-line"></span>
      </div>

      <button :disabled="guestLoading" class="guest-btn" @click="handleGuestLogin">
        <span v-if="!guestLoading">游客登录</span>
        <span class="guest-hint">仅可填写问卷</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login, guestLogin } from '@/api/user'
import { setToken, setUser } from '@/utils/auth'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const loading = ref(false)
const guestLoading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await login({
      username: form.username,
      password: form.password
    })
    const data = res.data || res
    setToken(data.token)
    setUser({
      userId: data.userId,
      username: data.username,
      role: data.role,
      nickname: data.nickname
    })
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/mysurveys'
    router.push(redirect)
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleGuestLogin = async () => {
  guestLoading.value = true
  try {
    const res = await guestLogin()
    const data = res.data || res
    setToken(data.token)
    setUser({
      userId: data.userId,
      username: data.username,
      role: data.role,
      nickname: data.nickname
    })
    ElMessage.success('游客登录成功，仅可填写问卷')
    router.push('/mysurveys')
  } catch {
    // error handled by interceptor
  } finally {
    guestLoading.value = false
  }
}
</script>

<style scoped>
/* ========== 容器与背景 ========== */
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  overflow: hidden;
}

/* 背景装饰形状 */
.bg-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.08;
  filter: blur(80px);
  animation: floatShape 20s ease-in-out infinite;
}

.bg-shape-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  top: -200px;
  left: -100px;
  animation-delay: 0s;
}

.bg-shape-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #43e97b, #38f9d7);
  bottom: -150px;
  right: -100px;
  animation-delay: -7s;
  animation-duration: 25s;
}

.bg-shape-3 {
  width: 350px;
  height: 350px;
  background: linear-gradient(135deg, #fa709a, #fee140);
  top: 50%;
  left: 60%;
  animation-delay: -14s;
  animation-duration: 22s;
}

@keyframes floatShape {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -40px) scale(1.05); }
  50% { transform: translate(-20px, 20px) scale(0.95); }
  75% { transform: translate(15px, 30px) scale(1.02); }
}

/* 浮动圆点 */
.floating-dots {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.dot {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  animation: floatDot linear infinite;
}

.dot-1 { width: 6px; height: 6px; left: 10%; top: 20%; animation-duration: 18s; animation-delay: 0s; }
.dot-2 { width: 4px; height: 4px; left: 30%; top: 70%; animation-duration: 22s; animation-delay: -3s; }
.dot-3 { width: 8px; height: 8px; left: 70%; top: 15%; animation-duration: 16s; animation-delay: -6s; }
.dot-4 { width: 5px; height: 5px; left: 85%; top: 60%; animation-duration: 20s; animation-delay: -9s; }
.dot-5 { width: 3px; height: 3px; left: 50%; top: 85%; animation-duration: 24s; animation-delay: -12s; }
.dot-6 { width: 7px; height: 7px; left: 20%; top: 45%; animation-duration: 19s; animation-delay: -15s; }

@keyframes floatDot {
  0% { transform: translateY(0) translateX(0); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(-100vh) translateX(30px); opacity: 0; }
}

/* ========== 登录卡片 ========== */
.login-card {
  position: relative;
  z-index: 1;
  width: 440px;
  padding: 48px 40px 36px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.12),
    0 2px 8px rgba(0, 0, 0, 0.06);
  animation: cardAppear 0.6s cubic-bezier(0.16, 1, 0.3, 1) both;
}

@keyframes cardAppear {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* ========== 头部区域 ========== */
.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  margin-bottom: 16px;
}

.icon-wrapper .el-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  font-size: 48px;
}

.login-header h2 {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.login-header p {
  color: #909399;
  margin: 0;
  font-size: 14px;
  letter-spacing: 0.5px;
}

/* ========== 表单区域 ========== */
.login-form {
  animation: formSlideIn 0.7s cubic-bezier(0.16, 1, 0.3, 1) 0.15s both;
}

@keyframes formSlideIn {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 输入框聚焦动画 */
:deep(.custom-input .el-input__wrapper) {
  border-radius: 10px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

:deep(.custom-input .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
}

:deep(.custom-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.4) inset, 0 4px 12px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.35);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(102, 126, 234, 0.45);
}

.login-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

/* ========== 底部链接 ========== */
.login-footer {
  text-align: center;
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}

.login-footer a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.login-footer a:hover {
  color: #764ba2;
  text-decoration: underline;
}

/* ========== 分隔线 ========== */
.divider-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, #dcdfe6, transparent);
}

.divider-text {
  color: #c0c4cc;
  font-size: 12px;
  white-space: nowrap;
}

/* ========== 游客按钮 ========== */
.guest-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 10px 16px;
  background: transparent;
  border: 1.5px dashed #c0c4cc;
  border-radius: 10px;
  color: #909399;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-family: inherit;
}

.guest-btn:hover {
  border-color: #667eea;
  color: #667eea;
  background: rgba(102, 126, 234, 0.04);
}

.guest-btn:active {
  transform: scale(0.98);
}

.guest-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.guest-hint {
  display: block;
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 2px;
}

.guest-btn:hover .guest-hint {
  color: rgba(102, 126, 234, 0.6);
}

/* ========== 响应式 ========== */
@media (max-width: 480px) {
  .login-card {
    width: 92vw;
    padding: 32px 24px 28px;
  }

  .login-header h2 {
    font-size: 24px;
  }
}
</style>
