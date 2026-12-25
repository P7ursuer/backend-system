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
      <el-select v-model="query.payStatus" placeholder="支付状态" clearable style="width: 150px">
        <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.lotId" placeholder="停车场" clearable style="width: 200px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">停车订单</span>
        <div>
          <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
          <el-button v-perm="'order:create'" type="primary" @click="openCreate('create')">生成订单</el-button>
          <el-button v-perm="'order:supplement'" @click="openCreate('supplement')">补录订单</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="190" show-overflow-tooltip />
        <el-table-column label="停车场" min-width="170">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column label="入场时间" width="165">
          <template #default="{ row }">{{ fmtTime(row.entranceTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="出场时间" width="165">
          <template #default="{ row }">{{ fmtTime(row.exitTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="时长" width="90">
          <template #default="{ row }">{{ row.parkingMinutes }} 分钟</template>
        </el-table-column>
        <el-table-column label="应付" width="90">
          <template #default="{ row }">￥{{ fmtMoney(row.feeAmount) }}</template>
        </el-table-column>
        <el-table-column label="实付" width="90">
          <template #default="{ row }">￥{{ fmtMoney(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.payStatus)" size="small">
              {{ label('order_status', row.payStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付渠道" width="110">
          <template #default="{ row }">{{ row.payChannel ? label('pay_channel', row.payChannel) : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'order:detail'" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="!row.exitTime"
              v-perm="'order:supplement'"
              link
              type="warning"
              :loading="exitingId === row.id"
              @click="handleExit(row)"
            >
              确认出场
            </el-button>
            <el-button
              v-if="row.payStatus === 'UNPAID' && row.exitTime"
              v-perm="'payment:confirm'"
              link
              type="success"
              @click="openPay(row)"
            >
              确认收款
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

    <el-drawer v-model="detail.visible" title="订单详情" size="40%">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ detail.row?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="停车场">{{ lotName(detail.row?.lotId) }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ detail.row?.plateNo }}</el-descriptions-item>
        <el-descriptions-item label="入场时间">{{ fmtTime(detail.row?.entranceTime) }}</el-descriptions-item>
        <el-descriptions-item label="出场时间">{{ fmtTime(detail.row?.exitTime) }}</el-descriptions-item>
        <el-descriptions-item label="停车时长">{{ detail.row?.parkingMinutes }} 分钟</el-descriptions-item>
        <el-descriptions-item label="应付金额">￥{{ fmtMoney(detail.row?.feeAmount) }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">￥{{ fmtMoney(detail.row?.discountAmount) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">￥{{ fmtMoney(detail.row?.payAmount) }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">{{ label('order_status', detail.row?.payStatus) }}</el-descriptions-item>
        <el-descriptions-item label="支付渠道">
          {{ detail.row?.payChannel ? label('pay_channel', detail.row.payChannel) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ fmtTime(detail.row?.payTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.row?.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="选择停车场" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌号" prop="plateNo">
          <el-input v-model="form.plateNo" placeholder="如：沪A12345" />
        </el-form-item>
        <el-form-item label="车辆类别">
          <el-select v-model="form.vehicleCategory" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="入场时间" prop="entranceTime">
          <el-date-picker
            v-model="form.entranceTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择入场时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="出场时间">
          <el-date-picker
            v-model="form.exitTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择出场时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="submit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pay.visible" title="确认收款" width="440px" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ pay.row?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ pay.row?.plateNo }}</el-descriptions-item>
        <el-descriptions-item label="应收金额">￥{{ fmtMoney(pay.row?.payAmount) }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="90px" style="margin-top: 16px">
        <el-form-item label="收款渠道">
          <el-select v-model="pay.channel" style="width: 100%">
            <el-option label="现金" value="CASH" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pay.visible = false">取消</el-button>
        <el-button type="primary" :loading="pay.saving" @click="submitPay">确认收款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import { orderCreate, orderDetail, orderExit, orderList, orderSupplement, paymentConfirm } from '@/api/fee'
import { useDict } from '@/utils/dict'
import { exportCsv } from '@/utils/download'
import { fmtMoney, fmtTime } from '@/utils/format'

const { lots, lotName } = useLotOptions()
const { label, options } = useDict('order_status', 'pay_channel', 'vehicle_category')
const statusOptions = computed(() => options('order_status'))
const categoryOptions = computed(() => options('vehicle_category'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  orderList,
  { plateNo: '', payStatus: '', lotId: '' }
)

const detail = reactive({ visible: false, row: null })
const exporting = ref(false)
const exitingId = ref(null)

async function handleExit(row) {
  try {
    await ElMessageBox.confirm(
      `确认为车牌 ${row.plateNo} 的车辆办理出场？将按入场时间自动计算停车时长与费用。`,
      '确认出场',
      { type: 'warning', confirmButtonText: '确认出场', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  exitingId.value = row.id
  try {
    const updated = await orderExit(row.id)
    ElMessage.success(`已出场：${updated.parkingMinutes} 分钟，应付 ￥${fmtMoney(updated.feeAmount)}`)
    load()
  } finally {
    exitingId.value = null
  }
}

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv(
      'order',
      { plateNo: query.plateNo, payStatus: query.payStatus, lotId: query.lotId },
      '停车订单'
    )
  } finally {
    exporting.value = false
  }
}
const pay = reactive({ visible: false, row: null, channel: 'CASH', saving: false })
const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '生成订单', saving: false })
const form = reactive({})

const rules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  entranceTime: [{ required: true, message: '请选择入场时间', trigger: 'change' }]
}

function statusTag(status) {
  return { UNPAID: 'warning', PAID: 'success', REFUNDED: 'info', CANCELLED: 'danger' }[status] || 'info'
}

async function openDetail(row) {
  detail.row = await orderDetail(row.id)
  detail.visible = true
}

function openPay(row) {
  pay.row = row
  pay.channel = 'CASH'
  pay.visible = true
}

async function submitPay() {
  pay.saving = true
  try {
    await paymentConfirm(pay.row.orderNo, pay.channel)
    ElMessage.success('收款成功')
    pay.visible = false
    load()
  } finally {
    pay.saving = false
  }
}

function openCreate(mode) {
  Object.assign(form, {
    lotId: query.lotId || '',
    plateNo: '',
    vehicleCategory: 'TEMP',
    entranceTime: '',
    exitTime: '',
    remark: ''
  })
  dialog.mode = mode
  dialog.title = mode === 'create' ? '生成订单' : '补录订单'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await orderCreate({ ...form })
    } else {
      await orderSupplement({ ...form })
    }
    ElMessage.success('操作成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

onMounted(load)
</script>
