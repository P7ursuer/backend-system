<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="所属停车场" clearable style="width: 200px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="query.deviceType" placeholder="设备类型" clearable style="width: 160px">
        <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-input
        v-model="query.deviceName"
        placeholder="设备名称"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">设备列表</span>
        <el-button v-perm="'device:add'" type="primary" @click="openCreate">新增设备</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="停车场" min-width="170">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="110">
          <template #default="{ row }">{{ label('device_type', row.deviceType) }}</template>
        </el-table-column>
        <el-table-column prop="deviceName" label="设备名称" min-width="160" />
        <el-table-column prop="deviceNo" label="设备编号" width="150" />
        <el-table-column label="出入口" width="100">
          <template #default="{ row }">{{ gateText(row.entranceExit) }}</template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ label('device_status', row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后心跳" width="170">
          <template #default="{ row }">{{ fmtTime(row.lastHeartbeatTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="270" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'device:openGate'" link type="primary" @click="openGateDialog(row)">
              远程开闸
            </el-button>
            <el-button v-perm="'device:heartbeat'" link type="success" @click="handleHeartbeat(row)">
              心跳
            </el-button>
            <el-button v-perm="'device:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'device:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="选择停车场" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备类型" prop="deviceType">
          <el-select v-model="form.deviceType" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" placeholder="如：入口道闸1号" />
        </el-form-item>
        <el-form-item label="设备编号" prop="deviceNo">
          <el-input v-model="form.deviceNo" placeholder="如：GATE-IN-001" />
        </el-form-item>
        <el-form-item label="出入口">
          <el-select v-model="form.entranceExit" placeholder="选择" clearable style="width: 100%">
            <el-option label="入口 IN" value="IN" />
            <el-option label="出口 OUT" value="OUT" />
            <el-option label="场内 INNER" value="INNER" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP 地址">
          <el-input v-model="form.ip" placeholder="如：192.168.1.101" />
        </el-form-item>
        <el-form-item label="通信协议">
          <el-input v-model="form.protocol" placeholder="如：TCP、RTSP、HTTP" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="gateDialog.visible" title="远程开闸" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="设备">
          <span>{{ gateDialog.row?.deviceName }}（{{ gateDialog.row?.deviceNo }}）</span>
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="gateDialog.plateNo" placeholder="可选" />
        </el-form-item>
        <el-form-item label="放行原因">
          <el-input v-model="gateDialog.reason" placeholder="如：无入场记录人工放行" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gateDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="gateDialog.saving" @click="submitOpenGate">确认开闸</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import {
  deviceCreate,
  deviceDelete,
  deviceGet,
  deviceHeartbeat,
  deviceList,
  deviceOpenGate,
  deviceUpdate
} from '@/api/device'
import { useDict } from '@/utils/dict'
import { fmtTime } from '@/utils/format'

const { lots, lotName } = useLotOptions()
const { label, options } = useDict('device_type', 'device_status')

const typeOptions = computed(() => options('device_type'))
const statusOptions = computed(() => options('device_status'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  deviceList,
  { lotId: '', deviceType: '', deviceName: '', status: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增设备', saving: false })
const form = reactive({})
const gateDialog = reactive({ visible: false, row: null, plateNo: '', reason: '', saving: false })

const rules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  deviceType: [{ required: true, message: '请选择设备类型', trigger: 'change' }],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  deviceNo: [{ required: true, message: '请输入设备编号', trigger: 'blur' }]
}

function gateText(value) {
  return { IN: '入口', OUT: '出口', INNER: '场内' }[value] || '-'
}

function statusTag(status) {
  return { ONLINE: 'success', OFFLINE: 'info', FAULT: 'danger' }[status] || 'info'
}

function emptyForm() {
  return {
    id: null,
    lotId: query.lotId || '',
    deviceType: 'GATE',
    deviceName: '',
    deviceNo: '',
    entranceExit: 'IN',
    ip: '',
    protocol: 'TCP',
    status: 'ONLINE',
    remark: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增设备'
  dialog.visible = true
}

async function openEdit(row) {
  Object.assign(form, emptyForm(), await deviceGet(row.id))
  dialog.mode = 'edit'
  dialog.title = '编辑设备'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await deviceCreate({ ...form })
    } else {
      await deviceUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleHeartbeat(row) {
  await deviceHeartbeat(row.id, 'ONLINE')
  ElMessage.success('心跳上报成功')
  load()
}

function openGateDialog(row) {
  gateDialog.row = row
  gateDialog.plateNo = ''
  gateDialog.reason = ''
  gateDialog.visible = true
}

async function submitOpenGate() {
  gateDialog.saving = true
  try {
    await deviceOpenGate(gateDialog.row.id, {
      plateNo: gateDialog.plateNo,
      reason: gateDialog.reason
    })
    ElMessage.success('开闸指令已下发')
    gateDialog.visible = false
  } finally {
    gateDialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除设备「${row.deviceName}」吗？`, '提示', { type: 'warning' })
  await deviceDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
