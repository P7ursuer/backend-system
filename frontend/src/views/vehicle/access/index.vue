<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.plateNo"
        placeholder="车牌号"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-select v-model="query.entranceExit" placeholder="方向" clearable style="width: 130px">
        <el-option label="进场" value="IN" />
        <el-option label="出场" value="OUT" />
      </el-select>
      <el-select v-model="query.lotId" placeholder="停车场" clearable style="width: 200px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">进出记录</span>
        <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="plateNo" label="车牌号" width="130" />
        <el-table-column prop="recognizePlate" label="识别车牌" width="130" />
        <el-table-column label="方向" width="90">
          <template #default="{ row }">
            <el-tag :type="row.entranceExit === 'IN' ? 'success' : 'warning'" size="small">
              {{ row.entranceExit === 'IN' ? '进场' : '出场' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="停车场" min-width="180">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column prop="deviceId" label="通道设备" width="110" />
        <el-table-column label="通行时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.passTime) }}</template>
        </el-table-column>
        <el-table-column label="人工" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isManual === 1 ? 'warning' : 'info'" size="small">
              {{ row.isManual === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="抓拍" width="90">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              :preview-src-list="[row.imageUrl]"
              preview-teleported
              fit="cover"
              style="width: 44px; height: 32px"
            />
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'accessRecord:correct'" link type="primary" @click="handleCorrect(row)">
              人工纠错
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import { accessRecordCorrect, accessRecordList } from '@/api/vehicle'
import { exportCsv } from '@/utils/download'
import { fmtTime } from '@/utils/format'

const { lots, lotName } = useLotOptions()

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  accessRecordList,
  { plateNo: '', entranceExit: '', lotId: '' }
)

const exporting = ref(false)

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv(
      'access',
      { plateNo: query.plateNo, entranceExit: query.entranceExit, lotId: query.lotId },
      '进出记录'
    )
  } finally {
    exporting.value = false
  }
}

async function handleCorrect(row) {
  const { value } = await ElMessageBox.prompt(
    `请修正识别车牌（当前：${row.recognizePlate || row.plateNo}）`,
    '人工纠错',
    {
      inputValue: row.plateNo,
      inputPattern: /^.{2,16}$/,
      inputErrorMessage: '请输入正确的车牌号'
    }
  )
  await accessRecordCorrect(row.id, value)
  ElMessage.success('纠错成功')
  load()
}

onMounted(load)
</script>
