<template>
  <div class="page-container">
    <div class="card-grid">
      <div v-for="item in allLots" :key="item.lotId" class="stat-card">
        <div class="stat-label">{{ item.lotName }}</div>
        <div class="stat-value" style="color: #409eff">{{ item.free ?? 0 }}</div>
        <div class="text-muted" style="margin-top: 4px">空闲 / 总车位 {{ item.total ?? 0 }}</div>
      </div>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">余位服务</span>
        <div style="display: flex; gap: 10px">
          <el-select v-model="lotId" placeholder="选择停车场" style="width: 220px" @change="loadAvailable">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
          <el-button type="primary" @click="loadAll">刷新总览</el-button>
        </div>
      </div>

      <el-empty v-if="!lotId" description="请选择停车场查看分区余位" />
      <template v-else>
        <div class="card-grid">
          <div class="stat-card">
            <div class="stat-label">总车位</div>
            <div class="stat-value">{{ available.total ?? 0 }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">剩余车位</div>
            <div class="stat-value" style="color: #67c23a">{{ available.free ?? 0 }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">使用率</div>
            <div class="stat-value">
              {{ usageRate }}
            </div>
          </div>
        </div>

        <el-table :data="available.byArea || []" border stripe>
          <el-table-column prop="areaName" label="区域" min-width="140">
            <template #default="{ row }">{{ row.areaName || '未分区' }}</template>
          </el-table-column>
          <el-table-column prop="total" label="车位总数" width="130" />
          <el-table-column prop="free" label="空闲" width="130" />
          <el-table-column label="占用" width="130">
            <template #default="{ row }">{{ (row.total || 0) - (row.free || 0) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useLotOptions } from '@/composables/useLotOptions'
import { navAvailable, navAvailableAll } from '@/api/nav'

const { lots } = useLotOptions()
const lotId = ref('')
const available = ref({})
const allLots = ref([])

const usageRate = computed(() => {
  const total = Number(available.value.total || 0)
  const free = Number(available.value.free || 0)
  if (!total) return '0%'
  return `${(((total - free) / total) * 100).toFixed(1)}%`
})

async function loadAvailable() {
  if (!lotId.value) return
  available.value = (await navAvailable(lotId.value)) || {}
}

async function loadAll() {
  allLots.value = (await navAvailableAll()) || []
}

onMounted(async () => {
  await loadAll()
  if (lots.value.length) {
    lotId.value = lots.value[0].id
    loadAvailable()
  }
})
</script>
