<template>
  <div class="profile-page">
    <div class="profile-container">
      <!-- 左侧用户卡片 -->
      <div class="profile-sidebar">
        <div class="user-card">
          <div class="avatar-wrapper" @click="triggerUpload">
            <img v-if="userInfo.avatar" :src="avatarUrl" class="avatar-img" />
            <div v-else class="avatar" :class="userInfo.role === 'ADMIN' ? 'avatar-admin' : 'avatar-user'">
              {{ (userInfo.nickname || userInfo.username || '?')[0] }}
            </div>
            <div class="avatar-badge">
              <el-icon :size="12" color="#fff"><EditPen /></el-icon>
            </div>
            <input ref="fileInput" type="file" accept="image/*" style="display:none" @change="handleFileChange" />
          </div>
          <h3 class="user-name">{{ userInfo.nickname || userInfo.username }}</h3>
          <el-tag :type="roleTagType" effect="light" round size="small" class="role-tag">
            {{ roleLabel }}
          </el-tag>
          <div class="user-meta">
            <div class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:14px;height:14px"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
              <span>{{ userInfo.username }}</span>
            </div>
            <div class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:14px;height:14px"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
              <span>{{ userInfo.createTime }}</span>
            </div>
          </div>
        </div>

        <div class="nav-menu">
          <div class="nav-item" :class="{ active: activeTab === 'profile' }" @click="activeTab = 'profile'">
            <el-icon :size="16"><User /></el-icon>
            <span>个人信息</span>
          </div>
          <div class="nav-item" :class="{ active: activeTab === 'password' }" @click="activeTab = 'password'">
            <el-icon :size="16"><Lock /></el-icon>
            <span>修改密码</span>
          </div>
        </div>

        <div class="nav-menu" style="margin-top:auto; border-top:1px solid #F1F5F9; padding-top:12px;">
          <div class="nav-item" @click="goBack">
            <el-icon :size="16"><ArrowLeft /></el-icon>
            <span>返回首页</span>
          </div>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="profile-main">
        <!-- 修改个人信息 -->
        <div v-if="activeTab === 'profile'" class="content-card">
          <div class="card-header">
            <div class="card-title">
              <div class="title-bar"></div>
              <span>个人信息</span>
            </div>
          </div>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px" class="profile-form">
            <el-form-item label="用户名">
              <el-input :model-value="userInfo.username" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag :type="roleTagType" effect="light" round>{{ roleLabel }}</el-tag>
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" maxlength="20" show-word-limit />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile" class="submit-btn">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 修改密码 -->
        <div v-if="activeTab === 'password'" class="content-card">
          <div class="card-header">
            <div class="card-title">
              <div class="title-bar"></div>
              <span>修改密码</span>
            </div>
          </div>
          <div class="password-tips">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:16px;height:16px;flex-shrink:0"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
            <span>修改密码后需重新登录，请妥善保管您的新密码</span>
          </div>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px" class="profile-form">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码（6-20位）" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword" class="submit-btn">确认修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Lock, EditPen, ArrowLeft } from '@element-plus/icons-vue'
import { getUserInfo, updateProfile, changePassword, uploadAvatar } from '@/api/user'
import { removeToken, removeUser, getUser, setUser } from '@/utils/auth'

const router = useRouter()

const activeTab = ref('profile')
const profileLoading = ref(false)
const pwdLoading = ref(false)
const profileFormRef = ref(null)
const pwdFormRef = ref(null)

const userInfo = reactive({
  userId: null,
  username: '',
  nickname: '',
  role: '',
  createTime: '',
  avatar: ''
})

const fileInput = ref(null)
const avatarUploading = ref(false)

const avatarUrl = computed(() => {
  if (!userInfo.avatar) return ''
  // 如果已经是完整URL直接返回，否则拼接后端地址
  if (userInfo.avatar.startsWith('http')) return userInfo.avatar
  return 'http://localhost:8088' + userInfo.avatar
})

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileChange = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  // 校验文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return
  }

  // 校验文件大小 2MB
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过2MB')
    return
  }

  avatarUploading.value = true
  try {
    const res = await uploadAvatar(file)
    const data = res.data || res
    const avatarPath = data.data || data

    // 更新用户信息中的头像
    userInfo.avatar = avatarPath

    // 调用updateProfile保存到数据库
    await updateProfile({
      nickname: userInfo.nickname,
      avatar: avatarPath
    })

    // 更新本地存储
    const localUser = getUser()
    if (localUser) {
      localUser.avatar = avatarPath
      setUser(localUser)
    }

    ElMessage.success('头像更新成功')
  } catch {
    ElMessage.error('头像上传失败')
  } finally {
    avatarUploading.value = false
    // 清空input以便重复上传同一文件
    if (fileInput.value) fileInput.value.value = ''
  }
}

const profileForm = reactive({
  nickname: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const roleLabel = computed(() => {
  const map = { ADMIN: '系统管理员', USER: '注册用户', GUEST: '游客' }
  return map[userInfo.role] || userInfo.role
})

const roleTagType = computed(() => {
  const map = { ADMIN: 'danger', USER: '', GUEST: 'info' }
  return map[userInfo.role] || 'info'
})

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度1-20个字符', trigger: 'blur' }
  ]
}

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    const data = res.data || res
    userInfo.userId = data.userId
    userInfo.username = data.username
    userInfo.nickname = data.nickname
    userInfo.avatar = data.avatar || ''
    userInfo.role = data.role
    userInfo.createTime = data.createTime
    profileForm.nickname = data.nickname || ''
  } catch {
    // error handled by interceptor
  }
}

const handleUpdateProfile = async () => {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  profileLoading.value = true
  try {
    const res = await updateProfile({ nickname: profileForm.nickname })
    const data = res.data || res
    userInfo.nickname = data.nickname
    // 更新本地存储的用户信息
    const localUser = getUser()
    if (localUser) {
      localUser.nickname = data.nickname
      setUser(localUser)
    }
    ElMessage.success('修改成功')
  } catch {
    // error handled by interceptor
  } finally {
    profileLoading.value = false
  }
}

const handleChangePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    await ElMessageBox.confirm('修改密码后需要重新登录，是否继续？', '确认修改', { type: 'warning' })
  } catch {
    return
  }

  pwdLoading.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    removeToken()
    removeUser()
    router.push('/login')
  } catch {
    // error handled by interceptor
  } finally {
    pwdLoading.value = false
  }
}

const goBack = () => {
  router.push('/')
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #F1F5F9;
  padding: 28px 24px;
}

.profile-container {
  max-width: 900px;
  margin: 0 auto;
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

/* ===== 左侧用户卡片 ===== */
.profile-sidebar {
  width: 260px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 28px;
}

.user-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 32px 24px 24px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
}

.avatar-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 16px;
  cursor: pointer;
}

.avatar-wrapper:hover .avatar-badge {
  transform: scale(1.1);
}

.avatar-wrapper:hover .avatar,
.avatar-wrapper:hover .avatar-img {
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.3);
}

.avatar-img {
  width: 72px;
  height: 72px;
  border-radius: 20px;
  object-fit: cover;
  display: block;
  margin: 0 auto;
  transition: box-shadow 0.3s ease;
}

.avatar {
  width: 72px;
  height: 72px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0 auto;
}

.avatar-admin { background: linear-gradient(135deg, #DC2626, #EF4444); }
.avatar-user  { background: linear-gradient(135deg, #2563EB, #3B82F6); }

.avatar-badge {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #2563EB;
  border: 2px solid #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-name {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
}

.role-tag {
  margin-bottom: 16px;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #F1F5F9;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #94A3B8;
  justify-content: center;
}

/* ===== 导航菜单 ===== */
.nav-menu {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-radius: 10px;
  color: #64748B;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item:hover {
  color: #2563EB;
  background: #EFF6FF;
}

.nav-item.active {
  color: #2563EB;
  background: #EFF6FF;
  font-weight: 600;
}

/* ===== 右侧内容区 ===== */
.profile-main {
  flex: 1;
  min-width: 0;
}

.content-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 28px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.03);
}

.card-header {
  margin-bottom: 28px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F1F5F9;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
}

.title-bar {
  width: 4px;
  height: 20px;
  border-radius: 2px;
  background: linear-gradient(180deg, #2563EB, #7C3AED);
}

/* ===== 表单样式 ===== */
.profile-form {
  max-width: 480px;
}

.profile-form :deep(.el-form-item__label) {
  color: #475569;
  font-weight: 500;
}

.profile-form :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.profile-form :deep(.el-input.is-disabled .el-input__wrapper) {
  background: #F8FAFC;
  color: #94A3B8;
}

.submit-btn {
  border-radius: 10px;
  font-weight: 600;
  padding: 10px 28px;
  background: linear-gradient(135deg, #2563EB, #3B82F6);
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #1D4ED8, #2563EB);
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.35);
  transform: translateY(-1px);
}

/* ===== 密码提示 ===== */
.password-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #FFFBEB;
  border: 1px solid #FEF3C7;
  border-radius: 10px;
  margin-bottom: 24px;
  font-size: 13px;
  color: #D97706;
  font-weight: 500;
}

@media (max-width: 768px) {
  .profile-container {
    flex-direction: column;
  }
  .profile-sidebar {
    width: 100%;
    position: static;
  }
}
</style>
