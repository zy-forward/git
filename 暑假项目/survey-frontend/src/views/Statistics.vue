<template>
  <div class="statistics-screen">
    <!-- 顶部标题栏 -->
    <header class="screen-header">
      <div class="header-left">
        <h1 class="screen-title">问卷统计大屏</h1>
        <span class="survey-title">{{ stats.title }}</span>
      </div>
      <div class="header-center">
        <div class="total-number">
          <span class="total-label">答卷总数</span>
          <span class="total-value">{{ stats.totalAnswers || 0 }}</span>
        </div>
      </div>
      <div class="header-right">
        <span class="auto-refresh-label">自动刷新</span>
        <el-switch v-model="autoRefresh" active-color="#00d4ff" inactive-color="#4a5568" />
      </div>
    </header>

    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrapper">
      <el-icon class="loading-icon" :size="48"><Loading /></el-icon>
      <p>数据加载中...</p>
    </div>

    <!-- 无数据 -->
    <div v-else-if="!stats.questionStats || stats.questionStats.length === 0" class="empty-wrapper">
      <el-empty description="暂无统计数据" />
    </div>

    <!-- 主体图表区域 -->
    <main v-else class="screen-body">
      <div
        v-for="(q, index) in stats.questionStats"
        :key="q.questionId"
        class="chart-card"
      >
        <div class="card-header">
          <span class="card-index">Q{{ index + 1 }}</span>
          <span class="card-title">{{ q.content }}</span>
          <el-tag size="small" :type="questionTagType(q.questionType)" class="card-tag">
            {{ questionTypeLabel(q.questionType) }}
          </el-tag>
        </div>

        <!-- 单选题 / 多选题：饼图 + 柱状图 -->
        <template v-if="q.questionType === 1 || q.questionType === 2">
          <div class="chart-row">
            <div class="chart-half">
              <div :ref="el => setChartRef(el, q.questionId, 'pie')" class="chart-container"></div>
            </div>
            <div class="chart-half">
              <div :ref="el => setChartRef(el, q.questionId, 'bar')" class="chart-container"></div>
            </div>
          </div>
        </template>

        <!-- 填空题：答案列表 -->
        <template v-else-if="q.questionType === 3">
          <div class="fill-answers">
            <div class="fill-count">共 {{ q.fillAnswers ? q.fillAnswers.length : 0 }} 条回答</div>
            <el-table
              :data="paginatedFillAnswers(q)"
              stripe
              size="small"
              max-height="320"
              class="fill-table"
            >
              <el-table-column type="index" label="#" width="50" />
              <el-table-column prop="text" label="回答内容" />
            </el-table>
            <div class="fill-pagination" v-if="q.fillAnswers && q.fillAnswers.length > fillPageSize">
              <el-pagination
                small
                layout="prev, pager, next"
                :page-size="fillPageSize"
                :total="q.fillAnswers.length"
                v-model:current-page="fillPages[q.questionId]"
              />
            </div>
          </div>
        </template>

        <!-- 评分题：仪表盘 + 柱状图 -->
        <template v-else-if="q.questionType === 4">
          <div class="chart-row">
            <div class="chart-half">
              <div :ref="el => setChartRef(el, q.questionId, 'gauge')" class="chart-container"></div>
            </div>
            <div class="chart-half">
              <div :ref="el => setChartRef(el, q.questionId, 'scoreBar')" class="chart-container"></div>
            </div>
          </div>
        </template>
      </div>
    </main>

    <!-- 底部操作栏 -->
    <footer class="screen-footer">
      <el-button type="primary" :icon="Back" @click="goBack">返回</el-button>
      <el-button type="success" :icon="Download" @click="handleExportStats">导出统计Excel</el-button>
      <el-button type="warning" :icon="Download" @click="handleExportAnswers">导出答卷明细Excel</el-button>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, watch, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Download, Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStatistics, exportStatistics, exportAnswers } from '@/api/statistics'

const route = useRoute()
const router = useRouter()

const surveyId = computed(() => route.params.id)
const loading = ref(false)
const autoRefresh = ref(false)
const stats = ref({
  surveyId: null,
  title: '',
  totalAnswers: 0,
  questionStats: []
})

// 填空题分页
const fillPageSize = 10
const fillPages = reactive({})

// ECharts 实例管理
const chartRefs = {}
const chartInstances = {}

const setChartRef = (el, questionId, chartType) => {
  if (el) {
    chartRefs[`${questionId}_${chartType}`] = el
  }
}

const questionTypeLabel = (type) => {
  const map = { 1: '单选', 2: '多选', 3: '填空', 4: '评分' }
  return map[type] || '未知'
}

const questionTagType = (type) => {
  const map = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }
  return map[type] || 'info'
}

const paginatedFillAnswers = (q) => {
  if (!q.fillAnswers) return []
  const page = fillPages[q.questionId] || 1
  const start = (page - 1) * fillPageSize
  return q.fillAnswers.slice(start, start + fillPageSize).map(text => ({ text }))
}

// 获取统计数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getStatistics(surveyId.value)
    const data = res.data || res
    stats.value = {
      surveyId: data.surveyId,
      title: data.title || '',
      totalAnswers: data.totalAnswers || 0,
      questionStats: data.questionStats || []
    }
    // 初始化填空题分页
    stats.value.questionStats.forEach(q => {
      if (q.questionType === 3 && !fillPages[q.questionId]) {
        fillPages[q.questionId] = 1
      }
    })
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

// 初始化所有图表
const initAllCharts = () => {
  // 销毁旧实例
  Object.values(chartInstances).forEach(instance => {
    if (instance && !instance.isDisposed()) {
      instance.dispose()
    }
  })
  Object.keys(chartInstances).forEach(key => delete chartInstances[key])

  if (!stats.value.questionStats) return

  stats.value.questionStats.forEach(q => {
    if (q.questionType === 1 || q.questionType === 2) {
      initPieChart(q)
      initBarChart(q)
    } else if (q.questionType === 4) {
      initGaugeChart(q)
      initScoreBarChart(q)
    }
  })
}

// 单选/多选 - 饼图
const initPieChart = (q) => {
  const key = `${q.questionId}_pie`
  const el = chartRefs[key]
  if (!el) return

  const chart = echarts.init(el, null, { renderer: 'canvas' })
  chartInstances[key] = chart

  const optionData = q.optionStats || {}
  const pieData = Object.entries(optionData).map(([name, value]) => ({ name, value }))

  const option = {
    backgroundColor: 'transparent',
    title: {
      text: '选项占比',
      left: 'center',
      top: 10,
      textStyle: { color: '#b0c4de', fontSize: 14 }
    },
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: '#00d4ff',
      textStyle: { color: '#fff' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: 10,
      textStyle: { color: '#b0c4de', fontSize: 12 },
      itemWidth: 12,
      itemHeight: 12
    },
    color: ['#00d4ff', '#7c3aed', '#f59e0b', '#10b981', '#ef4444', '#ec4899', '#8b5cf6', '#06b6d4'],
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '48%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#0d1b2a',
        borderWidth: 2
      },
      label: {
        show: true,
        color: '#b0c4de',
        formatter: '{b}\n{d}%',
        fontSize: 12
      },
      labelLine: {
        lineStyle: { color: '#4a5568' }
      },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,212,255,0.5)' }
      },
      data: pieData
    }]
  }
  // 中心总数
  if (q.questionType === 1) {
    option.graphic = [{
      type: 'text',
      left: 'center',
      top: '42%',
      style: {
        text: String(q.optionStats ? Object.values(q.optionStats).reduce((a, b) => a + b, 0) : 0),
        fill: '#00d4ff',
        fontSize: 22,
        fontWeight: 'bold',
        textAlign: 'center'
      }
    }, {
      type: 'text',
      left: 'center',
      top: '52%',
      style: {
        text: '总计',
        fill: '#718096',
        fontSize: 12,
        textAlign: 'center'
      }
    }]
  }
  chart.setOption(option)
}

// 单选/多选 - 柱状图
const initBarChart = (q) => {
  const key = `${q.questionId}_bar`
  const el = chartRefs[key]
  if (!el) return

  const chart = echarts.init(el, null, { renderer: 'canvas' })
  chartInstances[key] = chart

  const optionData = q.optionStats || {}
  const categories = Object.keys(optionData)
  const values = Object.values(optionData)
  const isMultiSelect = q.questionType === 2

  const option = {
    backgroundColor: 'transparent',
    title: {
      text: isMultiSelect ? '选项计数（横向）' : '选项计数',
      left: 'center',
      top: 10,
      textStyle: { color: '#b0c4de', fontSize: 14 }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: isMultiSelect ? 'shadow' : 'shadow' },
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: '#00d4ff',
      textStyle: { color: '#fff' }
    },
    grid: {
      left: isMultiSelect ? '25%' : '10%',
      right: '10%',
      top: 50,
      bottom: 20
    },
    xAxis: {
      type: isMultiSelect ? 'value' : 'category',
      data: isMultiSelect ? undefined : categories,
      axisLine: { lineStyle: { color: '#4a5568' } },
      axisLabel: { color: '#b0c4de', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(74,85,104,0.3)' } }
    },
    yAxis: {
      type: isMultiSelect ? 'category' : 'value',
      data: isMultiSelect ? categories : undefined,
      axisLine: { lineStyle: { color: '#4a5568' } },
      axisLabel: { color: '#b0c4de', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(74,85,104,0.3)' } }
    },
    series: [{
      type: 'bar',
      data: isMultiSelect ? values : values,
      barWidth: isMultiSelect ? undefined : '40%',
      barMaxWidth: 40,
      itemStyle: {
        borderRadius: isMultiSelect ? [0, 4, 4, 0] : [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(
          isMultiSelect ? 0 : 0, isMultiSelect ? 0 : 1,
          isMultiSelect ? 1 : 0, isMultiSelect ? 0 : 0,
          [
            { offset: 0, color: '#7c3aed' },
            { offset: 1, color: '#00d4ff' }
          ]
        )
      },
      label: {
        show: true,
        position: isMultiSelect ? 'right' : 'top',
        color: '#00d4ff',
        fontSize: 12,
        fontWeight: 'bold'
      }
    }]
  }
  chart.setOption(option)
}

// 评分题 - 仪表盘
const initGaugeChart = (q) => {
  const key = `${q.questionId}_gauge`
  const el = chartRefs[key]
  if (!el) return

  const chart = echarts.init(el, null, { renderer: 'canvas' })
  chartInstances[key] = chart

  const avgScore = q.avgScore || 0

  const option = {
    backgroundColor: 'transparent',
    title: {
      text: '平均分',
      left: 'center',
      top: 10,
      textStyle: { color: '#b0c4de', fontSize: 14 }
    },
    series: [{
      type: 'gauge',
      min: 0,
      max: 10,
      startAngle: 210,
      endAngle: -30,
      center: ['50%', '58%'],
      radius: '80%',
      splitNumber: 10,
      axisLine: {
        lineStyle: {
          width: 18,
          color: [
            [0.3, '#ef4444'],
            [0.6, '#f59e0b'],
            [1, '#10b981']
          ]
        }
      },
      pointer: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#00d4ff' },
            { offset: 1, color: '#7c3aed' }
          ])
        },
        length: '60%',
        width: 6
      },
      axisTick: {
        distance: -18,
        length: 6,
        lineStyle: { color: '#4a5568', width: 1 }
      },
      splitLine: {
        distance: -22,
        length: 14,
        lineStyle: { color: '#4a5568', width: 2 }
      },
      axisLabel: {
        color: '#718096',
        fontSize: 11,
        distance: -30
      },
      detail: {
        valueAnimation: true,
        formatter: '{value}',
        color: '#00d4ff',
        fontSize: 28,
        fontWeight: 'bold',
        offsetCenter: [0, '70%']
      },
      title: {
        offsetCenter: [0, '90%'],
        color: '#718096',
        fontSize: 12
      },
      data: [{ value: avgScore, name: '评分' }]
    }]
  }
  chart.setOption(option)
}

// 评分题 - 分数段柱状图
const initScoreBarChart = (q) => {
  const key = `${q.questionId}_scoreBar`
  const el = chartRefs[key]
  if (!el) return

  const chart = echarts.init(el, null, { renderer: 'canvas' })
  chartInstances[key] = chart

  const dist = q.scoreDistribution || {}
  const categories = Object.keys(dist)
  const values = Object.values(dist)

  const option = {
    backgroundColor: 'transparent',
    title: {
      text: '分数段分布',
      left: 'center',
      top: 10,
      textStyle: { color: '#b0c4de', fontSize: 14 }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: '#00d4ff',
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '10%',
      right: '10%',
      top: 50,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: categories,
      axisLine: { lineStyle: { color: '#4a5568' } },
      axisLabel: { color: '#b0c4de', fontSize: 11, rotate: categories.length > 5 ? 20 : 0 },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#4a5568' } },
      axisLabel: { color: '#b0c4de', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(74,85,104,0.3)' } }
    },
    series: [{
      type: 'bar',
      data: values,
      barWidth: '50%',
      barMaxWidth: 50,
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
          { offset: 0, color: '#7c3aed' },
          { offset: 1, color: '#f59e0b' }
        ])
      },
      label: {
        show: true,
        position: 'top',
        color: '#f59e0b',
        fontSize: 12,
        fontWeight: 'bold'
      }
    }]
  }
  chart.setOption(option)
}

// 返回
const goBack = () => {
  router.push({ name: 'MySurveys' })
}

// 导出统计
const handleExportStats = async () => {
  try {
    const res = await exportStatistics(surveyId.value)
    downloadFile(res, `统计_${stats.value.title || surveyId.value}.xlsx`)
  } catch {
    ElMessage.error('导出失败')
  }
}

// 导出答卷明细
const handleExportAnswers = async () => {
  try {
    const res = await exportAnswers(surveyId.value)
    downloadFile(res, `答卷明细_${stats.value.title || surveyId.value}.xlsx`)
  } catch {
    ElMessage.error('导出失败')
  }
}

const downloadFile = (res, filename) => {
  const blob = res instanceof Blob ? res : new Blob([res])
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  window.URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

// 自动刷新
let refreshTimer = null

watch(autoRefresh, (val) => {
  if (val) {
    refreshTimer = setInterval(() => {
      fetchData()
    }, 30000)
  } else {
    if (refreshTimer) {
      clearInterval(refreshTimer)
      refreshTimer = null
    }
  }
})

// 监听数据变化，重新渲染图表
watch(() => stats.value.questionStats, (newVal) => {
  if (newVal && newVal.length > 0) {
    nextTick(() => {
      initAllCharts()
    })
  }
}, { deep: true })

// 窗口resize自适应
const handleResize = () => {
  Object.values(chartInstances).forEach(instance => {
    if (instance && !instance.isDisposed()) {
      instance.resize()
    }
  })
}

onMounted(async () => {
  await fetchData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
  window.removeEventListener('resize', handleResize)
  Object.values(chartInstances).forEach(instance => {
    if (instance && !instance.isDisposed()) {
      instance.dispose()
    }
  })
})
</script>

<style scoped>
.statistics-screen {
  min-height: 100vh;
  background: linear-gradient(135deg, #0d1b2a 0%, #1a1a2e 50%, #16213e 100%);
  color: #e2e8f0;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow-x: hidden;
}

/* 顶部标题栏 */
.screen-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 32px;
  background: rgba(0, 212, 255, 0.05);
  border-bottom: 1px solid rgba(0, 212, 255, 0.15);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 16px;
  flex: 1;
}

.screen-title {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(90deg, #00d4ff, #7c3aed);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: none;
  letter-spacing: 4px;
  margin: 0;
  white-space: nowrap;
}

.survey-title {
  font-size: 16px;
  color: #a0aec0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 400px;
}

.header-center {
  flex: 0 0 auto;
}

.total-number {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.total-label {
  font-size: 12px;
  color: #718096;
  letter-spacing: 2px;
}

.total-value {
  font-size: 48px;
  font-weight: 800;
  color: #00d4ff;
  text-shadow: 0 0 20px rgba(0, 212, 255, 0.6), 0 0 40px rgba(0, 212, 255, 0.3);
  line-height: 1.1;
  animation: numberGlow 2s ease-in-out infinite alternate;
}

@keyframes numberGlow {
  from { text-shadow: 0 0 20px rgba(0, 212, 255, 0.4), 0 0 40px rgba(0, 212, 255, 0.2); }
  to { text-shadow: 0 0 30px rgba(0, 212, 255, 0.8), 0 0 60px rgba(0, 212, 255, 0.4); }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  justify-content: flex-end;
}

.auto-refresh-label {
  font-size: 14px;
  color: #a0aec0;
}

/* 加载中 */
.loading-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  color: #718096;
}

.loading-icon {
  animation: spin 1s linear infinite;
  color: #00d4ff;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 空状态 */
.empty-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 主体图表区域 */
.screen-body {
  flex: 1;
  padding: 24px 32px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(680px, 1fr));
  gap: 24px;
  align-content: start;
  overflow-y: auto;
}

/* 图表卡片 */
.chart-card {
  background: rgba(13, 27, 42, 0.7);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 20px;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  box-shadow:
    0 0 20px rgba(0, 212, 255, 0.06),
    inset 0 0 20px rgba(0, 212, 255, 0.03);
  transition: border-color 0.3s, box-shadow 0.3s;
  overflow: hidden;
}

.chart-card:hover {
  border-color: rgba(0, 212, 255, 0.35);
  box-shadow:
    0 0 30px rgba(0, 212, 255, 0.12),
    inset 0 0 30px rgba(0, 212, 255, 0.05);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
}

.card-index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #7c3aed, #00d4ff);
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #e2e8f0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-tag {
  flex-shrink: 0;
}

/* 图表行布局 */
.chart-row {
  display: flex;
  gap: 16px;
}

.chart-half {
  flex: 1;
  min-width: 0;
}

.chart-container {
  width: 100%;
  height: 300px;
}

/* 填空题样式 */
.fill-answers {
  max-height: 400px;
  display: flex;
  flex-direction: column;
}

.fill-count {
  font-size: 13px;
  color: #718096;
  margin-bottom: 10px;
}

.fill-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 212, 255, 0.08);
  --el-table-row-hover-bg-color: rgba(0, 212, 255, 0.06);
  --el-table-border-color: rgba(0, 212, 255, 0.1);
  --el-table-text-color: #b0c4de;
  --el-table-header-text-color: #00d4ff;
  flex: 1;
}

.fill-table :deep(.el-table__body-wrapper) {
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 212, 255, 0.3) transparent;
}

.fill-pagination {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}

.fill-pagination :deep(.el-pagination) {
  --el-pagination-bg-color: transparent;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-hover-color: #00d4ff;
}

/* 底部操作栏 */
.screen-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 16px 32px;
  background: rgba(0, 212, 255, 0.05);
  border-top: 1px solid rgba(0, 212, 255, 0.15);
  flex-shrink: 0;
}

.screen-footer .el-button {
  border-radius: 8px;
  min-width: 140px;
}

/* Element Plus 深色适配 */
:deep(.el-empty__description p) {
  color: #718096;
}

:deep(.el-table) {
  --el-table-border-color: rgba(0, 212, 255, 0.1);
}

:deep(.el-table__empty-text) {
  color: #718096;
}

/* 响应式 */
@media (max-width: 768px) {
  .screen-header {
    flex-direction: column;
    gap: 12px;
    padding: 16px;
  }

  .header-left,
  .header-right {
    justify-content: center;
    flex: unset;
  }

  .screen-title {
    font-size: 20px;
  }

  .total-value {
    font-size: 36px;
  }

  .survey-title {
    max-width: 200px;
    font-size: 14px;
  }

  .screen-body {
    grid-template-columns: 1fr;
    padding: 16px;
    gap: 16px;
  }

  .chart-row {
    flex-direction: column;
  }

  .chart-container {
    height: 260px;
  }

  .screen-footer {
    flex-wrap: wrap;
    padding: 12px 16px;
  }
}

@media (min-width: 769px) and (max-width: 1200px) {
  .screen-body {
    grid-template-columns: 1fr;
    padding: 20px;
  }
}
</style>
