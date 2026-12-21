<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.dictName"
        placeholder="字典名称"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-input
        v-model="query.dictType"
        placeholder="字典类型"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">字典类型</span>
        <el-button v-perm="'system:dict:add'" type="primary" @click="openTypeCreate">新增字典类型</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        highlight-current-row
        @current-change="handleTypeSelect"
      >
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="dictName" label="字典名称" min-width="140" />
        <el-table-column prop="dictType" label="字典类型" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:dict:edit'" link type="primary" @click.stop="openTypeEdit(row)">
              编辑
            </el-button>
            <el-button v-perm="'system:dict:delete'" link type="danger" @click.stop="handleTypeDelete(row)">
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

    <div class="table-card" style="margin-top: 16px">
      <div class="table-toolbar">
        <span class="page-title">
          字典数据
          <span class="text-muted" style="font-size: 13px">
            {{ dataQuery.dictType ? `（当前类型：${dataQuery.dictType}）` : '（未选择类型，展示全部）' }}
          </span>
        </span>
        <div>
          <el-input
            v-model="dataQuery.dictLabel"
            placeholder="标签"
            clearable
            style="width: 160px; margin-right: 12px"
            @keyup.enter="searchData"
          />
          <el-button @click="searchData">查询</el-button>
          <el-button v-perm="'system:dict:add'" type="primary" @click="openDataCreate">新增数据</el-button>
        </div>
      </div>

      <el-table v-loading="dataLoading" :data="dataList" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="dictType" label="字典类型" min-width="150" />
        <el-table-column prop="dictLabel" label="标签" min-width="130" />
        <el-table-column prop="dictValue" label="键值" min-width="120" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:dict:edit'" link type="primary" @click="openDataEdit(row)">编辑</el-button>
            <el-button v-perm="'system:dict:delete'" link type="danger" @click="handleDataDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="dataQuery.pageNum"
          v-model:page-size="dataQuery.pageSize"
          :total="dataTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleDataSizeChange"
          @current-change="handleDataPageChange"
        />
      </div>
    </div>

    <el-dialog v-model="typeDialog.visible" :title="typeDialog.title" width="500px" destroy-on-close>
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="90px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" placeholder="如：车位状态" />
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="typeForm.dictType" placeholder="如：space_status" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="typeForm.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="typeDialog.saving" @click="submitType">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dataDialog.visible" :title="dataDialog.title" width="500px" destroy-on-close>
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="90px">
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="dataForm.dictType" placeholder="如：space_status" />
        </el-form-item>
        <el-form-item label="标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" placeholder="显示文本，如：空闲" />
        </el-form-item>
        <el-form-item label="键值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" placeholder="实际值，如：FREE" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dataForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dataForm.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dataDialog.saving" @click="submitData">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import {
  dictDataCreate,
  dictDataDelete,
  dictDataList,
  dictDataUpdate,
  dictTypeCreate,
  dictTypeDelete,
  dictTypeList,
  dictTypeUpdate
} from '@/api/system'

const {
  list,
  total,
  loading,
  query,
  load,
  search,
  reset,
  handleSizeChange,
  handleCurrentChange
} = useTable(dictTypeList, { dictName: '', dictType: '' })

const dataList = ref([])
const dataTotal = ref(0)
const dataLoading = ref(false)
const dataQuery = reactive({ pageNum: 1, pageSize: 10, dictType: '', dictLabel: '' })

const typeFormRef = ref()
const dataFormRef = ref()
const typeDialog = reactive({ visible: false, mode: 'create', title: '', saving: false })
const dataDialog = reactive({ visible: false, mode: 'create', title: '', saving: false })
const typeForm = reactive({})
const dataForm = reactive({})

const typeRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }]
}
const dataRules = {
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
  dictLabel: [{ required: true, message: '请输入标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入键值', trigger: 'blur' }]
}

async function loadData() {
  dataLoading.value = true
  try {
    const res = await dictDataList({ ...dataQuery })
    dataList.value = res?.list || []
    dataTotal.value = Number(res?.total || 0)
  } finally {
    dataLoading.value = false
  }
}

function searchData() {
  dataQuery.pageNum = 1
  loadData()
}

function handleDataSizeChange(size) {
  dataQuery.pageSize = size
  loadData()
}

function handleDataPageChange(page) {
  dataQuery.pageNum = page
  loadData()
}

function handleTypeSelect(row) {
  if (!row) return
  dataQuery.dictType = row.dictType
  searchData()
}

function openTypeCreate() {
  Object.assign(typeForm, { id: null, dictName: '', dictType: '', status: 0, remark: '' })
  typeDialog.mode = 'create'
  typeDialog.title = '新增字典类型'
  typeDialog.visible = true
}

function openTypeEdit(row) {
  Object.assign(typeForm, { id: null, dictName: '', dictType: '', status: 0, remark: '' }, row)
  typeDialog.mode = 'edit'
  typeDialog.title = '编辑字典类型'
  typeDialog.visible = true
}

async function submitType() {
  const valid = await typeFormRef.value.validate().catch(() => false)
  if (!valid) return
  typeDialog.saving = true
  try {
    if (typeDialog.mode === 'create') {
      await dictTypeCreate({ ...typeForm })
    } else {
      await dictTypeUpdate({ ...typeForm })
    }
    ElMessage.success('保存成功')
    typeDialog.visible = false
    load()
  } finally {
    typeDialog.saving = false
  }
}

async function handleTypeDelete(row) {
  await ElMessageBox.confirm(`确认删除字典类型「${row.dictName}」吗？`, '提示', { type: 'warning' })
  await dictTypeDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

function openDataCreate() {
  Object.assign(dataForm, {
    id: null,
    dictType: dataQuery.dictType || '',
    dictLabel: '',
    dictValue: '',
    sort: 0,
    status: 0,
    remark: ''
  })
  dataDialog.mode = 'create'
  dataDialog.title = '新增字典数据'
  dataDialog.visible = true
}

function openDataEdit(row) {
  Object.assign(dataForm, row)
  dataDialog.mode = 'edit'
  dataDialog.title = '编辑字典数据'
  dataDialog.visible = true
}

async function submitData() {
  const valid = await dataFormRef.value.validate().catch(() => false)
  if (!valid) return
  dataDialog.saving = true
  try {
    if (dataDialog.mode === 'create') {
      await dictDataCreate({ ...dataForm })
    } else {
      await dictDataUpdate({ ...dataForm })
    }
    ElMessage.success('保存成功')
    dataDialog.visible = false
    loadData()
  } finally {
    dataDialog.saving = false
  }
}

async function handleDataDelete(row) {
  await ElMessageBox.confirm(`确认删除字典数据「${row.dictLabel}」吗？`, '提示', { type: 'warning' })
  await dictDataDelete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  load()
  loadData()
})
</script>
