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
      <el-select v-model="query.status" placeholder="开票状态" clearable style="width: 150px">
        <el-option label="待开票" value="PENDING" />
        <el-option label="已开票" value="ISSUED" />
        <el-option label="已驳回" value="REJECTED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">发票管理</span>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="orderNo" label="订单号" min-width="190" show-overflow-tooltip />
        <el-table-column prop="plateNo" label="车牌号" width="110" />
        <el-table-column label="开票金额" width="110">
          <template #default="{ row }">￥{{ fmtMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="抬头类型" width="100">
          <template #default="{ row }">{{ titleTypeText(row.titleType) }}</template>
        </el-table-column>
        <el-table-column prop="titleName" label="发票抬头" min-width="150" show-overflow-tooltip />
        <el-table-column prop="taxNo" label="税号" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注/发票信息" min-width="160" show-overflow-tooltip />
        <el-table-column label="申请时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-perm="'invoice:issue'"
              link
              type="primary"
              :disabled="row.status !== 'PENDING'"
              @click="openHandle(row, 'issue')"
            >
              开票
            </el-button>
            <el-button
              v-perm="'invoice:issue'"
              link
              type="danger"
              :disabled="row.status !== 'PENDING'"
              @click="openHandle(row, 'reject')"
            >
              驳回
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

    <el-dialog v-model="detailDialog.visible" title="开票申请详情" width="560px">
      <el-descriptions v-if="detailDialog.row" :column="2" border>
        <el-descriptions-item label="订单号" :span="2">{{ detailDialog.row.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ detailDialog.row.plateNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开票金额">￥{{ fmtMoney(detailDialog.row.amount) }}</el-descriptions-item>
        <el-descriptions-item label="抬头类型">{{ titleTypeText(detailDialog.row.titleType) }}</el-descriptions-item>
        <el-descriptions-item label="发票抬头">{{ detailDialog.row.titleName }}</el-descriptions-item>
        <el-descriptions-item label="税号">{{ detailDialog.row.taxNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="接收邮箱">{{ detailDialog.row.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(detailDialog.row.status) }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ fmtTime(detailDialog.row.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注/发票信息" :span="2">{{ detailDialog.row.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="handleDialog.visible"
      :title="handleDialog.mode === 'issue' ? '确认开票' : '驳回开票申请'"
      width="480px"
      destroy-on-close
    >
      <el-form label-width="90px">
        <el-form-item label="订单号">
          <span>{{ handleDialog.row?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="开票金额">
          <span>￥{{ fmtMoney(handleDialog.row?.amount) }}</span>
        </el-form-item>
        <el-form-item :label="handleDialog.mode === 'issue' ? '发票信息' : '驳回原因'" :required="handleDialog.mode === 'reject'">
          <el-input
            v-model="handleDialog.remark"
            type="textarea"
            :rows="3"
            :placeholder="
              handleDialog.mode === 'issue' ? '选填，可填发票号或下载地址' : '必填，驳回原因将同步给车主'
            "
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="handleDialog.saving" @click="submitHandle">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { invoiceDetail, invoiceIssue, invoiceList, invoiceReject } from '@/api/invoice'
import { fmtMoney, fmtTime } from '@/utils/format'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  invoiceList,
  { plateNo: '', status: '' }
)

const detailDialog = reactive({ visible: false, row: null })
const handleDialog = reactive({ visible: false, mode: 'issue', row: null, remark: '', saving: false })

function titleTypeText(type) {
  return type === 'COMPANY' ? '单位' : '个人'
}

function statusText(status) {
  return { PENDING: '待开票', ISSUED: '已开票', REJECTED: '已驳回' }[status] || status
}

function statusTag(status) {
  return { PENDING: 'warning', ISSUED: 'success', REJECTED: 'danger' }[status] || 'info'
}

async function openDetail(row) {
  detailDialog.row = await invoiceDetail(row.id)
  detailDialog.visible = true
}

function openHandle(row, mode) {
  handleDialog.row = row
  handleDialog.mode = mode
  handleDialog.remark = ''
  handleDialog.visible = true
}

async function submitHandle() {
  if (handleDialog.mode === 'reject' && !handleDialog.remark.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  handleDialog.saving = true
  try {
    const payload = { remark: handleDialog.remark.trim() }
    if (handleDialog.mode === 'issue') {
      await invoiceIssue(handleDialog.row.id, payload)
    } else {
      await invoiceReject(handleDialog.row.id, payload)
    }
    ElMessage.success(handleDialog.mode === 'issue' ? '开票成功' : '已驳回')
    handleDialog.visible = false
    load()
  } finally {
    handleDialog.saving = false
  }
}

onMounted(load)
</script>
