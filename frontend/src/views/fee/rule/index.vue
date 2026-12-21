<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="停车场" clearable style="width: 200px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="query.vehicleCategory" placeholder="车辆类别" clearable style="width: 150px">
        <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">计费规则</span>
        <el-button v-perm="'feeRule:add'" type="primary" @click="openCreate">新增规则</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="停车场" min-width="170">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column label="车辆类别" width="100">
          <template #default="{ row }">{{ label('vehicle_category', row.vehicleCategory) }}</template>
        </el-table-column>
        <el-table-column prop="ruleName" label="规则名称" min-width="160" />
        <el-table-column label="免费时长" width="100">
          <template #default="{ row }">{{ row.freeMinutes }} 分钟</template>
        </el-table-column>
        <el-table-column label="首时段" width="140">
          <template #default="{ row }">
            {{ row.firstPeriodMinutes }} 分钟 / ￥{{ fmtMoney(row.firstPeriodPrice) }}
          </template>
        </el-table-column>
        <el-table-column label="续时段" width="140">
          <template #default="{ row }">
            {{ row.unitPeriodMinutes }} 分钟 / ￥{{ fmtMoney(row.unitPeriodPrice) }}
          </template>
        </el-table-column>
        <el-table-column label="单日封顶" width="110">
          <template #default="{ row }">￥{{ fmtMoney(row.dailyCap) }}</template>
        </el-table-column>
        <el-table-column label="夜间时段" width="150">
          <template #default="{ row }">
            <span v-if="row.nightStart">{{ row.nightStart }} ~ {{ row.nightEnd }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'feeRule:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'feeRule:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="选择停车场" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车辆类别" prop="vehicleCategory">
          <el-select v-model="form.vehicleCategory" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则名称">
          <el-input v-model="form.ruleName" placeholder="如：临停标准费率" />
        </el-form-item>
        <el-form-item label="免费时长(分钟)">
          <el-input-number v-model="form.freeMinutes" :min="0" />
        </el-form-item>
        <el-form-item label="首时段(分钟)">
          <el-input-number v-model="form.firstPeriodMinutes" :min="0" />
        </el-form-item>
        <el-form-item label="首时段价格(元)">
          <el-input-number v-model="form.firstPeriodPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="续时段(分钟)">
          <el-input-number v-model="form.unitPeriodMinutes" :min="0" />
        </el-form-item>
        <el-form-item label="续时段价格(元)">
          <el-input-number v-model="form.unitPeriodPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="单日封顶(元)">
          <el-input-number v-model="form.dailyCap" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="夜间开始">
          <el-input v-model="form.nightStart" placeholder="如 22:00" />
        </el-form-item>
        <el-form-item label="夜间结束">
          <el-input v-model="form.nightEnd" placeholder="如 08:00" />
        </el-form-item>
        <el-form-item label="夜间单价(元)">
          <el-input-number v-model="form.nightUnitPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">启用</el-radio>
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
import { useLotOptions } from '@/composables/useLotOptions'
import { feeRuleCreate, feeRuleDelete, feeRuleGet, feeRuleList, feeRuleUpdate } from '@/api/fee'
import { useDict } from '@/utils/dict'
import { fmtMoney } from '@/utils/format'

const { lots, lotName } = useLotOptions()
const { label, options } = useDict('vehicle_category')
const categoryOptions = computed(() => options('vehicle_category'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  feeRuleList,
  { lotId: '', vehicleCategory: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增规则', saving: false })
const form = reactive({})

const rules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  vehicleCategory: [{ required: true, message: '请选择车辆类别', trigger: 'change' }]
}

function emptyForm() {
  return {
    id: null,
    lotId: query.lotId || '',
    vehicleCategory: 'TEMP',
    ruleName: '',
    freeMinutes: 30,
    firstPeriodMinutes: 60,
    firstPeriodPrice: 5,
    unitPeriodMinutes: 60,
    unitPeriodPrice: 2,
    dailyCap: 30,
    nightStart: '',
    nightEnd: '',
    nightUnitPrice: null,
    status: 0,
    remark: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增规则'
  dialog.visible = true
}

async function openEdit(row) {
  Object.assign(form, emptyForm(), await feeRuleGet(row.id))
  dialog.mode = 'edit'
  dialog.title = '编辑规则'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await feeRuleCreate({ ...form })
    } else {
      await feeRuleUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除计费规则「${row.ruleName}」吗？`, '提示', { type: 'warning' })
  await feeRuleDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
