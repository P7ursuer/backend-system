<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.orderNo"
        placeholder="订单号"
        clearable
        style="width: 200px"
        @keyup.enter="search"
      />
      <el-select v-model="query.channel" placeholder="支付渠道" clearable style="width: 150px">
        <el-option v-for="item in channelOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">支付流水</span>
        <div>
          <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
          <el-button v-perm="'payment:callback'" type="primary" @click="openCallback">支付回调联调</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="transactionNo" label="第三方流水号" min-width="180" show-overflow-tooltip />
        <el-table-column label="渠道" width="110">
          <template #default="{ row }">{{ label('pay_channel', row.channel) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">￥{{ fmtMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'info'" size="small">
              {{ row.status === 'SUCCESS' ? '成功' : row.status === 'FAILED' ? '失败' : '已退款' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="回调时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.notifyTime) }}</template>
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

    <el-dialog v-model="dialog.visible" title="支付回调联调" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="订单号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="parking_order.order_no" />
        </el-form-item>
        <el-form-item label="支付渠道" prop="channel">
          <el-select v-model="form.channel" style="width: 100%">
            <el-option v-for="item in channelOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="第三方流水号">
          <el-input v-model="form.transactionNo" placeholder="可选" />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="submit">提交回调</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { paymentCallback, paymentList } from '@/api/fee'
import { useDict } from '@/utils/dict'
import { exportCsv } from '@/utils/download'
import { fmtMoney, fmtTime } from '@/utils/format'

const { label, options } = useDict('pay_channel')
const channelOptions = computed(() => options('pay_channel'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  paymentList,
  { orderNo: '', channel: '' }
)

const formRef = ref()
const exporting = ref(false)

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv('payment', { orderNo: query.orderNo, channel: query.channel }, '支付流水')
  } finally {
    exporting.value = false
  }
}
const dialog = reactive({ visible: false, saving: false })
const form = reactive({})

const rules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  channel: [{ required: true, message: '请选择支付渠道', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

function openCallback() {
  Object.assign(form, { orderNo: '', channel: 'WECHAT', transactionNo: '', amount: 0 })
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    await paymentCallback({ ...form })
    ElMessage.success('回调成功，订单已置为已支付')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

onMounted(load)
</script>
