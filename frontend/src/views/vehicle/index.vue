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
      <el-select v-model="query.vehicleCategory" placeholder="车辆类别" clearable style="width: 150px">
        <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">车辆档案</span>
        <div>
          <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
          <el-button v-perm="'vehicle:add'" type="primary" @click="openCreate">新增车辆</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="plateNo" label="车牌号" width="130" />
        <el-table-column label="车辆类别" width="110">
          <template #default="{ row }">{{ label('vehicle_category', row.vehicleCategory) }}</template>
        </el-table-column>
        <el-table-column prop="vehicleBrand" label="品牌" width="110" />
        <el-table-column prop="vehicleColor" label="颜色" width="90" />
        <el-table-column prop="ownerName" label="车主" width="110" />
        <el-table-column prop="ownerPhone" label="联系方式" width="140" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'vehicle:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'vehicle:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车牌号" prop="plateNo">
          <el-input v-model="form.plateNo" placeholder="如：沪A12345" />
        </el-form-item>
        <el-form-item label="车辆类别">
          <el-select v-model="form.vehicleCategory" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="form.vehicleBrand" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-input v-model="form.vehicleColor" />
        </el-form-item>
        <el-form-item label="车主">
          <el-input v-model="form.ownerName" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.ownerPhone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { vehicleCreate, vehicleDelete, vehicleGet, vehicleList, vehicleUpdate } from '@/api/vehicle'
import { useDict } from '@/utils/dict'
import { exportCsv } from '@/utils/download'
import { fmtTime } from '@/utils/format'

const { label, options } = useDict('vehicle_category')
const categoryOptions = computed(() => options('vehicle_category'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  vehicleList,
  { plateNo: '', vehicleCategory: '' }
)

const formRef = ref()
const exporting = ref(false)

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv('vehicle', { plateNo: query.plateNo, vehicleCategory: query.vehicleCategory }, '车辆档案')
  } finally {
    exporting.value = false
  }
}
const dialog = reactive({ visible: false, mode: 'create', title: '新增车辆', saving: false })
const form = reactive({})

const rules = {
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

function emptyForm() {
  return {
    id: null,
    plateNo: '',
    vehicleCategory: 'TEMP',
    vehicleBrand: '',
    vehicleColor: '',
    ownerName: '',
    ownerPhone: '',
    status: 0,
    remark: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增车辆'
  dialog.visible = true
}

async function openEdit(row) {
  Object.assign(form, emptyForm(), await vehicleGet(row.id))
  dialog.mode = 'edit'
  dialog.title = '编辑车辆'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await vehicleCreate({ ...form })
    } else {
      await vehicleUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除车辆「${row.plateNo}」吗？`, '提示', { type: 'warning' })
  await vehicleDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
