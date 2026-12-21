<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="plateNo"
        placeholder="请输入车牌号，如 沪A12345"
        clearable
        style="width: 260px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :loading="loading" @click="handleSearch">查询停车位置</el-button>
    </div>

    <div v-if="result" class="table-card">
      <span class="page-title">停放位置</span>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="车牌号">{{ result.plateNo }}</el-descriptions-item>
        <el-descriptions-item label="停车场">{{ result.lotName }}</el-descriptions-item>
        <el-descriptions-item label="区域">{{ result.areaName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ result.floorNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车位号">{{ result.spaceNo }}</el-descriptions-item>
        <el-descriptions-item label="坐标">
          {{ result.x ?? '-' }} , {{ result.y ?? '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="map-board">
        <div class="map-grid">
          <span
            v-if="markerStyle"
            class="map-marker"
            :style="markerStyle"
            :title="`车位 ${result.spaceNo}`"
          >
            {{ result.spaceNo }}
          </span>
        </div>
        <p class="text-muted">示意图：根据车位平面坐标定位，仅作方位参考</p>
      </div>
    </div>

    <div v-else class="table-card">
      <el-empty description="输入车牌号查询车辆当前停放位置" />
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { navFindCar } from '@/api/nav'

const plateNo = ref('')
const loading = ref(false)
const result = ref(null)

const markerStyle = computed(() => {
  if (!result.value?.x && !result.value?.y) return null
  const x = Number(result.value?.x || 0)
  const y = Number(result.value?.y || 0)
  const left = Math.min(Math.max((x % 100) / 100, 0.04), 0.9) * 100
  const top = Math.min(Math.max((y % 100) / 100, 0.08), 0.85) * 100
  return { left: `${left}%`, top: `${top}%` }
})

async function handleSearch() {
  if (!plateNo.value) {
    ElMessage.warning('请输入车牌号')
    return
  }
  loading.value = true
  try {
    result.value = await navFindCar(plateNo.value.trim())
  } catch (e) {
    result.value = null
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.map-board {
  margin-top: 20px;
}

.map-grid {
  position: relative;
  height: 280px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  background-color: #fafafa;
  background-image: linear-gradient(#ebeef5 1px, transparent 1px),
    linear-gradient(90deg, #ebeef5 1px, transparent 1px);
  background-size: 40px 40px;
}

.map-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  padding: 4px 8px;
  font-size: 12px;
  color: #fff;
  background: #409eff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.45);
  white-space: nowrap;
}
</style>
