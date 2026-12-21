<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="lotId" placeholder="选择停车场" style="width: 220px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="spaceType" placeholder="车位类型（可选）" clearable style="width: 180px">
        <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" :loading="loading" @click="loadRecommend">推荐空闲车位</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">车位推荐</span>
        <span class="text-muted">共 {{ list.length }} 个可用推荐</span>
      </div>

      <el-empty v-if="!list.length" description="暂无推荐结果，请选择停车场后查询" />
      <div v-else class="space-grid">
        <div v-for="space in list" :key="space.id" class="space-card">
          <div class="space-no">{{ space.spaceNo }}</div>
          <div class="space-meta">{{ label('space_type', space.spaceType) }}</div>
          <div class="space-meta">
            坐标：{{ space.xCoordinate ?? '-' }} , {{ space.yCoordinate ?? '-' }}
          </div>
          <el-tag type="success" size="small" style="margin-top: 8px">空闲</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useLotOptions } from '@/composables/useLotOptions'
import { navRecommend } from '@/api/nav'
import { useDict } from '@/utils/dict'

const { lots } = useLotOptions()
const { label, options } = useDict('space_type')
const typeOptions = computed(() => options('space_type'))

const lotId = ref('')
const spaceType = ref('')
const loading = ref(false)
const list = ref([])

async function loadRecommend() {
  if (!lotId.value) {
    ElMessage.warning('请选择停车场')
    return
  }
  loading.value = true
  try {
    list.value = (await navRecommend(lotId.value, spaceType.value)) || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (lots.value.length) {
    lotId.value = lots.value[0].id
  }
})
</script>

<style scoped>
.space-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 14px;
}

.space-card {
  padding: 14px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  background: #fafcff;
  transition: all 0.2s;
}

.space-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 14px rgba(64, 158, 255, 0.15);
}

.space-no {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.space-meta {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
}
</style>
