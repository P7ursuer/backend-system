<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.title"
        placeholder="工单标题"
        clearable
        style="width: 200px"
        @keyup.enter="search"
      />
      <el-select v-model="query.type" placeholder="类型" clearable style="width: 150px">
        <el-option label="申诉" value="APPEAL" />
        <el-option label="设备" value="DEVICE" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
        <el-option label="待处理" value="PENDING" />
        <el-option label="处理中" value="PROCESSING" />
        <el-option label="已办结" value="DONE" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">工单管理</span>
        <el-button v-perm="'workOrder:list'" type="primary" @click="openCreate">新建工单</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="orderNo" label="工单号" width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ row.type === 'DEVICE' ? '设备' : '申诉' }}</template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicant" label="申请人" width="110" />
        <el-table-column prop="assignee" label="处理人" width="110" />
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'workOrder:handle'"
              link
              type="primary"
              :disabled="row.status === 'DONE'"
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

    <el-dialog v-model="createDialog.visible" title="新建工单" width="520px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="类型">
          <el-select v-model="createForm.type" style="width: 100%">
            <el-option label="申诉" value="APPEAL" />
            <el-option label="设备" value="DEVICE" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" placeholder="简要描述问题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="createForm.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="createDialog.saving" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleDialog.visible" title="处理工单" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="工单号">
          <span>{{ handleDialog.row?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="handleDialog.status" style="width: 100%">
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已办结" value="DONE" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理人">
          <el-input v-model="handleDialog.assignee" placeholder="处理人姓名" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { workOrderCreate, workOrderHandle, workOrderList } from '@/api/exception'
import { fmtTime } from '@/utils/format'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  workOrderList,
  { type: '', status: '', title: '' }
)

const createFormRef = ref()
const createDialog = reactive({ visible: false, saving: false })
const createForm = reactive({})
const handleDialog = reactive({ visible: false, row: null, status: 'PROCESSING', assignee: '', saving: false })

const createRules = {
  title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }]
}

function statusText(status) {
  return { PENDING: '待处理', PROCESSING: '处理中', DONE: '已办结' }[status] || status
}

function statusTag(status) {
  return { PENDING: 'warning', PROCESSING: 'primary', DONE: 'success' }[status] || 'info'
}

function openCreate() {
  Object.assign(createForm, { type: 'APPEAL', title: '', content: '' })
  createDialog.visible = true
}

async function submitCreate() {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  createDialog.saving = true
  try {
    await workOrderCreate({ ...createForm })
    ElMessage.success('工单已创建')
    createDialog.visible = false
    load()
  } finally {
    createDialog.saving = false
  }
}

function openHandle(row) {
  handleDialog.row = row
  handleDialog.status = row.status === 'PENDING' ? 'PROCESSING' : 'DONE'
  handleDialog.assignee = row.assignee || ''
  handleDialog.visible = true
}

async function submitHandle() {
  handleDialog.saving = true
  try {
    await workOrderHandle(handleDialog.row.id, {
      status: handleDialog.status,
      assignee: handleDialog.assignee
    })
    ElMessage.success('工单已更新')
    handleDialog.visible = false
    load()
  } finally {
    handleDialog.saving = false
  }
}

onMounted(load)
</script>
