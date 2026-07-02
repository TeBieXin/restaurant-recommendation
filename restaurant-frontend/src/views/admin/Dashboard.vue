<template>
  <div class="dashboard">
    <header class="dashboard-hero">
      <div>
        <h1 class="dashboard-title">数据概览</h1>
        <p class="dashboard-sub">{{ todayLabel }} · 订单与经营指标</p>
      </div>
    </header>

    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card stat-card--orders" shadow="hover">
          <div class="stat-inner">
            <div class="stat-icon-wrap">
              <el-icon :size="28"><ShoppingBag /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-title">总订单数</div>
              <div class="stat-value">{{ statistics.totalOrders ?? 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card stat-card--amount" shadow="hover">
          <div class="stat-inner">
            <div class="stat-icon-wrap">
              <el-icon :size="28"><Money /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-title">总销售额</div>
              <div class="stat-value">¥{{ formatAmount(statistics.totalAmount) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card stat-card--today" shadow="hover">
          <div class="stat-inner">
            <div class="stat-icon-wrap">
              <el-icon :size="28"><Calendar /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-title">今日订单</div>
              <div class="stat-value">{{ statistics.todayOrders ?? 0 }}</div>
              <div class="stat-sub">今日 ¥{{ formatAmount(statistics.todayAmount) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card stat-card--pending" shadow="hover">
          <div class="stat-inner">
            <div class="stat-icon-wrap">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-title">待处理订单</div>
              <div class="stat-value">{{ statistics.pendingOrders ?? 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="14">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-head">
              <span class="card-head-title">近 7 日订单趋势</span>
              <span class="card-head-desc">不含已取消订单</span>
            </div>
          </template>
          <div ref="trendRef" class="chart-box" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-head">
              <span class="card-head-title">订单状态分布</span>
              <span class="card-head-desc">全量统计</span>
            </div>
          </template>
          <div ref="pieRef" class="chart-box chart-box--pie" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="14">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-head">
              <span class="card-head-title">热门菜品销量 TOP 10</span>
              <span class="card-head-desc">按总销量</span>
            </div>
          </template>
          <div ref="barRef" class="chart-box chart-box--bar" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-head">
              <span class="card-head-title">热门菜品词云</span>
              <span class="card-head-desc">销量越高字体越大</span>
            </div>
          </template>
          <div ref="wordRef" class="chart-box chart-box--word" />
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-head">
          <span class="card-head-title">热门菜品明细</span>
        </div>
      </template>
      <el-table :data="topDishes" stripe class="data-table">
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="dishName" label="菜品名称" min-width="160" />
        <el-table-column prop="orderCount" label="被点次数" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="success" effect="plain">{{ row.orderCount ?? 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalQuantity" label="总销量" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="primary" effect="plain">{{ row.totalQuantity ?? 0 }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import WordCloud from 'wordcloud'
import dayjs from 'dayjs'
import { ShoppingBag, Money, Calendar, Clock } from '@element-plus/icons-vue'
import { getDishStatistics } from '@/api/admin/dish'
import { getOrderStatistics, getOrderChartData } from '@/api/admin/order'

const STATUS_LABEL = {
  PENDING: '待处理',
  PAID: '已支付',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const CHART_COLORS = ['#ea580c', '#f97316', '#fb923c', '#22c55e', '#3b82f6', '#8b5cf6', '#64748b', '#f43f5e']

const todayLabel = computed(() => dayjs().format('YYYY年M月D日'))

const statistics = ref({
  totalOrders: 0,
  totalAmount: 0,
  todayOrders: 0,
  todayAmount: 0,
  pendingOrders: 0
})

const topDishes = ref([])
const chartPayload = ref({
  statusDistribution: [],
  last7DaysOrders: []
})

const trendRef = ref(null)
const pieRef = ref(null)
const barRef = ref(null)
const wordRef = ref(null)

let trendChart
let pieChart
let barChart

const formatAmount = (v) => {
  if (v == null || v === '') return '0'
  const n = Number(v)
  if (Number.isNaN(n)) return String(v)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

const resizeAll = () => {
  trendChart?.resize()
  pieChart?.resize()
  barChart?.resize()
  renderWordCloud()
}

const disposeCharts = () => {
  trendChart?.dispose()
  pieChart?.dispose()
  barChart?.dispose()
  trendChart = undefined
  pieChart = undefined
  barChart = undefined
}

const buildTrendOption = () => {
  const pts = chartPayload.value.last7DaysOrders || []
  const x = pts.map((p) => p.dateLabel)
  const y = pts.map((p) => Number(p.orderCount) || 0)
  return {
    color: [CHART_COLORS[0]],
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: 'rgba(24,24,27,0.08)',
      textStyle: { color: '#18181b' }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: x,
      axisLine: { lineStyle: { color: '#e4e4e7' } },
      axisLabel: { color: '#71717a' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { type: 'dashed', color: '#f4f4f5' } },
      axisLabel: { color: '#71717a' }
    },
    series: [
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(234, 88, 12, 0.35)' },
            { offset: 1, color: 'rgba(234, 88, 12, 0.02)' }
          ])
        },
        lineStyle: { width: 3 },
        data: y
      }
    ]
  }
}

const buildPieOption = () => {
  const raw = chartPayload.value.statusDistribution || []
  const data = raw
    .filter((r) => (Number(r.orderCount) || 0) > 0)
    .map((r, i) => ({
      name: STATUS_LABEL[r.status] || r.status,
      value: Number(r.orderCount) || 0,
      itemStyle: { color: CHART_COLORS[i % CHART_COLORS.length] }
    }))

  return {
    color: CHART_COLORS,
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: 'rgba(24,24,27,0.08)',
      textStyle: { color: '#18181b' },
      formatter: '{b}<br/>{c} 单 ({d}%)'
    },
    legend: {
      bottom: 0,
      left: 'center',
      textStyle: { color: '#52525b' }
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { color: '#3f3f46', fontWeight: 600 },
        data: data.length
          ? data
          : [{ name: '暂无数据', value: 1, itemStyle: { color: '#e4e4e7' } }]
      }
    ]
  }
}

const buildBarOption = () => {
  const list = (topDishes.value || []).slice(0, 10)
  const names = list.length ? list.map((d) => d.dishName || '—') : ['暂无数据']
  const vals = list.length ? list.map((d) => Number(d.totalQuantity) || 0) : [0]
  return {
    color: [CHART_COLORS[0]],
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: 'rgba(24,24,27,0.08)',
      textStyle: { color: '#18181b' }
    },
    grid: { left: '3%', right: '4%', bottom: '12%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: '#e4e4e7' } },
      axisTick: { alignWithLabel: true },
      axisLabel: {
        color: '#52525b',
        interval: 0,
        rotate: names.length > 5 ? 28 : 0,
        hideOverlap: true
      }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { type: 'dashed', color: '#f4f4f5' } },
      axisLabel: { color: '#71717a' }
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        barMaxWidth: 40,
        itemStyle: {
          borderRadius: [8, 8, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
            { offset: 0, color: '#ea580c' },
            { offset: 1, color: '#fb923c' }
          ])
        },
        data: vals
      }
    ]
  }
}

const buildWordOption = () => {
  const source = (topDishes.value || []).slice(0, 30)
  const words = source.length
    ? source.map((item) => [
        item.dishName || '未知菜品',
        Number(item.totalQuantity) || Number(item.orderCount) || 1
      ])
    : [['暂无数据', 1]]
  return words
}

const renderWordCloud = () => {
  if (!wordRef.value) return
  const list = buildWordOption()
  WordCloud(wordRef.value, {
    list,
    gridSize: Math.round(8 * (wordRef.value.offsetWidth / 1024)),
    weightFactor: (size) => Math.max(16, Math.min(72, size * 1.15)),
    fontFamily: 'Microsoft YaHei, PingFang SC, sans-serif',
    color: () => CHART_COLORS[Math.floor(Math.random() * CHART_COLORS.length)],
    rotateRatio: 0.12,
    minRotation: -Math.PI / 8,
    maxRotation: Math.PI / 8,
    backgroundColor: 'transparent',
    drawOutOfBound: false,
    shrinkToFit: true
  })
}

const renderCharts = () => {
  disposeCharts()
  if (trendRef.value) {
    trendChart = echarts.init(trendRef.value)
    trendChart.setOption(buildTrendOption())
  }
  if (pieRef.value) {
    pieChart = echarts.init(pieRef.value)
    pieChart.setOption(buildPieOption())
  }
  if (barRef.value) {
    barChart = echarts.init(barRef.value)
    barChart.setOption(buildBarOption())
  }
  renderWordCloud()
  resizeAll()
}

const loadAll = async () => {
  const [sRes, dRes, cRes] = await Promise.all([
    getOrderStatistics(),
    getDishStatistics(),
    getOrderChartData()
  ])
  statistics.value = sRes.data || statistics.value
  topDishes.value = dRes.data || []
  chartPayload.value = cRes.data || { statusDistribution: [], last7DaysOrders: [] }
}

onMounted(async () => {
  try {
    await loadAll()
    await nextTick()
    renderCharts()
  } catch (e) {
    console.error(e)
  }
  window.addEventListener('resize', resizeAll)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeAll)
  disposeCharts()
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stat-row {
  margin-bottom: 8px;
  align-items: stretch;
}

.stat-row > :deep(.el-col) {
  display: flex;
}

.stat-card {
  flex: 1;
  width: 100%;
  margin-bottom: 20px;
  border-radius: var(--app-radius, 14px);
  border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
}

.stat-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-card--orders .stat-icon-wrap {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.stat-card--amount .stat-icon-wrap {
  background: linear-gradient(135deg, #22c55e, #15803d);
}

.stat-card--today .stat-icon-wrap {
  background: linear-gradient(135deg, #f97316, #ea580c);
}

.stat-card--pending .stat-icon-wrap {
  background: linear-gradient(135deg, #f43f5e, #be123c);
}

.stat-text {
  flex: 1;
  min-width: 0;
  /* 预留副标题行高度，与「今日订单」卡一致，避免第三张卡片被撑高 */
  min-height: 72px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stat-title {
  font-size: 13px;
  color: var(--app-text-secondary, #52525b);
  margin-bottom: 6px;
}

.stat-value {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--app-text, #18181b);
  line-height: 1.2;
}

.stat-sub {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.25;
  color: var(--app-muted, #a1a1aa);
}

.chart-row {
  margin-bottom: 4px;
}

.chart-card {
  margin-bottom: 20px;
  border-radius: var(--app-radius, 14px);
  border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.card-head-title {
  font-size: 16px;
  font-weight: 800;
  color: var(--app-text, #18181b);
  letter-spacing: -0.02em;
}

.card-head-desc {
  font-size: 12px;
  color: var(--app-muted, #a1a1aa);
}

.chart-box {
  width: 100%;
  height: 300px;
}

.chart-box--pie {
  height: 320px;
}

.chart-box--bar {
  height: 340px;
}

.chart-box--word {
  height: 380px;
  border-radius: 12px;
  background: radial-gradient(circle at 30% 20%, rgba(251, 146, 60, 0.12), transparent 58%),
    radial-gradient(circle at 75% 80%, rgba(59, 130, 246, 0.1), transparent 52%),
    linear-gradient(145deg, rgba(255, 255, 255, 0.94), rgba(255, 247, 237, 0.82));
}

.dashboard-hero {
  margin-bottom: 22px;
  padding: 4px 2px 8px;
}

.dashboard-title {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: -0.03em;
  color: var(--app-text, #18181b);
}

.dashboard-sub {
  margin: 0;
  font-size: 13px;
  color: var(--app-muted, #a1a1aa);
}

.table-card {
  border-radius: var(--app-radius, 14px);
  border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
}

.data-table {
  --el-table-border-color: var(--app-border, rgba(24, 24, 27, 0.08));
}

:deep(.stat-card .el-card__body) {
  padding: 20px;
  height: 100%;
  box-sizing: border-box;
  display: flex;
  align-items: center;
}

:deep(.chart-card .el-card__header) {
  border-bottom: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
  padding: 16px 20px;
}

:deep(.chart-card .el-card__body) {
  padding: 12px 16px 20px;
}

:deep(.table-card .el-card__header) {
  border-bottom: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
  padding: 16px 20px;
}
</style>
