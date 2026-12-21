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
      <el-select v-model="query.exceptionType" placeholder="异常类型" clearable style="width: 170px">
        <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.handleStatus" placeholder="处理状态" clearable style="width: 150px">
        <el-option label="待处理" value="PENDING" />
        <el-option label="处理中" value="PROCESSING" />
        <el-option label="已处理" value="PROCESSED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">异常记录</span>
        <el-button v-perm="'exception:list'" type="primary" @click="openReport">上报异常</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="停车场" min-width="170">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column label="异常类型" width="120">
          <template #default="{ row }">{{ label('exception_type', row.exceptionType) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column label="处理方式" width="120">
          <template #default="{ row }">{{ handleTypeText(row.handleType) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.handleStatus)" size="small">
              {{ statusText(row.handleStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleBy" label="处理人" width="110" />
        <el-table-column label="处理时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.handleTime) || '-' }}</template>
        </el-table-column>
        <el-table-column prop="orderNo" label="关联订单" width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'exception:handle'"
              link
              type="primary"
              :disabled="row.handleStatus === 'PROCESSED'"
              @click="openHandle(row)"
            >
              处理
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

    <el-dialog v-model="handleDialog.visible" title="处理异常" width="480px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="异常类型">
          <span>{{ label('exception_type', handleDialog.row?.exceptionType) }}</span>
        </el-form-item>
        <el-form-item label="处理方式">
          <el-select v-model="handleDialog.handleType" style="width: 100%">
            <el-option label="人工放行" value="MANUAL_OPEN" />
            <el-option label="补录订单" value="SUPPLEMENT" />
            <el-option label="规则兜底" value="RULE_FALLBACK" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联订单号">
          <el-input v-model="handleDialog.orderNo" placeholder="可选，补录场景填写" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="handleDialog.saving" @click="submitHandle">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportDialog.visible" title="上报异常" width="520px" destroy-on-close>
      <el-form ref="reportFormRef" :model="reportForm" :rules="reportRules" label-width="100px">
        <el-form-item label="停车场" prop="lotId">
          <el-select v-model="reportForm.lotId" placeholder="选择停车场" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="reportForm.plateNo" placeholder="无牌车可留空" />
        </el-form-item>
        <el-form-item label="异常类型" prop="exceptionType">
          <el-select v-model="reportForm.exceptionType" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="reportForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="reportDialog.saving" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import { exceptionHandle, exceptionList, exceptionReport } from '@/api/exception'
import { useDict } from '@/utils/dict'
import { fmtTime } from '@/utils/format'

const { lots, lotName } = useLotOptions()
const { label, options } = useDict('exception_type')
const typeOptions = computed(() => options('exception_type'))

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  exceptionList,
  { plateNo: '', exceptionType: '', handleStatus: '' }
)

const handleDialog = reactive({ visible: false, row: null, handleType: 'MANUAL_OPEN', orderNo: '', saving: false })
const reportFormRef = ref()
const reportDialog = reactive({ visible: false, saving: false })
const reportForm = reactive({})

const reportRules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  exceptionType: [{ required: true, message: '请选择异常类型', trigger: 'change' }]
}

function statusText(status) {
  return { PENDING: '待处理', PROCESSING: '处理中', PROCESSED: '已处理' }[status] || status
}

function statusTag(status) {
  return { PENDING: 'warning', PROCESSING: 'primary', PROCESSED: 'success' }[status] || 'info'
}

function handleTypeText(type) {
  return { MANUAL_OPEN: '人工放行', SUPPLEMENT: '补录订单', RULE_FALLBACK: '规则兜底' }[type] || '-'
}

function openHandle(row) {
  handleDialog.row = row
  handleDialog.handleType = 'MANUAL_OPEN'
  handleDialog.orderNo = ''
  handleDialog.visible = true
}

async function submitHandle() {
  handleDialog.saving = true
  try {
    await exceptionHandle(handleDialog.row.id, {
      handleType: handleDialog.handleType,
      orderNo: handleDialog.orderNo
    })
    ElMessage.success('处理完成')
    handleDialog.visible = false
    load()
  } finally {
    handleDialog.saving = false
  }
}

function openReport() {
  Object.assign(reportForm, {
    lotId: query.lotId || lots.value[0]?.id || '',
    plateNo: '',
    exceptionType: 'NO_ENTRY',
    description: ''
  })
  reportDialog.visible = true
}

async function submitReport() {
  const valid = await reportFormRef.value.validate().catch(() => false)
  if (!valid) return
  reportDialog.saving = true
  try {
    await exceptionReport({ ...reportForm })
    ElMessage.success('上报成功')
    reportDialog.visible = false
    load()
  } finally {
    reportDialog.saving = false
  }
}

onMounted(load)
</script>
