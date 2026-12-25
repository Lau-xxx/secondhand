<template>
  <div v-loading="loading">
    <!-- 平台总量卡片 -->
    <el-row :gutter="16">
      <el-col :span="4" v-for="card in totalCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日数据 -->
    <el-card shadow="never" class="section">
      <template #header>今日数据</template>
      <el-row :gutter="16">
        <el-col :span="6" v-for="card in todayCards" :key="card.label">
          <div class="today-item">
            <span class="today-label">{{ card.label }}</span>
            <span class="today-value">{{ card.value }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 数据趋势图 -->
    <el-card shadow="never" class="section">
      <template #header>
        <div class="chart-header">
          <span>数据趋势</span>
          <el-radio-group v-model="days" size="small" @change="load">
            <el-radio-button :value="7">近7天</el-radio-button>
            <el-radio-button :value="14">近14天</el-radio-button>
            <el-radio-button :value="30">近30天</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="trendRef" class="chart" />
    </el-card>

    <!-- 分布饼图 -->
    <el-row :gutter="16" class="section">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>商品分类分布</template>
          <div ref="categoryRef" class="chart" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>订单状态分布</template>
          <div ref="orderStatusRef" class="chart" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getStatisticsDashboard } from '@/api/admin'

const loading = ref(false)
const days = ref(7)
const data = ref(null)

/* ---------------- 统计卡片 ---------------- */

/** 金额格式化：保留两位小数，加千分位 */
function fmtAmount(n) {
  const num = Number(n || 0)
  return '¥' + num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 平台总量卡片（字段与 StatisticsDashboardResponse 一一对应）
const totalCards = computed(() => {
  const d = data.value || {}
  return [
    { label: '用户总数', value: d.userTotal ?? '-', color: '#409eff' },
    { label: '商品总数', value: d.goodsTotal ?? '-', color: '#67c23a' },
    { label: '在售商品', value: d.onSaleGoodsTotal ?? '-', color: '#13ce66' },
    { label: '订单总数', value: d.orderTotal ?? '-', color: '#e6a23c' },
    { label: '已支付订单', value: d.paidOrderTotal ?? '-', color: '#b88230' },
    { label: '累计支付金额', value: data.value ? fmtAmount(d.paidAmount) : '-', color: '#f56c6c' }
  ]
})

// 今日数据卡片
const todayCards = computed(() => {
  const d = data.value || {}
  return [
    { label: '今日新增用户', value: d.todayNewUserTotal ?? '-' },
    { label: '今日新增商品', value: d.todayNewGoodsTotal ?? '-' },
    { label: '今日支付订单', value: d.todayPaidOrderTotal ?? '-' },
    { label: '今日支付金额', value: data.value ? fmtAmount(d.todayPaidAmount) : '-' }
  ]
})

/* ---------------- ECharts ---------------- */

const trendRef = ref()
const categoryRef = ref()
const orderStatusRef = ref()

let trendChart = null
let categoryChart = null
let orderStatusChart = null

/** 后端 LocalDate 可能是 "2026-09-17" 字符串或 [2026,9,17] 数组，统一格式化为 MM-dd */
function fmtDate(d) {
  if (Array.isArray(d)) {
    const [, m, day] = d
    return `${String(m).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  }
  return String(d || '').substring(5)
}

/** 渲染趋势图：数量类用折线（左轴），支付金额用柱状（右轴） */
function renderTrend(trend) {
  const dates = (trend || []).map(p => fmtDate(p.statisticDate))
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    // 图例放到顶部，避免默认底部位置与 X 轴日期标签重叠
    legend: { data: ['新增用户', '新增商品', '支付订单', '支付金额'], top: 0 },
    grid: { left: 50, right: 60, top: 40, bottom: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: true,
      axisLabel: {
        // 日期标签斜着显示并自动隐藏挤不下的，防止近30天时互相重叠
        rotate: 45,
        interval: 'auto',
        hideOverlap: true
      }
    },
    yAxis: [
      { type: 'value', name: '数量', minInterval: 1 },
      { type: 'value', name: '金额(元)', axisLabel: { formatter: '¥{value}' } }
    ],
    series: [
      { name: '新增用户', type: 'line', smooth: true, data: (trend || []).map(p => p.newUserCount) },
      { name: '新增商品', type: 'line', smooth: true, data: (trend || []).map(p => p.newGoodsCount) },
      { name: '支付订单', type: 'line', smooth: true, data: (trend || []).map(p => p.paidOrderCount) },
      { name: '支付金额', type: 'bar', yAxisIndex: 1, data: (trend || []).map(p => p.paidAmount) }
    ]
  })
}

/** 渲染饼图（分类分布 / 订单状态分布通用） */
function renderPie(chart, name, list) {
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      name,
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      label: { formatter: '{b}: {c}' },
      data: list || []
    }]
  })
}

/** 拉取看板数据并重绘图表 */
async function load() {
  loading.value = true
  try {
    const res = await getStatisticsDashboard({ days: days.value })
    data.value = res.data
    renderTrend(res.data.trend)
    renderPie(categoryChart, '商品分类', res.data.categoryDistribution)
    renderPie(orderStatusChart, '订单状态', res.data.orderStatusDistribution)
  } finally {
    loading.value = false
  }
}

/** 窗口尺寸变化时图表自适应 */
function onResize() {
  trendChart?.resize()
  categoryChart?.resize()
  orderStatusChart?.resize()
}

onMounted(() => {
  // 先初始化图表实例（容器已渲染），再拉数据填充
  trendChart = echarts.init(trendRef.value)
  categoryChart = echarts.init(categoryRef.value)
  orderStatusChart = echarts.init(orderStatusRef.value)
  window.addEventListener('resize', onResize)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  // 销毁图表实例，避免内存泄漏
  trendChart?.dispose()
  categoryChart?.dispose()
  orderStatusChart?.dispose()
})
</script>

<style scoped>
.section {
  margin-top: 16px;
}

.stat-card {
  text-align: center;
  padding: 8px 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
}

.stat-label {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.today-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  background: #f5f7fa;
  border-radius: 6px;
}

.today-label {
  color: #606266;
  font-size: 13px;
}

.today-value {
  font-size: 18px;
  font-weight: 600;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chart {
  height: 360px;
}
</style>
