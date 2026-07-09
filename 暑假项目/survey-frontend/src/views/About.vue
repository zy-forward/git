<template>
  <div class="about-page">
    <!-- Hero 区域 -->
    <div class="hero-section">
      <div class="hero-decor hero-decor-1"></div>
      <div class="hero-decor hero-decor-2"></div>
      <div class="hero-decor hero-decor-3"></div>
      <div class="hero-particles">
        <span v-for="i in 6" :key="i" class="particle" :class="'p' + i"></span>
      </div>
      <div class="hero-content">
        <div class="hero-badge">在线问卷平台</div>
        <h1 class="hero-title">问卷调查系统</h1>
        <div class="hero-version-tag">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:16px;height:16px"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87L18.18 22 12 18.27 5.82 22 7 14.14l-5-4.87 6.91-1.01L12 2z"/></svg>
          Version 1.0.0
        </div>
        <p class="hero-desc">一款轻量级的在线问卷设计与数据收集平台<br/>让问卷创建、分发、收集、分析更简单高效</p>
      </div>
    </div>

    <!-- 功能特色 -->
    <div class="section-container">
      <div class="section-header">
        <div class="section-accent"></div>
        <h2 class="section-title">核心功能</h2>
        <p class="section-subtitle">覆盖问卷全生命周期的完整功能链</p>
      </div>
      <div class="features-grid">
        <div class="feature-card" v-for="(feat, idx) in features" :key="idx">
          <div class="feature-icon-wrapper" :class="feat.color">
            <el-icon :size="26" color="#fff"><component :is="feat.icon" /></el-icon>
          </div>
          <h3>{{ feat.title }}</h3>
          <p>{{ feat.desc }}</p>
        </div>
      </div>
    </div>

    <!-- 技术架构 -->
    <div class="section-container">
      <div class="section-header">
        <div class="section-accent"></div>
        <h2 class="section-title">技术架构</h2>
        <p class="section-subtitle">基于现代化技术栈构建，稳定可靠</p>
      </div>
      <div class="tech-grid">
        <div class="tech-card" v-for="(tech, idx) in techStack" :key="idx">
          <div class="tech-icon" :style="{ background: tech.bg }">
            <span class="tech-emoji">{{ tech.emoji }}</span>
          </div>
          <div class="tech-info">
            <h4>{{ tech.name }}</h4>
            <p>{{ tech.desc }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 角色权限 -->
    <div class="section-container">
      <div class="section-header">
        <div class="section-accent"></div>
        <h2 class="section-title">角色与权限</h2>
        <p class="section-subtitle">多角色权限体系，保障数据安全</p>
      </div>
      <div class="roles-grid">
        <div class="role-card" v-for="(role, idx) in roles" :key="idx">
          <div class="role-header" :class="role.color">
            <el-icon :size="28" color="#fff"><component :is="role.icon" /></el-icon>
            <h3>{{ role.name }}</h3>
          </div>
          <div class="role-body">
            <div class="role-perm" v-for="(perm, pi) in role.perms" :key="pi">
              <svg viewBox="0 0 20 20" fill="currentColor" class="perm-check"><path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/></svg>
              <span>{{ perm }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部 -->
    <div class="about-footer">
      <p>问卷调查系统 &copy; 2026 &middot; 基于 Spring Boot + Vue 3 构建</p>
    </div>
  </div>
</template>

<script setup>
import { DataAnalysis, EditPen, List, TrendCharts, Monitor, Share, Lock, User, UserFilled, Avatar } from '@element-plus/icons-vue'

const features = [
  { title: '问卷设计', desc: '直观的问卷设计器，支持多种题型灵活组合', icon: EditPen, color: 'icon-blue' },
  { title: '多题型支持', desc: '单选、多选、填空、评分，满足各类调研需求', icon: List, color: 'icon-green' },
  { title: '数据统计', desc: '实时统计分析，多维度图表化展示结果', icon: TrendCharts, color: 'icon-orange' },
  { title: '大屏展示', desc: '可视化数据大屏，适合会议汇报与展示场景', icon: Monitor, color: 'icon-red' },
  { title: '便捷分享', desc: '一键生成分享链接，快速触达目标群体', icon: Share, color: 'icon-purple' },
  { title: '权限管理', desc: '多角色权限管控，保障数据安全与合规', icon: Lock, color: 'icon-teal' }
]

const techStack = [
  { name: 'Spring Boot', desc: '后端核心框架', emoji: '☕', bg: 'linear-gradient(135deg, #2563EB, #3B82F6)' },
  { name: 'Vue 3', desc: '前端框架', emoji: '⚡', bg: 'linear-gradient(135deg, #059669, #10B981)' },
  { name: 'Element Plus', desc: 'UI 组件库', emoji: '🎨', bg: 'linear-gradient(135deg, #7C3AED, #A78BFA)' },
  { name: 'MyBatis-Plus', desc: 'ORM 框架', emoji: '🗄️', bg: 'linear-gradient(135deg, #DC2626, #EF4444)' },
  { name: 'MySQL', desc: '关系型数据库', emoji: '🐬', bg: 'linear-gradient(135deg, #D97706, #F59E0B)' },
  { name: 'ECharts', desc: '数据可视化', emoji: '📊', bg: 'linear-gradient(135deg, #0891B2, #06B6D4)' }
]

const roles = [
  { name: '系统管理员', icon: User, color: 'role-red', perms: ['全量问卷管理', '发布/关闭/删除问卷', '访问管理后台', '查看所有统计数据'] },
  { name: '注册用户', icon: UserFilled, color: 'role-blue', perms: ['创建与编辑问卷', '发布/关闭自己的问卷', '查看问卷统计与明细', '导出答卷数据'] },
  { name: '游客', icon: Avatar, color: 'role-gray', perms: ['填写已发布问卷', '提交问卷答卷', '24小时临时身份'] }
]
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background: #F1F5F9;
  padding-bottom: 0;
}

/* ===== Hero ===== */
.hero-section {
  position: relative;
  background: linear-gradient(135deg, #1E3A5F 0%, #2563EB 40%, #7C3AED 100%);
  padding: 80px 24px 72px;
  text-align: center;
  overflow: hidden;
}

.hero-decor {
  position: absolute;
  border-radius: 50%;
  background: #fff;
  pointer-events: none;
}

.hero-decor-1 {
  width: 500px; height: 500px;
  top: -200px; right: -120px;
  opacity: 0.05;
}

.hero-decor-2 {
  width: 300px; height: 300px;
  bottom: -100px; left: -60px;
  opacity: 0.06;
}

.hero-decor-3 {
  width: 200px; height: 200px;
  top: 20%; left: 12%;
  opacity: 0.04;
}

.hero-particles .particle {
  position: absolute;
  width: 6px; height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  pointer-events: none;
  animation: particleFloat 6s ease-in-out infinite;
}

.p1 { top: 15%; left: 20%; animation-delay: 0s; }
.p2 { top: 30%; right: 15%; animation-delay: 1s; }
.p3 { top: 60%; left: 8%; animation-delay: 2s; }
.p4 { top: 45%; right: 25%; animation-delay: 3s; }
.p5 { bottom: 20%; left: 30%; animation-delay: 4s; }
.p6 { bottom: 15%; right: 10%; animation-delay: 5s; }

@keyframes particleFloat {
  0%, 100% { transform: translateY(0) scale(1); opacity: 0.3; }
  50% { transform: translateY(-20px) scale(1.5); opacity: 0.6; }
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-badge {
  display: inline-block;
  padding: 6px 18px;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.hero-title {
  margin: 0 0 16px;
  font-size: 44px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 2px;
}

.hero-version-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.hero-desc {
  margin: 0;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.75);
  line-height: 1.8;
}

/* ===== 通用 Section ===== */
.section-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 48px 24px 0;
}

.section-header {
  text-align: center;
  margin-bottom: 36px;
}

.section-accent {
  width: 40px;
  height: 4px;
  margin: 0 auto 16px;
  border-radius: 2px;
  background: linear-gradient(90deg, #2563EB, #7C3AED);
}

.section-title {
  margin: 0 0 8px;
  font-size: 26px;
  font-weight: 700;
  color: #1E293B;
}

.section-subtitle {
  margin: 0;
  font-size: 15px;
  color: #94A3B8;
}

/* ===== 功能卡片 ===== */
.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.feature-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 28px 24px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 4px 16px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: default;
  border: 1px solid transparent;
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 30px rgba(37, 99, 235, 0.12), 0 2px 8px rgba(0, 0, 0, 0.06);
  border-color: #EFF6FF;
}

.feature-icon-wrapper {
  width: 56px;
  height: 56px;
  margin: 0 auto 16px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-blue   { background: linear-gradient(135deg, #2563EB, #3B82F6); }
.icon-green  { background: linear-gradient(135deg, #059669, #10B981); }
.icon-orange { background: linear-gradient(135deg, #D97706, #F59E0B); }
.icon-red    { background: linear-gradient(135deg, #DC2626, #EF4444); }
.icon-purple { background: linear-gradient(135deg, #7C3AED, #A78BFA); }
.icon-teal   { background: linear-gradient(135deg, #0891B2, #06B6D4); }

.feature-card h3 {
  margin: 0 0 8px;
  font-size: 17px;
  font-weight: 600;
  color: #1E293B;
}

.feature-card p {
  margin: 0;
  font-size: 14px;
  color: #64748B;
  line-height: 1.7;
}

/* ===== 技术架构 ===== */
.tech-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.tech-card {
  background: #FFFFFF;
  border-radius: 14px;
  padding: 22px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 4px 16px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: default;
  border: 1px solid transparent;
}

.tech-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(37, 99, 235, 0.1), 0 2px 8px rgba(0, 0, 0, 0.04);
  border-color: #EFF6FF;
}

.tech-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tech-emoji {
  font-size: 22px;
}

.tech-info h4 {
  margin: 0 0 2px;
  font-size: 15px;
  font-weight: 600;
  color: #1E293B;
}

.tech-info p {
  margin: 0;
  font-size: 13px;
  color: #94A3B8;
}

/* ===== 角色权限 ===== */
.roles-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.role-card {
  background: #FFFFFF;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 4px 16px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.role-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 28px rgba(37, 99, 235, 0.1), 0 2px 8px rgba(0, 0, 0, 0.04);
}

.role-header {
  padding: 20px 22px;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
}

.role-header h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #fff;
}

.role-red  { background: linear-gradient(135deg, #DC2626, #EF4444); }
.role-blue { background: linear-gradient(135deg, #2563EB, #3B82F6); }
.role-gray { background: linear-gradient(135deg, #64748B, #94A3B8); }

.role-body {
  padding: 20px 22px;
}

.role-perm {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #F8FAFC;
  font-size: 14px;
  color: #475569;
}

.role-perm:last-child {
  border-bottom: none;
}

.perm-check {
  width: 16px;
  height: 16px;
  color: #10B981;
  flex-shrink: 0;
}

/* ===== 底部 ===== */
.about-footer {
  margin-top: 48px;
  padding: 24px;
  text-align: center;
  background: #E2E8F0;
  color: #94A3B8;
  font-size: 13px;
}

.about-footer p {
  margin: 0;
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 30px;
  }
  .features-grid,
  .tech-grid,
  .roles-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .features-grid,
  .tech-grid,
  .roles-grid {
    grid-template-columns: 1fr;
  }
}
</style>
