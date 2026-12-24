<template>
  <div ref="rootRef" class="screen-page">
    <header class="screen-head">
      <div class="head-title">
        <span class="head-main">停车场实时车位大屏</span>
        <span class="head-sub">PARKING LOT · LIVE SPACE MONITOR</span>
      </div>

      <div class="lot-switch">
        <el-select
          :model-value="lotId"
          class="lot-select"
          placeholder="请选择停车场"
          popper-class="screen-lot-popper"
          :disabled="!lots.length"
          @change="switchLot"
        >
          <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
        </el-select>
        <span v-if="!lots.length" class="lot-empty">暂无停车场，请先在「停车场管理」中添加</span>
      </div>

      <div class="head-meta">
        <span class="live"><i class="live-dot"></i>实时刷新 {{ REFRESH_SECONDS }}s</span>
        <span class="clock">{{ clockText }}</span>
        <button class="icon-btn" title="立即刷新" @click="loadData(false)">
          <el-icon :size="16"><Refresh /></el-icon>
        </button>
        <button
          v-if="fullscreenSupported"
          class="icon-btn"
          :title="isFullscreen ? '退出全屏' : '全屏展示'"
          @click="toggleFullscreen"
        >
          <el-icon :size="16"><Close v-if="isFullscreen" /><FullScreen v-else /></el-icon>
        </button>
      </div>
    </header>

    <div v-if="errorText" class="screen-tip">
      <p>{{ errorText }}</p>
      <button class="retry-btn" @click="loadData(false)">重新加载</button>
    </div>

    <div v-else-if="!snapshot.lot" class="screen-tip">
      <p>{{ loading ? '数据加载中…' : '请选择一个停车场查看实时车位' }}</p>
    </div>

    <template v-else>
      <div class="screen-subline">
        <span class="lot-name">{{ snapshot.lot.lotName }}</span>
        <span v-if="snapshot.lot.lotCode" class="lot-code">编号 {{ snapshot.lot.lotCode }}</span>
        <span v-if="snapshot.lot.address" class="lot-address">{{ snapshot.lot.address }}</span>
        <span class="sync-time">更新于 {{ lastUpdateText }}</span>
      </div>

      <div class="screen-body">
        <aside class="side-col">
          <section class="panel">
            <div class="panel-title">实时占用率</div>
            <div class="ring-wrap">
              <div class="ring" :style="ringStyle">
                <div class="ring-inner">
                  <span class="ring-value">{{ occupancyPercent }}<em>%</em></span>
                  <span class="ring-label">占用 / 总数 {{ stats.occupied || 0 }} / {{ stats.total || 0 }}</span>
                </div>
              </div>
            </div>
            <ul class="status-list">
              <li v-for="item in statusItems" :key="item.key">
                <span class="dot" :style="{ background: item.color }"></span>
                <span class="status-name">{{ item.label }}</span>
                <span class="status-value">{{ item.value }}</span>
                <span class="status-pct">{{ percentOf(item.value) }}%</span>
              </li>
            </ul>
          </section>

          <section class="panel">
            <div class="panel-title">区域余位分布</div>
            <div v-if="areas.length" class="area-list">
              <div v-for="area in areas" :key="area.areaId" class="area-item">
                <div class="area-head">
                  <span class="area-name">{{ area.areaName }}</span>
                  <span class="area-free">余位 <b>{{ area.free }}</b> / {{ area.total }}</span>
                </div>
                <div class="area-bar">
                  <i
                    :style="{ width: areaBarWidth(area), background: barColor(area.occupancyRate) }"
                  ></i>
                </div>
                <div class="area-sub">
                  占用 {{ area.occupied }} · 预留 {{ area.reserved }} · 故障 {{ area.fault }}
                </div>
              </div>
            </div>
            <p v-else class="panel-empty">尚未配置区域</p>
          </section>
        </aside>

        <section class="panel grid-panel">
          <div class="grid-head">
            <div class="panel-title">车位实时状态</div>
            <div class="legend">
              <span v-for="item in statusItems" :key="item.key">
                <i class="dot" :style="{ background: item.color }"></i>{{ item.label }}
              </span>
            </div>
          </div>

          <div v-if="spaceGroups.length" class="grid-scroll">
            <div v-for="group in spaceGroups" :key="group.key" class="space-group">
              <div class="group-head">
                <span class="group-name">{{ group.areaName }}</span>
                <span class="group-sub">空余 {{ group.free }} / {{ group.total }}</span>
              </div>
              <div class="space-grid">
                <div
                  v-for="space in group.spaces"
                  :key="space.id"
                  class="space-cell"
                  :class="`is-${space.status.toLowerCase()}`"
                >
                  <span class="space-no">{{ space.spaceNo }}</span>
                  <span class="space-note">{{ spaceNote(space) }}</span>
                </div>
              </div>
            </div>
          </div>
          <p v-else class="panel-empty">该停车场暂无车位数据</p>
        </section>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useLotOptions } from '@/composables/useLotOptions'
import { dashboardScreen } from '@/api/dashboard'
import { fmtTime } from '@/utils/format'

const REFRESH_SECONDS = 5

const STATUS_META = {
  FREE: { label: '空闲', color: '#2fe3a1' },
  OCCUPIED: { label: '占用', color: '#4a9bff' },
  RESERVED: { label: '预留', color: '#ffc75a' },
  FAULT: { label: '故障', color: '#ff6b81' }
}

const { lots } = useLotOptions()

const rootRef = ref()
const lotId = ref(null)
const loading = ref(false)
const errorText = ref('')
const snapshot = ref({ lot: null, stats: {}, areas: [], spaces: [] })
const now = ref(new Date())
const isFullscreen = ref(false)
const fullscreenSupported =
  typeof document !== 'undefined' && !!document.documentElement.requestFullscreen

const stats = computed(() => snapshot.value.stats || {})
const areas = computed(() => snapshot.value.areas || [])
const spaces = computed(() => snapshot.value.spaces || [])

const occupancyPercent = computed(() =>
  ((Number(stats.value.occupancyRate) || 0) * 100).toFixed(1)
)

const ringStyle = computed(() => {
  const percent = Math.min(Math.max(Number(occupancyPercent.value) || 0, 0), 100)
  const color = barColor(percent / 100)
  return {
    background: `conic-gradient(${color} 0 ${percent}%, rgba(74, 155, 255, 0.14) ${percent}% 100%)`
  }
})

const statusItems = computed(() =>
  Object.entries(STATUS_META).map(([key, meta]) => ({
    key,
    label: meta.label,
    color: meta.color,
    value: Number(stats.value[key.toLowerCase()]) || 0
  }))
)

const spaceGroups = computed(() => {
  const groups = new Map()
  areas.value.forEach((area) => {
    groups.set(area.areaId, {
      key: `area-${area.areaId}`,
      areaName: area.areaName,
      total: 0,
      free: 0,
      spaces: []
    })
  })
  const unassigned = { key: 'area-none', areaName: '未分区车位', total: 0, free: 0, spaces: [] }
  spaces.value.forEach((space) => {
    const group = (space.areaId && groups.get(space.areaId)) || unassigned
    group.total += 1
    if (space.status === 'FREE') group.free += 1
    group.spaces.push(space)
  })
  const list = [...groups.values()].filter((group) => group.total > 0)
  if (unassigned.total > 0) list.push(unassigned)
  list.forEach((group) =>
    group.spaces.sort((a, b) =>
      String(a.spaceNo).localeCompare(String(b.spaceNo), 'zh-Hans-CN', { numeric: true })
    )
  )
  return list
})

const pad = (value) => String(value).padStart(2, '0')

const clockText = computed(() => {
  const date = now.value
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} 星期${
    weekdays[date.getDay()]
  } ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
})

const lastUpdateText = computed(() => {
  const updatedAt = fmtTime(snapshot.value.updatedAt)
  if (updatedAt) return updatedAt
  const date = now.value
  return `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
})

function barColor(rate) {
  const percent = Number(rate) || 0
  if (percent >= 0.9) return '#ff6b81'
  if (percent >= 0.7) return '#ffc75a'
  return '#3fd6a8'
}

function percentOf(value) {
  const total = Number(stats.value.total) || 0
  return total ? ((value / total) * 100).toFixed(1) : '0.0'
}

function areaBarWidth(area) {
  const percent = Math.min(Math.max(Number(area.occupancyRate) || 0, 0), 1)
  return `${(percent * 100).toFixed(1)}%`
}

function spaceNote(space) {
  if (space.status === 'OCCUPIED') return space.occupiedPlate || '已占用'
  return STATUS_META[space.status]?.label || space.status
}

async function loadData(silent) {
  if (!lotId.value) return
  if (!silent) loading.value = true
  try {
    snapshot.value =
      (await dashboardScreen(lotId.value, silent)) || { lot: null, stats: {}, areas: [], spaces: [] }
    errorText.value = ''
  } catch (e) {
    // 轮询失败保留上一帧数据，首次加载失败才提示重试
    if (!snapshot.value.lot) {
      errorText.value = '数据加载失败，请确认后端服务与「实时大屏」权限配置后重试'
    }
  } finally {
    loading.value = false
  }
}

function switchLot(id) {
  if (id === lotId.value) return
  lotId.value = id
  snapshot.value = { lot: null, stats: {}, areas: [], spaces: [] }
  errorText.value = ''
  loadData(false)
}

function toggleFullscreen() {
  if (document.fullscreenElement) {
    document.exitFullscreen?.()
  } else {
    rootRef.value?.requestFullscreen?.()
  }
}

function handleFullscreenChange() {
  isFullscreen.value = !!document.fullscreenElement
}

watch(
  lots,
  (list) => {
    if (!lotId.value && list.length) {
      lotId.value = list[0].id
      loadData(false)
    }
  },
  { immediate: true }
)

let clockTimer = null
let pollTimer = null

onMounted(() => {
  clockTimer = setInterval(() => {
    now.value = new Date()
  }, 1000)
  pollTimer = setInterval(() => {
    if (!document.hidden) loadData(true)
  }, REFRESH_SECONDS * 1000)
  document.addEventListener('fullscreenchange', handleFullscreenChange)
})

onBeforeUnmount(() => {
  clearInterval(clockTimer)
  clearInterval(pollTimer)
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
})
</script>

<style scoped>
.screen-page {
  min-height: 100%;
  padding: 18px 20px 22px;
  overflow-y: auto;
  color: #dbe9ff;
  font-variant-numeric: tabular-nums;
  background:
    radial-gradient(1100px 520px at 12% -12%, rgba(40, 120, 255, 0.3), transparent 62%),
    radial-gradient(900px 480px at 102% -6%, rgba(0, 220, 190, 0.16), transparent 58%),
    #060f1e;
}

.screen-page:fullscreen {
  height: 100vh;
}

.screen-page ::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.screen-page ::-webkit-scrollbar-thumb {
  background: rgba(74, 155, 255, 0.35);
  border-radius: 3px;
}

.screen-page ::-webkit-scrollbar-track {
  background: transparent;
}

.screen-head {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 14px;
  margin-bottom: 16px;
  border-bottom: 1px solid rgba(74, 155, 255, 0.22);
}

.head-title {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex-shrink: 0;
}

.head-main {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 2px;
  color: #eaf4ff;
  text-shadow: 0 0 18px rgba(74, 155, 255, 0.45);
}

.head-sub {
  font-size: 11px;
  letter-spacing: 3px;
  color: rgba(159, 198, 255, 0.55);
}

.lot-switch {
  display: flex;
  flex: 1;
  align-items: center;
  min-width: 0;
  gap: 10px;
}

.lot-select {
  width: 260px;
  --el-fill-color-blank: transparent;
  --el-text-color-regular: #eaf4ff;
  --el-text-color-placeholder: rgba(159, 198, 255, 0.65);
  --el-border-color: rgba(74, 155, 255, 0.35);
  --el-border-color-hover: #4a9bff;
}

.lot-select :deep(.el-select__wrapper) {
  min-height: 34px;
  background: rgba(20, 52, 96, 0.55);
  border-radius: 6px;
  box-shadow: 0 0 0 1px rgba(74, 155, 255, 0.35) inset;
}

.lot-select :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #4a9bff inset, 0 0 12px rgba(74, 155, 255, 0.35);
}

.lot-select :deep(.el-select__caret) {
  color: #9fc6ff;
}

.lot-empty {
  font-size: 12px;
  color: rgba(159, 198, 255, 0.6);
}

.head-meta {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 14px;
  font-size: 13px;
  color: #9fc6ff;
}

.live {
  display: flex;
  align-items: center;
  gap: 6px;
}

.live-dot {
  width: 8px;
  height: 8px;
  background: #2fe3a1;
  border-radius: 50%;
  box-shadow: 0 0 8px #2fe3a1;
  animation: live-pulse 1.4s infinite;
}

@keyframes live-pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.35;
    transform: scale(0.8);
  }
}

.clock {
  font-family: Consolas, 'Courier New', monospace;
  font-size: 14px;
  color: #cfe4ff;
}

.icon-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  color: #9fc6ff;
  cursor: pointer;
  background: rgba(20, 52, 96, 0.55);
  border: 1px solid rgba(74, 155, 255, 0.3);
  border-radius: 6px;
}

.icon-btn:hover {
  color: #fff;
  border-color: #4a9bff;
}

.screen-subline {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  align-items: baseline;
  margin-bottom: 14px;
}

.lot-name {
  font-size: 20px;
  font-weight: 600;
  color: #eaf4ff;
}

.lot-code,
.lot-address,
.sync-time {
  font-size: 12px;
  color: rgba(159, 198, 255, 0.62);
}

.sync-time {
  margin-left: auto;
}

.screen-body {
  display: grid;
  grid-template-columns: 330px minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.side-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  padding: 14px 16px 16px;
  background: rgba(10, 26, 47, 0.78);
  border: 1px solid rgba(74, 155, 255, 0.2);
  border-radius: 10px;
  box-shadow: inset 0 0 26px rgba(20, 80, 180, 0.16);
}

.panel-title {
  display: flex;
  gap: 8px;
  align-items: center;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #cfe4ff;
}

.panel-title::before {
  width: 4px;
  height: 14px;
  content: '';
  background: linear-gradient(180deg, #5ea6ff, #1b5ce0);
  border-radius: 2px;
}

.ring-wrap {
  display: flex;
  justify-content: center;
  padding: 18px 0 10px;
}

.ring {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 190px;
  height: 190px;
  border-radius: 50%;
  box-shadow: 0 0 30px rgba(47, 227, 161, 0.16);
}

.ring-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 148px;
  height: 148px;
  background: #081527;
  border: 1px solid rgba(74, 155, 255, 0.18);
  border-radius: 50%;
}

.ring-value {
  font-size: 40px;
  font-weight: 700;
  line-height: 1;
  color: #eaf4ff;
}

.ring-value em {
  margin-left: 2px;
  font-size: 15px;
  font-style: normal;
  color: #9fc6ff;
}

.ring-label {
  margin-top: 8px;
  font-size: 12px;
  color: rgba(159, 198, 255, 0.7);
}

.status-list {
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 0;
  margin: 12px 0 0;
  list-style: none;
}

.status-list li {
  display: flex;
  gap: 8px;
  align-items: center;
  font-size: 13px;
}

.dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-name {
  color: rgba(219, 233, 255, 0.78);
}

.status-value {
  margin-left: auto;
  font-size: 17px;
  font-weight: 600;
  color: #eaf4ff;
}

.status-pct {
  width: 58px;
  font-size: 12px;
  color: rgba(159, 198, 255, 0.6);
  text-align: right;
}

.area-list {
  display: flex;
  flex-direction: column;
  gap: 13px;
  max-height: 420px;
  margin-top: 14px;
  overflow-y: auto;
}

.area-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.area-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  font-size: 13px;
}

.area-name {
  color: #dbe9ff;
}

.area-free {
  font-size: 12px;
  color: rgba(159, 198, 255, 0.68);
}

.area-free b {
  font-size: 15px;
  color: #2fe3a1;
}

.area-bar {
  height: 6px;
  overflow: hidden;
  background: rgba(74, 155, 255, 0.14);
  border-radius: 3px;
}

.area-bar i {
  display: block;
  height: 100%;
  border-radius: 3px;
  transition: width 0.6s ease;
}

.area-sub {
  font-size: 11px;
  color: rgba(159, 198, 255, 0.5);
}

.grid-panel {
  display: flex;
  flex-direction: column;
  min-height: 420px;
}

.grid-head {
  display: flex;
  gap: 12px;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 12px;
  color: rgba(219, 233, 255, 0.72);
}

.legend span {
  display: flex;
  gap: 5px;
  align-items: center;
}

.grid-scroll {
  flex: 1;
  max-height: calc(100vh - 260px);
  padding-right: 4px;
  overflow-y: auto;
}

.space-group + .space-group {
  margin-top: 16px;
}

.group-head {
  display: flex;
  gap: 10px;
  align-items: baseline;
  margin-bottom: 8px;
  font-size: 13px;
}

.group-name {
  font-weight: 600;
  color: #cfe4ff;
}

.group-sub {
  font-size: 12px;
  color: rgba(159, 198, 255, 0.6);
}

.space-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(96px, 1fr));
  gap: 8px;
}

.space-cell {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 8px 9px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 6px;
}

.space-cell.is-free {
  background: rgba(47, 227, 161, 0.1);
  border-color: rgba(47, 227, 161, 0.5);
}

.space-cell.is-occupied {
  background: rgba(74, 155, 255, 0.12);
  border-color: rgba(74, 155, 255, 0.55);
}

.space-cell.is-reserved {
  background: rgba(255, 199, 90, 0.12);
  border-color: rgba(255, 199, 90, 0.55);
}

.space-cell.is-fault {
  background: rgba(255, 107, 129, 0.12);
  border-color: rgba(255, 107, 129, 0.55);
}

.space-no {
  font-size: 13px;
  font-weight: 600;
  color: #eaf4ff;
}

.space-cell.is-free .space-no {
  color: #7dffcb;
}

.space-cell.is-occupied .space-no {
  color: #9cc9ff;
}

.space-cell.is-reserved .space-no {
  color: #ffd98a;
}

.space-cell.is-fault .space-no {
  color: #ff9fae;
}

.space-note {
  overflow: hidden;
  font-size: 11px;
  color: rgba(219, 233, 255, 0.55);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.screen-tip {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  color: rgba(159, 198, 255, 0.75);
}

.retry-btn {
  padding: 7px 20px;
  color: #fff;
  cursor: pointer;
  background: linear-gradient(180deg, #2f7dff, #1b5ce0);
  border: none;
  border-radius: 6px;
}

.panel-empty {
  margin: 16px 0 0;
  font-size: 12px;
  color: rgba(159, 198, 255, 0.5);
  text-align: center;
}

@media (max-width: 1200px) {
  .screen-head {
    flex-wrap: wrap;
  }

  .head-meta {
    width: 100%;
    justify-content: flex-end;
  }

  .screen-body {
    grid-template-columns: 1fr;
  }

  .grid-scroll {
    max-height: none;
  }
}
</style>

<style>
/* 下拉面板挂载在 body 上，无法被 scoped 样式命中，这里单独做深色适配 */
.screen-lot-popper.el-popper {
  background: #0b1c30;
  border: 1px solid rgba(74, 155, 255, 0.35);
}

.screen-lot-popper .el-popper__arrow::before {
  background: #0b1c30;
  border-color: rgba(74, 155, 255, 0.35);
}

.screen-lot-popper .el-select-dropdown__item {
  color: rgba(219, 233, 255, 0.82);
}

.screen-lot-popper .el-select-dropdown__item.is-hovering {
  background: rgba(47, 125, 255, 0.22);
}

.screen-lot-popper .el-select-dropdown__item.is-selected {
  font-weight: 600;
  color: #5ea6ff;
}
</style>
