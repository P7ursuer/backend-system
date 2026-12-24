<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="所属停车场" clearable style="width: 200px" @change="handleLotChange">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="query.areaId" placeholder="所属区域" clearable style="width: 160px">
        <el-option v-for="area in areas" :key="area.id" :label="area.areaName" :value="area.id" />
      </el-select>
      <el-input
        v-model="query.spaceNo"
        placeholder="车位编号"
        clearable
        style="width: 160px"
        @keyup.enter="search"
      />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div v-if="stats" class="card-grid">
      <div class="stat-card">
        <div class="stat-label">车位总数</div>
        <div class="stat-value">{{ stats.total ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">空闲</div>
        <div class="stat-value" style="color: #67c23a">{{ stats.free ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">占用</div>
        <div class="stat-value" style="color: #409eff">{{ stats.occupied ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">预留</div>
        <div class="stat-value" style="color: #e6a23c">{{ stats.reserved ?? 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">故障</div>
        <div class="stat-value" style="color: #f56c6c">{{ stats.fault ?? 0 }}</div>
      </div>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">车位管理</span>
        <el-button v-perm="'space:add'" type="primary" @click="openCreate">新增车位</el-button>
        <el-button v-perm="'space:add'" plain @click="openBatch">批量生成</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="停车场" min-width="170">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column label="区域" width="110">
          <template #default="{ row }">{{ areaName(row.areaId) }}</template>
        </el-table-column>
        <el-table-column prop="spaceNo" label="车位编号" width="120" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">{{ label('space_type', row.spaceType) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ label('space_status', row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="occupiedPlate" label="占用车牌" width="130" />
        <el-table-column label="坐标" width="120">
          <template #default="{ row }">
            <span v-if="row.xCoordinate || row.yCoordinate">
              {{ row.xCoordinate }} , {{ row.yCoordinate }}
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="图元/绑定" width="170">
          <template #default="{ row }">
            <span v-if="row.width && row.height">{{ row.width }}×{{ row.height }} m</span>
            <span v-else class="text-muted">未设置尺寸</span>
            <el-tag v-if="row.nearElevator === 1" size="small" type="warning" style="margin-left: 4px">近电梯</el-tag>
            <div class="text-muted">{{ row.nodeCode || '未绑定节点' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'space:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-dropdown v-perm="'space:status'" trigger="click" @command="(status) => changeStatus(row, status)">
              <el-button link type="warning">改状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="item in statusOptions"
                    :key="item.value"
                    :command="item.value"
                    :disabled="item.value === row.status"
                  >
                    {{ item.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button v-perm="'space:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="选择停车场" style="width: 100%" @change="loadFormAreas">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域">
          <el-select v-model="form.areaId" placeholder="选择区域" clearable style="width: 100%">
            <el-option v-for="area in formAreas" :key="area.id" :label="area.areaName" :value="area.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车位编号" prop="spaceNo">
          <el-input v-model="form.spaceNo" placeholder="如：A001" />
        </el-form-item>
        <el-form-item label="车位类型">
          <el-select v-model="form.spaceType" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="平面图坐标">
          <div style="display: flex; gap: 8px">
            <el-input v-model="form.xCoordinate" placeholder="X 坐标" />
            <el-input v-model="form.yCoordinate" placeholder="Y 坐标" />
          </div>
        </el-form-item>
        <el-form-item label="图元尺寸">
          <div style="display: flex; gap: 8px">
            <el-input v-model="form.width" placeholder="宽（米）" />
            <el-input v-model="form.height" placeholder="高（米）" />
          </div>
        </el-form-item>
        <el-form-item label="近电梯">
          <el-switch v-model="form.nearElevator" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="位置描述">
          <el-input v-model="form.positionDesc" placeholder="如：靠近电梯厅，步行约 1 分钟" />
        </el-form-item>
        <el-form-item label="绑定节点">
          <el-input v-model="form.nodeCode" placeholder="路网节点编码，由室内地图发布时回写" />
        </el-form-item>
        <el-form-item label="占用车牌">
          <el-input v-model="form.occupiedPlate" placeholder="当前停放车辆车牌" />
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

    <el-dialog v-model="batchDialog.visible" title="批量生成车位" width="520px" destroy-on-close>
      <el-form ref="batchRef" :model="batchForm" :rules="batchRules" label-width="100px">
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="batchForm.lotId" placeholder="选择停车场" style="width: 100%" @change="loadBatchAreas">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域" prop="areaId">
          <el-select v-model="batchForm.areaId" placeholder="选择区域" style="width: 100%">
            <el-option v-for="area in batchAreas" :key="area.id" :label="area.areaName" :value="area.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车位排" prop="rows">
          <el-checkbox-group v-model="batchForm.rows">
            <el-checkbox v-for="row in rowOptions" :key="row" :value="row">{{ row }} 排</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="每排数量">
          <el-input-number v-model="batchForm.count" :min="1" :max="99" />
          <span class="text-muted" style="margin-left: 8px">生成后可在车位编辑中补充坐标与图元尺寸</span>
        </el-form-item>
        <el-form-item label="起始编号">
          <el-input-number v-model="batchForm.start" :min="1" :max="99" />
          <span class="text-muted" style="margin-left: 8px">自动补两位，如 A01</span>
        </el-form-item>
        <el-form-item label="车位类型">
          <el-select v-model="batchForm.spaceType" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="初始状态">
          <el-select v-model="batchForm.status" style="width: 100%">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="batchDialog.saving" @click="submitBatch">生成</el-button>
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
  areaByLot,
  spaceBatchCreate,
  spaceCreate,
  spaceDelete,
  spaceList,
  spaceStats,
  spaceUpdate,
  spaceUpdateStatus
} from '@/api/lot'
import { useDict } from '@/utils/dict'

const { lots, lotName } = useLotOptions()
const { label, options } = useDict('space_type', 'space_status')

const areas = ref([])
const formAreas = ref([])
const stats = ref(null)

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  spaceList,
  { lotId: '', areaId: '', spaceNo: '', status: '' }
)

const typeOptions = computed(() => options('space_type'))
const statusOptions = computed(() => options('space_status'))

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增车位', saving: false })
const form = reactive({})

const rowOptions = ['A', 'B', 'C', 'D']
const batchRef = ref()
const batchAreas = ref([])
const batchDialog = reactive({ visible: false, saving: false })
const batchForm = reactive({})

const batchRules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  areaId: [{ required: true, message: '请选择区域', trigger: 'change' }],
  rows: [{ type: 'array', required: true, message: '请至少选择一个车位排', trigger: 'change' }]
}

const rules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  spaceNo: [{ required: true, message: '请输入车位编号', trigger: 'blur' }]
}

function areaName(areaId) {
  return areas.value.find((item) => item.id === areaId)?.areaName || '-'
}

function statusTag(status) {
  return { FREE: 'success', OCCUPIED: 'primary', RESERVED: 'warning', FAULT: 'danger' }[status] || 'info'
}

async function loadAreas() {
  if (!query.lotId) {
    areas.value = []
    return
  }
  areas.value = (await areaByLot(query.lotId)) || []
}

async function loadStats() {
  if (!query.lotId) {
    stats.value = null
    return
  }
  stats.value = await spaceStats(query.lotId)
}

function handleLotChange() {
  query.areaId = ''
  loadAreas()
  loadStats()
}

function emptyForm() {
  return {
    id: null,
    lotId: query.lotId || '',
    areaId: null,
    spaceNo: '',
    spaceType: 'STANDARD',
    status: 'FREE',
    xCoordinate: '',
    yCoordinate: '',
    width: '4.60',
    height: '7.00',
    nearElevator: 0,
    positionDesc: '',
    nodeCode: '',
    occupiedPlate: '',
    remark: ''
  }
}

async function loadFormAreas() {
  form.areaId = null
  formAreas.value = form.lotId ? (await areaByLot(form.lotId)) || [] : []
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增车位'
  dialog.visible = true
  loadFormAreas()
}

async function openEdit(row) {
  Object.assign(form, emptyForm(), row)
  dialog.mode = 'edit'
  dialog.title = '编辑车位'
  dialog.visible = true
  loadFormAreas()
}

function openBatch() {
  Object.assign(batchForm, {
    lotId: query.lotId || '',
    areaId: null,
    rows: [...rowOptions],
    count: 15,
    start: 1,
    spaceType: 'STANDARD',
    status: 'FREE'
  })
  batchAreas.value = []
  batchDialog.visible = true
  loadBatchAreas()
}

async function loadBatchAreas() {
  batchForm.areaId = null
  batchAreas.value = batchForm.lotId ? (await areaByLot(batchForm.lotId)) || [] : []
}

async function submitBatch() {
  const valid = await batchRef.value.validate().catch(() => false)
  if (!valid) return
  batchDialog.saving = true
  try {
    const created = await spaceBatchCreate({ ...batchForm })
    ElMessage.success(`已生成 ${created} 个车位，重复编号已自动跳过`)
    batchDialog.visible = false
    load()
    loadStats()
  } finally {
    batchDialog.saving = false
  }
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await spaceCreate({ ...form })
    } else {
      await spaceUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
    loadStats()
  } finally {
    dialog.saving = false
  }
}

async function changeStatus(row, status) {
  await spaceUpdateStatus(row.id, status)
  ElMessage.success('状态已更新')
  load()
  loadStats()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除车位「${row.spaceNo}」吗？`, '提示', { type: 'warning' })
  await spaceDelete(row.id)
  ElMessage.success('删除成功')
  load()
  loadStats()
}

onMounted(() => {
  load()
})
</script>
