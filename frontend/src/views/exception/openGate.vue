<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">人工放行</span>
      </div>
      <el-form :model="form" inline class="gate-form">
        <el-form-item label="道闸设备">
          <el-select v-model="form.deviceId" placeholder="选择道闸" filterable style="width: 240px">
            <el-option
              v-for="device in gates"
              :key="device.id"
              :label="`${device.deviceName}（${device.deviceNo}）`"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="form.plateNo" placeholder="可选" style="width: 180px" />
        </el-form-item>
        <el-form-item label="放行原因">
          <el-input v-model="form.reason" placeholder="如：无入场记录人工放行" style="width: 260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submitOpen">确认开闸</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card" style="margin-top: 16px">
      <div class="table-toolbar">
        <span class="page-title">放行记录</span>
        <div style="display: flex; gap: 10px">
          <el-input
            v-model="query.plateNo"
            placeholder="车牌号"
            clearable
            style="width: 180px"
            @keyup.enter="search"
          />
          <el-button @click="search">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="deviceId" label="设备" width="100" />
        <el-table-column prop="plateNo" label="车牌号" width="130" />
        <el-table-column prop="reason" label="放行原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="操作人" width="120" />
        <el-table-column label="放行时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { deviceList } from '@/api/device'
import { openGate, openGateRecords } from '@/api/exception'
import { fmtTime } from '@/utils/format'

const gates = ref([])
const submitting = ref(false)
const form = reactive({ deviceId: '', plateNo: '', reason: '' })

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  openGateRecords,
  { plateNo: '' }
)

function resetQuery() {
  query.plateNo = ''
  search()
}

async function submitOpen() {
  if (!form.deviceId) {
    ElMessage.warning('请选择道闸设备')
    return
  }
  submitting.value = true
  try {
    await openGate({ ...form })
    ElMessage.success('开闸成功，已记录放行日志')
    form.plateNo = ''
    form.reason = ''
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  load()
  deviceList({ pageNum: 1, pageSize: 500, deviceType: 'GATE' }).then((res) => {
    gates.value = res?.list || []
  })
})
</script>

<style scoped>
.gate-form {
  padding-top: 4px;
}
</style>
