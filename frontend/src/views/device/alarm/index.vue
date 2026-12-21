<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.deviceId" placeholder="设备" clearable filterable style="width: 220px">
        <el-option
          v-for="device in devices"
          :key="device.id"
          :label="`${device.deviceName}（${device.deviceNo}）`"
          :value="device.id"
        />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
        <el-option label="待处理" value="PENDING" />
        <el-option label="已处理" value="PROCESSED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">设备告警</span>
        <el-button v-perm="'device:alarm'" type="primary" @click="openCreate">手动上报告警</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="设备" min-width="180">
          <template #default="{ row }">{{ deviceName(row.deviceId) }}</template>
        </el-table-column>
        <el-table-column label="告警类型" width="120">
          <template #default="{ row }">{{ alarmTypeText(row.alarmType) }}</template>
        </el-table-column>
        <el-table-column prop="alarmContent" label="告警内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PENDING' ? 'warning' : 'success'" size="small">
              {{ row.status === 'PENDING' ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="processBy" label="处理人" width="110" />
        <el-table-column label="处理时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.processTime) || '-' }}</template>
        </el-table-column>
        <el-table-column prop="processResult" label="处理结果" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'device:alarm'"
              link
              type="primary"
              :disabled="row.status !== 'PENDING'"
              @click="openProcess(row)"
            >
              处理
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

    <el-dialog v-model="processDialog.visible" title="处理告警" width="480px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="告警内容">
          <span>{{ processDialog.row?.alarmContent }}</span>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input v-model="processDialog.processResult" type="textarea" :rows="3" placeholder="填写处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="processDialog.saving" @click="submitProcess">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="createDialog.visible" title="手动上报告警" width="480px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="设备">
          <el-select v-model="createDialog.form.deviceId" filterable style="width: 100%">
            <el-option
              v-for="device in devices"
              :key="device.id"
              :label="`${device.deviceName}（${device.deviceNo}）`"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="告警类型">
          <el-select v-model="createDialog.form.alarmType" style="width: 100%">
            <el-option label="离线" value="OFFLINE" />
            <el-option label="故障" value="FAULT" />
            <el-option label="低电量" value="LOW_BATTERY" />
          </el-select>
        </el-form-item>
        <el-form-item label="告警内容">
          <el-input v-model="createDialog.form.alarmContent" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="createDialog.saving" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { alarmCreate, alarmList, alarmProcess, deviceList } from '@/api/device'
import { fmtTime } from '@/utils/format'

const devices = ref([])

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  alarmList,
  { deviceId: '', status: '' }
)

const processDialog = reactive({ visible: false, row: null, processResult: '', saving: false })
const createDialog = reactive({
  visible: false,
  saving: false,
  form: { deviceId: '', alarmType: 'OFFLINE', alarmContent: '' }
})

function deviceName(deviceId) {
  const device = devices.value.find((item) => item.id === deviceId)
  return device ? `${device.deviceName}（${device.deviceNo}）` : deviceId
}

function alarmTypeText(type) {
  return { OFFLINE: '离线', FAULT: '故障', LOW_BATTERY: '低电量' }[type] || type || '-'
}

function openProcess(row) {
  processDialog.row = row
  processDialog.processResult = ''
  processDialog.visible = true
}

async function submitProcess() {
  if (!processDialog.processResult) {
    ElMessage.warning('请填写处理结果')
    return
  }
  processDialog.saving = true
  try {
    await alarmProcess(processDialog.row.id, processDialog.processResult)
    ElMessage.success('已处理')
    processDialog.visible = false
    load()
  } finally {
    processDialog.saving = false
  }
}

function openCreate() {
  createDialog.form = { deviceId: '', alarmType: 'OFFLINE', alarmContent: '' }
  createDialog.visible = true
}

async function submitCreate() {
  if (!createDialog.form.deviceId) {
    ElMessage.warning('请选择设备')
    return
  }
  createDialog.saving = true
  try {
    await alarmCreate({ ...createDialog.form })
    ElMessage.success('上报成功')
    createDialog.visible = false
    load()
  } finally {
    createDialog.saving = false
  }
}

onMounted(() => {
  load()
  deviceList({ pageNum: 1, pageSize: 500 }).then((res) => {
    devices.value = res?.list || []
  })
})
</script>
