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
        <div class="toolbar-actions">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" :offset="[-2, 4]">
            <el-button @click="openReminders">到期提醒</el-button>
          </el-badge>
          <el-button @click="openRenewRecords">续费记录</el-button>
          <el-button v-perm="'monthlyCard:renew'" :loading="scanning" @click="handleScan">
            立即扫描
          </el-button>
          <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
          <el-button v-perm="'monthlyCard:add'" type="primary" @click="openCreate">新增月卡</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="plateNo" label="车牌号" width="130" />
        <el-table-column label="卡类型" width="90">
          <template #default="{ row }">{{ label('card_type', row.cardType) }}</template>
        </el-table-column>
        <el-table-column label="可用车场" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ lotNames(row.lotIds) }}</template>
        </el-table-column>
        <el-table-column label="生效时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="到期时间" width="180">
          <template #default="{ row }">
            <div>{{ fmtTime(row.endTime) }}</div>
            <el-tag
              v-if="row.status === 'ACTIVE' && remainingDays(row.endTime) !== null"
              :type="remainingDays(row.endTime) <= 7 ? 'warning' : 'info'"
              size="small"
            >
              {{ remainingDaysText(row.endTime) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="90">
          <template #default="{ row }">￥{{ fmtMoney(row.price) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="自动续费" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.autoRenew === 1"
              :disabled="!canEdit"
              @change="(val) => handleAutoRenew(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'monthlyCard:renew'"
              link
              type="primary"
              :disabled="row.status === 'CANCELLED'"
              @click="handleRenew(row)"
            >
              续费
            </el-button>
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
        <el-form-item label="自动续费">
          <el-switch v-model="form.autoRenew" :active-value="1" :inactive-value="0" />
          <span class="form-hint">开启后到期前 3 天自动续费一个周期</span>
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

    <el-drawer v-model="reminderDrawer.visible" title="月租卡到期提醒" size="620px" @open="loadReminders">
      <div class="filter-bar">
        <el-select v-model="reminderQuery.status" placeholder="处理状态" clearable style="width: 130px">
          <el-option label="未处理" value="UNREAD" />
          <el-option label="已处理" value="HANDLED" />
        </el-select>
        <el-select v-model="reminderQuery.remindType" placeholder="提醒类型" clearable style="width: 130px">
          <el-option label="即将到期" value="EXPIRING" />
          <el-option label="已过期" value="EXPIRED" />
        </el-select>
        <el-button type="primary" @click="searchReminders">查询</el-button>
      </div>
      <el-table v-loading="reminderLoading" :data="reminderList" border stripe>
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.remindType === 'EXPIRED' ? 'danger' : 'warning'" size="small">
              {{ row.remindType === 'EXPIRED' ? '已过期' : '即将到期' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="剩余天数" width="100">
          <template #default="{ row }">{{ daysLeftText(row) }}</template>
        </el-table-column>
        <el-table-column label="到期时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'UNREAD' ? 'warning' : 'success'" size="small">
              {{ row.status === 'UNREAD' ? '未处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button
              v-perm="'monthlyCard:edit'"
              link
              type="primary"
              :disabled="row.status !== 'UNREAD'"
              @click="handleReminder(row)"
            >
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="reminderQuery.pageNum"
          v-model:page-size="reminderQuery.pageSize"
          :total="reminderTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next"
          @size-change="loadReminders"
          @current-change="loadReminders"
        />
      </div>
    </el-drawer>

    <el-drawer v-model="renewDrawer.visible" title="月卡续费记录" size="680px" @open="loadRenewRecords">
      <div class="filter-bar">
        <el-input
          v-model="renewQuery.plateNo"
          placeholder="车牌号"
          clearable
          style="width: 150px"
          @keyup.enter="searchRenewRecords"
        />
        <el-select v-model="renewQuery.status" placeholder="结果" clearable style="width: 130px">
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAILED" />
        </el-select>
        <el-button type="primary" @click="searchRenewRecords">查询</el-button>
        <el-button v-perm="'export:data'" :loading="renewExporting" @click="handleRenewExport">
          导出
        </el-button>
      </div>
      <el-table v-loading="renewLoading" :data="renewList" border stripe>
        <el-table-column prop="plateNo" label="车牌号" width="115" />
        <el-table-column label="金额" width="90">
          <template #default="{ row }">￥{{ fmtMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="生效起点" width="165">
          <template #default="{ row }">{{ fmtTime(row.periodStart) }}</template>
        </el-table-column>
        <el-table-column label="续费后到期" width="165">
          <template #default="{ row }">{{ fmtTime(row.periodEnd) }}</template>
        </el-table-column>
        <el-table-column label="来源" width="90">
          <template #default="{ row }">{{ row.source === 'MANUAL' ? '人工' : '自动' }}</template>
        </el-table-column>
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="renewQuery.pageNum"
          v-model:page-size="renewQuery.pageSize"
          :total="renewTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next"
          @size-change="loadRenewRecords"
          @current-change="loadRenewRecords"
        />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import { useUserStore } from '@/store/user'
import {
  monthlyCardAutoRenew,
  monthlyCardCreate,
  monthlyCardDelete,
  monthlyCardGet,
  monthlyCardList,
  monthlyCardReminderHandle,
  monthlyCardReminderList,
  monthlyCardReminderUnread,
  monthlyCardRenew,
  monthlyCardRenewRecordList,
  monthlyCardScan,
  monthlyCardUpdate
} from '@/api/vehicle'
import { useDict } from '@/utils/dict'
import { exportCsv } from '@/utils/download'
import { fmtMoney, fmtTime } from '@/utils/format'

const userStore = useUserStore()
const canEdit = computed(() => userStore.hasPerm('monthlyCard:edit'))

const { lots } = useLotOptions()
const { label, options } = useDict('card_type')
const cardTypeOptions = computed(() => options('card_type'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  monthlyCardList,
  { plateNo: '', status: '' }
)

const formRef = ref()
const exporting = ref(false)
const scanning = ref(false)
const unreadCount = ref(0)

async function loadUnread() {
  unreadCount.value = Number(await monthlyCardReminderUnread()) || 0
}

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv('monthly-card', { plateNo: query.plateNo, status: query.status }, '月租卡')
  } finally {
    exporting.value = false
  }
}

async function handleScan() {
  scanning.value = true
  try {
    const result = await monthlyCardScan()
    ElMessage.success(
      `扫描完成：续费 ${result.renewed} 张，失败 ${result.failed} 张，过期 ${result.expired} 张，新增提醒 ${result.reminders} 条`
    )
    load()
    loadUnread()
  } finally {
    scanning.value = false
  }
}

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

function remainingDays(endTime) {
  if (!endTime) return null
  return Math.ceil((new Date(endTime).getTime() - Date.now()) / 86400000)
}

function remainingDaysText(endTime) {
  const days = remainingDays(endTime)
  if (days === null) return ''
  return days >= 0 ? `剩余 ${days} 天` : `已过期 ${-days} 天`
}

function daysLeftText(row) {
  const days = Number(row.daysLeft ?? 0)
  return row.remindType === 'EXPIRED' ? `已过期 ${Math.abs(days)} 天` : `剩余 ${days} 天`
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
    status: 'ACTIVE',
    autoRenew: 0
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
  form.autoRenew = detail?.autoRenew === 1 ? 1 : 0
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
      status: form.status,
      autoRenew: form.autoRenew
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

async function handleAutoRenew(row, enabled) {
  await monthlyCardAutoRenew(row.id, enabled)
  row.autoRenew = enabled ? 1 : 0
  ElMessage.success(enabled ? '已开启自动续费' : '已关闭自动续费')
}

async function handleRenew(row) {
  const period = row.cardType === 'YEAR' ? '1 年' : '1 个月'
  await ElMessageBox.confirm(
    `确认为「${row.plateNo}」续费 ${period}，金额 ￥${fmtMoney(row.price)}？`,
    '月卡续费',
    { type: 'warning' }
  )
  const record = await monthlyCardRenew(row.id)
  ElMessage.success(`续费成功，新到期时间：${fmtTime(record.periodEnd)}`)
  load()
  loadUnread()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除「${row.plateNo}」的月卡吗？`, '提示', { type: 'warning' })
  await monthlyCardDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

// ------------------------------------------------------------------ 到期提醒
const reminderDrawer = reactive({ visible: false })
const reminderQuery = reactive({ pageNum: 1, pageSize: 10, status: 'UNREAD', remindType: '' })
const reminderList = ref([])
const reminderTotal = ref(0)
const reminderLoading = ref(false)

async function loadReminders() {
  reminderLoading.value = true
  try {
    const res = await monthlyCardReminderList({ ...reminderQuery })
    reminderList.value = res?.list || []
    reminderTotal.value = Number(res?.total || 0)
  } finally {
    reminderLoading.value = false
  }
}

function openReminders() {
  reminderQuery.pageNum = 1
  reminderDrawer.visible = true
}

function searchReminders() {
  reminderQuery.pageNum = 1
  loadReminders()
}

async function handleReminder(row) {
  await monthlyCardReminderHandle(row.id)
  ElMessage.success('已标记为处理完成')
  loadReminders()
  loadUnread()
}

// ------------------------------------------------------------------ 续费记录
const renewDrawer = reactive({ visible: false })
const renewQuery = reactive({ pageNum: 1, pageSize: 10, plateNo: '', status: '' })
const renewList = ref([])
const renewTotal = ref(0)
const renewLoading = ref(false)
const renewExporting = ref(false)

async function loadRenewRecords() {
  renewLoading.value = true
  try {
    const res = await monthlyCardRenewRecordList({ ...renewQuery })
    renewList.value = res?.list || []
    renewTotal.value = Number(res?.total || 0)
  } finally {
    renewLoading.value = false
  }
}

function openRenewRecords() {
  renewQuery.pageNum = 1
  renewDrawer.visible = true
}

function searchRenewRecords() {
  renewQuery.pageNum = 1
  loadRenewRecords()
}

async function handleRenewExport() {
  renewExporting.value = true
  try {
    await exportCsv(
      'monthly-card-renew',
      { plateNo: renewQuery.plateNo, status: renewQuery.status },
      '月卡续费记录'
    )
  } finally {
    renewExporting.value = false
  }
}

onMounted(() => {
  load()
  loadUnread()
})
</script>

<style scoped>
.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.form-hint {
  margin-left: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
