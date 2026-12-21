<template>
  <div class="page-container">
    <div class="table-toolbar" style="margin-bottom: 12px">
      <span class="page-title" style="margin: 0">运营总览</span>
      <el-button :loading="loading" @click="loadData">刷新数据</el-button>
    </div>

    <div class="card-grid">
      <div class="stat-card">
        <div class="stat-label">车位总数</div>
        <div class="stat-value">{{ overview.totalSpaces ?? 0 }}</div>
        <el-icon class="stat-icon"><Grid /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">空闲车位</div>
        <div class="stat-value" style="color: #67c23a">{{ overview.freeSpaces ?? 0 }}</div>
        <el-icon class="stat-icon"><CircleCheck /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">占用车位</div>
        <div class="stat-value" style="color: #409eff">{{ overview.occupiedSpaces ?? 0 }}</div>
        <el-icon class="stat-icon"><Van /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日订单</div>
        <div class="stat-value">{{ overview.todayOrders ?? 0 }}</div>
        <el-icon class="stat-icon"><Tickets /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日收入</div>
        <div class="stat-value" style="color: #e6a23c">￥{{ fmtMoney(overview.todayIncome) }}</div>
        <el-icon class="stat-icon"><Money /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">待支付订单</div>
        <div class="stat-value" style="color: #f56c6c">{{ overview.unpaidOrders ?? 0 }}</div>
        <el-icon class="stat-icon"><Wallet /></el-icon>
      </div>
      <div class="stat-card">
        <div class="stat-label">设备在线率</div>
        <div class="stat-value">{{ fmtPercent(overview.deviceOnlineRate) }}</div>
        <div class="text-muted" style="margin-top: 4px">
          在线 {{ overview.onlineDevices ?? 0 }} / 共 {{ overview.totalDevices ?? 0 }}
        </div>
        <el-icon class="stat-icon"><Monitor /></el-icon>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-title">车位使用情况</div>
        <div ref="spaceChartRef" class="chart-body"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">设备状态</div>
        <div ref="deviceChartRef" class="chart-body"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { dashboardOverview } from '@/api/dashboard'
import { fmtMoney, fmtPercent } from '@/utils/format'

const loading = ref(false)
const overview = ref({})
const spaceChartRef = ref()
const deviceChartRef = ref()

let spaceChart = null
let deviceChart = null

async function loadData() {
  loading.value = true
  try {
    overview.value = (await dashboardOverview()) || {}
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function renderCharts() {
  const total = Number(overview.value.totalSpaces || 0)
  const free = Number(overview.value.freeSpaces || 0)
  const occupied = Number(overview.value.occupiedSpaces || 0)
  const other = Math.max(total - free - occupied, 0)

  if (!spaceChart && spaceChartRef.value) {
    spaceChart = echarts.init(spaceChartRef.value)
  }
  spaceChart?.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 个（{d}%）' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        label: { formatter: '{b}\n{c}' },
        data: [
          { name: '空闲', value: free, itemStyle: { color: '#67c23a' } },
          { name: '占用', value: occupied, itemStyle: { color: '#409eff' } },
          { name: '其他/故障', value: other, itemStyle: { color: '#e4e7ed' } }
        ]
      }
    ]
  })

  if (!deviceChart && deviceChartRef.value) {
    deviceChart = echarts.init(deviceChartRef.value)
  }
  const online = Number(overview.value.onlineDevices || 0)
  const totalDevices = Number(overview.value.totalDevices || 0)
  deviceChart?.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 台（{d}%）' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: '62%',
        center: ['50%', '45%'],
        label: { formatter: '{b}\n{c}' },
        data: [
          { name: '在线', value: online, itemStyle: { color: '#67c23a' } },
          { name: '离线/故障', value: Math.max(totalDevices - online, 0), itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  })
}

function handleResize() {
  spaceChart?.resize()
  deviceChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  spaceChart?.dispose()
  deviceChart?.dispose()
})
</script>

<style scoped>
.chart-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
  gap: 16px;
}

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
  height: 300px;
}
</style>
