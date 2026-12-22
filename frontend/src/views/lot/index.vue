<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.lotName"
        placeholder="停车场名称"
        clearable
        style="width: 200px"
        @keyup.enter="search"
      />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option label="运营中" :value="0" />
        <el-option label="停用" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">停车场管理</span>
        <el-button v-perm="'lot:add'" type="primary" @click="openCreate">新增停车场</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="lotName" label="停车场名称" min-width="200" />
        <el-table-column prop="lotCode" label="车场编码" width="120">
          <template #default="{ row }">
            <span v-if="row.lotCode">{{ row.lotCode }}</span>
            <span v-else class="text-muted">未配置</span>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="businessHours" label="营业时间" width="130" />
        <el-table-column prop="totalSpaces" label="总车位" width="90" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '运营中' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'lot:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'lot:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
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
        <el-form-item label="停车场名称" prop="lotName">
          <el-input v-model="form.lotName" placeholder="如：中心广场停车场" />
        </el-form-item>
        <el-form-item label="车场编码" prop="lotCode">
          <el-input v-model="form.lotCode" placeholder="如：gaoke（移动端/设备对接用）" />
          <div class="text-muted">留空则该车场不会下发到 App；需与 App 内置车场 id 一致，字母数字，≤32 位</div>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="详细地址" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="form.businessHours" placeholder="如 00:00-24:00" />
        </el-form-item>
        <el-form-item label="总车位数">
          <el-input-number v-model="form.totalSpaces" :min="0" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input v-model="form.longitude" placeholder="如 121.473701" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input v-model="form.latitude" placeholder="如 31.230416" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">运营中</el-radio>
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { lotCreate, lotDelete, lotGet, lotList, lotUpdate } from '@/api/lot'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  lotList,
  { lotName: '', status: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增停车场', saving: false })
const form = reactive({})

const rules = {
  lotName: [{ required: true, message: '请输入停车场名称', trigger: 'blur' }],
  lotCode: [
    {
      pattern: /^[A-Za-z0-9_-]{0,32}$/,
      message: '车场编码仅支持字母、数字、下划线和中划线，最长 32 位',
      trigger: 'blur'
    }
  ]
}

function emptyForm() {
  return {
    id: null,
    lotCode: '',
    lotName: '',
    address: '',
    businessHours: '',
    totalSpaces: 0,
    contactPhone: '',
    longitude: '',
    latitude: '',
    status: 0,
    remark: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增停车场'
  dialog.visible = true
}

async function openEdit(row) {
  Object.assign(form, emptyForm(), await lotGet(row.id))
  dialog.mode = 'edit'
  dialog.title = '编辑停车场'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await lotCreate({ ...form })
    } else {
      await lotUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除停车场「${row.lotName}」吗？`, '提示', { type: 'warning' })
  await lotDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
