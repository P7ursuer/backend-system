<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="停车场" clearable style="width: 200px" @change="onLotChange">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="query.areaId" placeholder="楼层" clearable style="width: 150px" @change="load">
        <el-option v-for="area in areas" :key="area.id" :label="area.areaName" :value="area.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px" @change="load">
        <el-option label="正常" value="ACTIVE" />
        <el-option label="低电量" value="LOW_BATTERY" />
        <el-option label="离线" value="OFFLINE" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="UUID / Major / Minor" clearable style="width: 220px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-perm="'beacon:edit'" type="success" @click="openCreate">新增信标</el-button>
      <el-button v-perm="'beacon:import'" @click="importDialog.visible = true">CSV 导入</el-button>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="lotName" label="停车场" min-width="160" show-overflow-tooltip />
        <el-table-column prop="areaName" label="楼层" width="100" />
        <el-table-column prop="uuid" label="UUID" min-width="230" show-overflow-tooltip />
        <el-table-column prop="major" label="Major" width="80" />
        <el-table-column prop="minor" label="Minor" width="80" />
        <el-table-column label="安装坐标" width="130">
          <template #default="{ row }">{{ row.x }}, {{ row.y }}</template>
        </el-table-column>
        <el-table-column prop="txPower" label="TxPower" width="90" />
        <el-table-column label="电量" width="80">
          <template #default="{ row }">
            <span v-if="row.battery != null">{{ row.battery }}%</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : row.status === 'LOW_BATTERY' ? 'warning' : 'info'" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'beacon:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'beacon:edit'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="dialog.visible" :title="form.id ? '编辑信标' : '新增信标'" width="560px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="停车场 / 楼层">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-select v-model="dialog.lotId" placeholder="停车场" style="flex: 1" @change="loadDialogAreas">
              <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
            </el-select>
            <el-select v-model="form.areaId" placeholder="楼层" style="flex: 1">
              <el-option v-for="area in dialogAreas" :key="area.id" :label="area.areaName" :value="area.id" />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="UUID">
          <el-input v-model="form.uuid" placeholder="iBeacon UUID，如 FDA50693-A4E2-4FB1-AFCF-C6EB07647825" />
        </el-form-item>
        <el-form-item label="Major / Minor">
          <div style="display: flex; gap: 8px">
            <el-input-number v-model="form.major" :min="0" :max="65535" />
            <el-input-number v-model="form.minor" :min="0" :max="65535" />
          </div>
        </el-form-item>
        <el-form-item label="安装坐标">
          <div style="display: flex; gap: 8px">
            <el-input-number v-model="form.x" :step="0.5" :precision="2" />
            <el-input-number v-model="form.y" :step="0.5" :precision="2" />
          </div>
        </el-form-item>
        <el-form-item label="TxPower">
          <el-input-number v-model="form.txPower" :min="-100" :max="0" />
          <span class="text-muted" style="margin-left: 8px">1 米处参考 RSSI，默认 -59</span>
        </el-form-item>
        <el-form-item label="电量">
          <el-input-number v-model="form.battery" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="低电量" value="LOW_BATTERY" />
            <el-option label="离线" value="OFFLINE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importDialog.visible" title="CSV 批量导入信标" width="620px">
      <el-alert
        type="info"
        :closable="false"
        title="每行：uuid,major,minor,x,y[,txPower,installHeight,battery,status]，支持首行表头"
        style="margin-bottom: 10px"
      />
      <el-form label-width="90px">
        <el-form-item label="停车场">
          <el-select v-model="importDialog.lotId" style="width: 100%" @change="loadImportAreas">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层">
          <el-select v-model="importDialog.areaId" style="width: 100%">
            <el-option v-for="area in importAreas" :key="area.id" :label="area.areaName" :value="area.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="CSV">
          <el-input v-model="importDialog.csv" type="textarea" :rows="10" placeholder="uuid,major,minor,x,y,txPower
FDA50693-A4E2-4FB1-AFCF-C6EB07647825,1001,1,6,6,-59" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="importDialog.saving" @click="submitImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { areaByLot } from '@/api/lot'
import { beaconCreate, beaconDelete, beaconImport, beaconList, beaconUpdate } from '@/api/indoor'
import { useLotOptions } from '@/composables/useLotOptions'

const { lots } = useLotOptions()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const areas = ref([])
const query = reactive({ lotId: '', areaId: '', status: '', keyword: '', page: 1, pageSize: 20 })

const dialog = reactive({ visible: false, saving: false, lotId: '' })
const dialogAreas = ref([])
const form = reactive({})

const importDialog = reactive({ visible: false, saving: false, lotId: '', areaId: '', csv: '' })
const importAreas = ref([])

const statusText = (status) => ({ ACTIVE: '正常', LOW_BATTERY: '低电量', OFFLINE: '离线' }[status] || status)

async function load() {
  loading.value = true
  try {
    const data = await beaconList({ ...query, pageNum: query.page, pageSize: query.pageSize })
    rows.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function onLotChange() {
  query.areaId = ''
  areas.value = query.lotId ? (await areaByLot(query.lotId)) || [] : []
  load()
}

function reset() {
  Object.assign(query, { lotId: '', areaId: '', status: '', keyword: '', page: 1 })
  areas.value = []
  load()
}

function openCreate() {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, {
    areaId: query.areaId || null,
    uuid: 'FDA50693-A4E2-4FB1-AFCF-C6EB07647825',
    major: 1,
    minor: 1,
    x: 0,
    y: 0,
    txPower: -59,
    battery: null,
    status: 'ACTIVE'
  })
  dialog.lotId = query.lotId || ''
  loadDialogAreas()
  dialog.visible = true
}

async function openEdit(row) {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, { ...row })
  dialog.lotId = row.lotId
  await loadDialogAreas()
  dialog.visible = true
}

async function loadDialogAreas() {
  dialogAreas.value = dialog.lotId ? (await areaByLot(dialog.lotId)) || [] : []
}

async function submit() {
  if (!form.areaId) {
    ElMessage.warning('请选择楼层')
    return
  }
  dialog.saving = true
  try {
    if (form.id) await beaconUpdate({ ...form })
    else await beaconCreate({ ...form })
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除信标 ${row.uuid}/${row.major}/${row.minor} 吗？`, '提示', { type: 'warning' })
  await beaconDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

async function loadImportAreas() {
  importDialog.areaId = ''
  importAreas.value = importDialog.lotId ? (await areaByLot(importDialog.lotId)) || [] : []
}

async function submitImport() {
  if (!importDialog.areaId) {
    ElMessage.warning('请选择导入楼层')
    return
  }
  importDialog.saving = true
  try {
    const result = await beaconImport({ areaId: importDialog.areaId, csv: importDialog.csv })
    if (result.errors?.length) {
      ElMessage.warning(`成功 ${result.success} 条，失败 ${result.errors.length} 条：${result.errors[0].reason}`)
    } else {
      ElMessage.success(`导入成功 ${result.success} 条`)
      importDialog.visible = false
    }
    load()
  } finally {
    importDialog.saving = false
  }
}

onMounted(load)
</script>
