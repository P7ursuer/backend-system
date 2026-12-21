<template>
  <div class="page-container">
    <div class="filter-bar">
      <span>统计周期：</span>
      <el-select v-model="days" style="width: 140px" @change="loadData">
        <el-option label="近 7 天" :value="7" />
        <el-option label="近 15 天" :value="15" />
        <el-option label="近 30 天" :value="30" />
      </el-select>
      <el-button :loading="loading" @click="loadData">刷新</el-button>
    </div>

    <div class="card-grid">
      <div class="stat-card">
        <div class="stat-label">合计收入</div>
        <div class="stat-value" style="color: #e6a23c">￥{{ fmtMoney(income.total) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">日均收入</div>
        <div class="stat-value">￥{{ fmtMoney(avgIncome) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">峰值日收入</div>
        <div class="stat-value" style="color: #67c23a">￥{{ fmtMoney(maxIncome) }}</div>
      </div>
    </div>

    <div class="chart-card">
      <div class="chart-title">每日收入趋势</div>
      <div ref="chartRef" class="chart-body"></div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { dashboardIncome } from '@/api/dashboard'
import { fmtMoney } from '@/utils/format'

const loading = ref(false)
const days = ref(7)
const income = ref({ total: 0, trend: [] })
const chartRef = ref()

let chart = null

const avgIncome = computed(() => {
  const total = Number(income.value.total || 0)
  return total / (days.value || 1)
})

const maxIncome = computed(() => {
  const amounts = (income.value.trend || []).map((row) => Number(row.amount || 0))
  return amounts.length ? Math.max(...amounts) : 0
})

/** 后端只返回有收入记录的日期，这里补齐成连续日期 */
function buildSeries() {
  const map = new Map()
  ;(income.value.trend || []).forEach((row) => {
    const day = String(row.day ?? '').slice(0, 10)
    if (day) map.set(day, Number(row.amount || 0))
  })

  const labels = []
  const values = []
  const today = new Date()
  for (let i = days.value - 1; i >= 0; i -= 1) {
    const date = new Date(today)
    date.setDate(today.getDate() - i)
    const key = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(
      date.getDate()
    ).padStart(2, '0')}`
    labels.push(key.slice(5))
    values.push(map.get(key) || 0)
  }
  return { labels, values }
}

async function loadData() {
  loading.value = true
  try {
    income.value = (await dashboardIncome(days.value)) || { total: 0, trend: [] }
    await nextTick()
    renderChart()
  } finally {
    loading.value = false
  }
}

function renderChart() {
  if (!chart && chartRef.value) {
    chart = echarts.init(chartRef.value)
  }
  if (!chart) return
  const { labels, values } = buildSeries()
  chart.setOption({
    tooltip: { trigger: 'axis', valueFormatter: (value) => `￥${Number(value).toFixed(2)}` },
    grid: { left: 50, right: 24, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: labels, boundaryGap: false },
    yAxis: { type: 'value', name: '元' },
    series: [
      {
        name: '收入',
        type: 'line',
        smooth: true,
        symbolSize: 7,
        data: values,
        itemStyle: { color: '#409eff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64,158,255,0.35)' },
            { offset: 1, color: 'rgba(64,158,255,0.02)' }
          ])
        }
      }
    ]
  })
}

function handleResize() {
  chart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<style scoped>
.chart-card {
  padding: 16px;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.chart-title {
  margin-bottom: 8px;
  font-size: 15px;
  font-weight: 600;
}

.chart-body {
  height: 380px;
}
</style>
