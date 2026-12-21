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
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
        <el-option label="生效中" value="ACTIVE" />
        <el-option label="已过期" value="EXPIRED" />
        <el-option label="已退订" value="CANCELLED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">月租卡管理</span>
        <el-button v-perm="'monthlyCard:add'" type="primary" @click="openCreate">新增月卡</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="plateNo" label="车牌号" width="140" />
        <el-table-column label="卡类型" width="100">
          <template #default="{ row }">{{ label('card_type', row.cardType) }}</template>
        </el-table-column>
        <el-table-column label="可用车场" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ lotNames(row.lotIds) }}</template>
        </el-table-column>
        <el-table-column label="生效时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="到期时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="{ row }">￥{{ fmtMoney(row.price) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'monthlyCard:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'monthlyCard:delete'" link type="danger" @click="handleDelete(row)">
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车牌号" prop="plateNo">
          <el-input v-model="form.plateNo" placeholder="如：沪A12345" />
        </el-form-item>
        <el-form-item label="卡类型">
          <el-select v-model="form.cardType" style="width: 100%">
            <el-option v-for="item in cardTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="可用车场">
          <el-select v-model="form.lotIdList" multiple placeholder="可多选" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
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
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="价格(元)">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="生效中" value="ACTIVE" />
            <el-option label="已过期" value="EXPIRED" />
            <el-option label="已退订" value="CANCELLED" />
          </el-select>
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
import {
  monthlyCardCreate,
  monthlyCardDelete,
  monthlyCardGet,
  monthlyCardList,
  monthlyCardUpdate
} from '@/api/vehicle'
import { useDict } from '@/utils/dict'
import { fmtMoney, fmtTime } from '@/utils/format'

const { lots } = useLotOptions()
const { label, options } = useDict('card_type')
const cardTypeOptions = computed(() => options('card_type'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  monthlyCardList,
  { plateNo: '', status: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增月卡', saving: false })
const form = reactive({})

const rules = {
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

function statusText(status) {
  return { ACTIVE: '生效中', EXPIRED: '已过期', CANCELLED: '已退订' }[status] || status
}

function statusTag(status) {
  return { ACTIVE: 'success', EXPIRED: 'info', CANCELLED: 'danger' }[status] || 'info'
}

function lotNames(lotIds) {
  if (!lotIds) return '-'
  return String(lotIds)
    .split(',')
    .map((id) => lots.value.find((lot) => String(lot.id) === String(id))?.lotName || id)
    .join('、')
}

function emptyForm() {
  return {
    id: null,
    plateNo: '',
    cardType: 'MONTH',
    lotIdList: [],
    startTime: '',
    endTime: '',
    price: 0,
    status: 'ACTIVE'
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增月卡'
  dialog.visible = true
}

async function openEdit(row) {
  const detail = await monthlyCardGet(row.id)
  Object.assign(form, emptyForm(), detail)
  form.lotIdList = detail?.lotIds ? String(detail.lotIds).split(',').map(Number) : []
  dialog.mode = 'edit'
  dialog.title = '编辑月卡'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    const payload = {
      id: form.id,
      plateNo: form.plateNo,
      cardType: form.cardType,
      lotIds: (form.lotIdList || []).join(','),
      startTime: form.startTime,
      endTime: form.endTime,
      price: form.price,
      status: form.status
    }
    if (dialog.mode === 'create') {
      await monthlyCardCreate(payload)
    } else {
      await monthlyCardUpdate(payload)
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除「${row.plateNo}」的月卡吗？`, '提示', { type: 'warning' })
  await monthlyCardDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
