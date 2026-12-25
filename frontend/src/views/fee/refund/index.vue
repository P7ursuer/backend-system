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
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
        <el-option label="待审批" value="PENDING" />
        <el-option label="已通过" value="APPROVED" />
        <el-option label="已驳回" value="REJECTED" />
        <el-option label="已退款" value="REFUNDED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">退款管理</span>
        <div>
          <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
          <el-button v-perm="'refund:apply'" type="primary" @click="openApply">申请退款</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="orderNo" label="订单号" min-width="190" show-overflow-tooltip />
        <el-table-column prop="refundNo" label="退款单号" min-width="170" show-overflow-tooltip />
        <el-table-column label="退款金额" width="110">
          <template #default="{ row }">￥{{ fmtMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="退款原因" min-width="170" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyBy" label="申请人" width="110" />
        <el-table-column prop="approveBy" label="审批人" width="110" />
        <el-table-column label="审批时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.approveTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'refund:approve'"
              link
              type="primary"
              :disabled="row.status !== 'PENDING'"
              @click="openApprove(row)"
            >
              审批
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

    <el-dialog v-model="applyDialog.visible" title="申请退款" width="500px" destroy-on-close>
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-form-item label="订单号" prop="orderNo">
          <el-input v-model="applyForm.orderNo" placeholder="parking_order.order_no" />
        </el-form-item>
        <el-form-item label="退款金额" prop="amount">
          <el-input-number v-model="applyForm.amount" :min="0.01" :precision="2" />
        </el-form-item>
        <el-form-item label="退款原因">
          <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="applyDialog.saving" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="approveDialog.visible" title="退款审批" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="退款单号">
          <span>{{ approveDialog.row?.refundNo }}</span>
        </el-form-item>
        <el-form-item label="金额">
          <span>￥{{ fmtMoney(approveDialog.row?.amount) }}</span>
        </el-form-item>
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveDialog.approved">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="approveDialog.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="approveDialog.saving" @click="submitApprove">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { refundApply, refundApprove, refundList } from '@/api/fee'
import { exportCsv } from '@/utils/download'
import { fmtMoney, fmtTime } from '@/utils/format'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  refundList,
  { orderNo: '', status: '' }
)

const exporting = ref(false)

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv('refund', { orderNo: query.orderNo, status: query.status }, '退款记录')
  } finally {
    exporting.value = false
  }
}

const applyFormRef = ref()
const applyDialog = reactive({ visible: false, saving: false })
const applyForm = reactive({})
const approveDialog = reactive({ visible: false, row: null, approved: true, remark: '', saving: false })

const applyRules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入退款金额', trigger: 'blur' }]
}

function statusText(status) {
  return { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回', REFUNDED: '已退款' }[status] || status
}

function statusTag(status) {
  return { PENDING: 'warning', APPROVED: 'primary', REJECTED: 'danger', REFUNDED: 'success' }[status] || 'info'
}

function openApply() {
  Object.assign(applyForm, { orderNo: '', amount: 0.01, reason: '' })
  applyDialog.visible = true
}

async function submitApply() {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return
  applyDialog.saving = true
  try {
    await refundApply({ ...applyForm })
    ElMessage.success('退款申请已提交')
    applyDialog.visible = false
    load()
  } finally {
    applyDialog.saving = false
  }
}

function openApprove(row) {
  approveDialog.row = row
  approveDialog.approved = true
  approveDialog.remark = ''
  approveDialog.visible = true
}

async function submitApprove() {
  approveDialog.saving = true
  try {
    await refundApprove(approveDialog.row.id, {
      approved: approveDialog.approved,
      remark: approveDialog.remark
    })
    ElMessage.success('审批完成')
    approveDialog.visible = false
    load()
  } finally {
    approveDialog.saving = false
  }
}

onMounted(load)
</script>
