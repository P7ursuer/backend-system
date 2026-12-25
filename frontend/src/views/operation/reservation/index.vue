<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="停车场" clearable style="width: 200px" @change="search">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px" @change="search">
        <el-option label="进行中" value="ACTIVE" />
        <el-option label="已到达" value="ARRIVED" />
        <el-option label="已取消" value="CANCELLED" />
        <el-option label="已过期" value="EXPIRED" />
      </el-select>
      <el-input v-model="query.phone" placeholder="车主手机号" clearable style="width: 180px" @keyup.enter="search" />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
      <span class="text-muted">进行中预约由后台定时任务每分钟释放超时记录</span>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="phone" label="车主" width="130" />
        <el-table-column prop="nickname" label="昵称" width="120" show-overflow-tooltip />
        <el-table-column prop="lotName" label="停车场" min-width="170" show-overflow-tooltip />
        <el-table-column prop="floorName" label="楼层" width="110" />
        <el-table-column prop="spaceNo" label="车位" width="90" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="预约时间" width="170" />
        <el-table-column prop="expiresAt" label="保留至" width="170" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'ACTIVE'"
              v-perm="'reservation:forceCancel'"
              link
              type="danger"
              @click="forceCancel(row)"
            >
              强制取消
            </el-button>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useLotOptions } from '@/composables/useLotOptions'
import { reservationCancel, reservationList } from '@/api/operation'
import { exportCsv } from '@/utils/download'

const { lots } = useLotOptions()

const loading = ref(false)
const exporting = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ lotId: '', status: '', phone: '', page: 1, pageSize: 20 })

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv('reservation', { lotId: query.lotId, status: query.status, phone: query.phone }, '车位预约')
  } finally {
    exporting.value = false
  }
}

const statusText = (status) =>
  ({ ACTIVE: '进行中', ARRIVED: '已到达', CANCELLED: '已取消', EXPIRED: '已过期' }[status] || status)
const statusType = (status) =>
  ({ ACTIVE: 'warning', ARRIVED: 'success', CANCELLED: 'info', EXPIRED: 'danger' }[status] || 'info')

async function load() {
  loading.value = true
  try {
    const data = await reservationList({ ...query, pageNum: query.page, pageSize: query.pageSize })
    rows.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { lotId: '', status: '', phone: '', page: 1 })
  load()
}

async function forceCancel(row) {
  await ElMessageBox.confirm(
    `确认强制取消 ${row.phone} 在 ${row.lotName} ${row.spaceNo} 的预约？车位将释放为可预约。`,
    '强制取消',
    { type: 'warning' }
  )
  await reservationCancel(row.id)
  ElMessage.success('已取消')
  load()
}

onMounted(load)
</script>
