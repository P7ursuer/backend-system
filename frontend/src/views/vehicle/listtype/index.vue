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
      <el-select v-model="query.listType" placeholder="名单类型" clearable style="width: 150px">
        <el-option v-for="item in listTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">黑白名单</span>
        <el-button v-perm="'vehicleList:add'" type="primary" @click="openCreate">新增名单</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="plateNo" label="车牌号" width="140" />
        <el-table-column label="名单类型" width="110">
          <template #default="{ row }">
            <el-tag :type="row.listType === 'BLACK' ? 'danger' : 'success'" size="small">
              {{ label('list_type', row.listType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '生效' : '失效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="生效时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.startTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="失效时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.endTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'vehicleList:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'vehicleList:delete'" link type="danger" @click="handleDelete(row)">
              删除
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车牌号" prop="plateNo">
          <el-input v-model="form.plateNo" placeholder="如：沪A12345" />
        </el-form-item>
        <el-form-item label="名单类型" prop="listType">
          <el-select v-model="form.listType" style="width: 100%">
            <el-option v-for="item in listTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="form.reason" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="失效时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">生效</el-radio>
            <el-radio :value="1">失效</el-radio>
          </el-radio-group>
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
import {
  vehicleListCreate,
  vehicleListDelete,
  vehicleListQuery,
  vehicleListUpdate
} from '@/api/vehicle'
import { useDict } from '@/utils/dict'
import { fmtTime } from '@/utils/format'

const { label, options } = useDict('list_type')
const listTypeOptions = computed(() => options('list_type'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  vehicleListQuery,
  { plateNo: '', listType: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增名单', saving: false })
const form = reactive({})

const rules = {
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  listType: [{ required: true, message: '请选择名单类型', trigger: 'change' }]
}

function emptyForm() {
  return {
    id: null,
    plateNo: '',
    listType: 'WHITE',
    reason: '',
    status: 0,
    startTime: '',
    endTime: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增名单'
  dialog.visible = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), row)
  dialog.mode = 'edit'
  dialog.title = '编辑名单'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await vehicleListCreate({ ...form })
    } else {
      await vehicleListUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除「${row.plateNo}」的名单记录吗？`, '提示', { type: 'warning' })
  await vehicleListDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
