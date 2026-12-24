<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="query.lotId" placeholder="所属停车场" clearable style="width: 220px">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-input
        v-model="query.areaName"
        placeholder="区域名称"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">区域管理</span>
        <el-button v-perm="'area:add'" type="primary" @click="openCreate">新增区域</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="所属停车场" min-width="180">
          <template #default="{ row }">{{ lotName(row.lotId) }}</template>
        </el-table-column>
        <el-table-column prop="areaName" label="区域名称" width="140" />
        <el-table-column prop="areaCode" label="区域编码" width="110" />
        <el-table-column prop="floorNo" label="楼层" width="90" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="导航配置" width="140">
          <template #default="{ row }">
            <el-tag :type="row.navStatus === 'PUBLISHED' ? 'success' : 'info'" size="small">
              {{ row.navStatus === 'PUBLISHED' ? '已发布' : '草稿' }}
            </el-tag>
            <el-tag v-if="row.imageUrl" size="small" style="margin-left: 4px">有底图</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="比例尺" width="110">
          <template #default="{ row }">
            <span v-if="row.metersPerPx">{{ row.metersPerPx }} m/px</span>
            <span v-else class="text-muted">未标定</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'area:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'indoor:map:edit'" link type="success" @click="openPlan(row)">平面图</el-button>
            <el-button v-perm="'area:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属停车场" prop="lotId">
          <el-select v-model="form.lotId" placeholder="选择停车场" style="width: 100%">
            <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="区域名称" prop="areaName">
          <el-input v-model="form.areaName" placeholder="如：A区" />
        </el-form-item>
        <el-form-item label="区域编码">
          <el-input v-model="form.areaCode" placeholder="如：A" />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input v-model="form.floorNo" placeholder="如：B1" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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

    <el-dialog v-model="planDialog.visible" title="楼层平面图与比例尺" width="640px" destroy-on-close>
      <el-form label-width="110px">
        <el-form-item label="所属楼层">
          <el-input :model-value="planArea.areaName" disabled />
        </el-form-item>
        <el-form-item label="平面图">
          <div style="display: flex; align-items: center; gap: 12px; width: 100%">
            <el-image
              v-if="planForm.imageUrl"
              :src="planForm.imageUrl"
              :preview-src-list="[planForm.imageUrl]"
              fit="contain"
              style="width: 120px; height: 80px; border: 1px solid #ebeef5; border-radius: 4px"
            />
            <el-upload
              :show-file-list="false"
              :before-upload="handlePlanUpload"
              accept="image/png,image/jpeg"
            >
              <el-button plain>上传 / 替换（png/jpg，≤2MB）</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="像素尺寸">
          <div style="display: flex; gap: 8px">
            <el-input-number v-model="planForm.planWidthPx" :min="0" placeholder="宽 px" />
            <el-input-number v-model="planForm.planHeightPx" :min="0" placeholder="高 px" />
          </div>
        </el-form-item>
        <el-form-item label="比例尺">
          <el-input-number v-model="planForm.metersPerPx" :min="0.0001" :step="0.01" :precision="4" />
          <span class="text-muted" style="margin-left: 8px">1 像素对应米数，用于画布坐标换算</span>
        </el-form-item>
        <el-form-item label="入口节点">
          <el-input v-model="planForm.entryNodeCode" placeholder="如 N_ENTRY，需与路网节点编码一致" />
        </el-form-item>
        <el-form-item label="出口节点">
          <el-input v-model="planForm.exitNodeCode" placeholder="如 N_EXIT" />
        </el-form-item>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="保存标定参数后，请到「导航配置 › 室内地图」维护路网并发布。"
        />
      </el-form>
      <template #footer>
        <el-button @click="planDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="planDialog.saving" @click="submitPlan">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { useLotOptions } from '@/composables/useLotOptions'
import { areaCreate, areaDelete, areaList, areaUpdate } from '@/api/lot'
import { indoorPlan, indoorPlanSave, uploadFile } from '@/api/indoor'

const { lots, lotName } = useLotOptions()

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  areaList,
  { lotId: '', areaName: '' }
)

const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增区域', saving: false })
const form = reactive({})

const rules = {
  lotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  areaName: [{ required: true, message: '请输入区域名称', trigger: 'blur' }]
}

function emptyForm() {
  return {
    id: null,
    lotId: query.lotId || '',
    areaName: '',
    areaCode: '',
    floorNo: '',
    sort: 0,
    remark: ''
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增区域'
  dialog.visible = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), row)
  dialog.mode = 'edit'
  dialog.title = '编辑区域'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await areaCreate({ ...form })
    } else {
      await areaUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除区域「${row.areaName}」吗？`, '提示', { type: 'warning' })
  await areaDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)

// ---------------------------------------------------------------- 平面图与比例尺

const planDialog = reactive({ visible: false, saving: false })
const planArea = reactive({ id: null, areaName: '' })
const planForm = reactive({
  imageUrl: '',
  planWidthPx: null,
  planHeightPx: null,
  metersPerPx: 0.05,
  entryNodeCode: '',
  exitNodeCode: ''
})

async function openPlan(row) {
  Object.assign(planArea, { id: row.id, areaName: row.areaName })
  const plan = (await indoorPlan(row.id)) || {}
  Object.assign(planForm, {
    imageUrl: plan.imageUrl || '',
    planWidthPx: plan.planWidthPx || null,
    planHeightPx: plan.planHeightPx || null,
    metersPerPx: plan.metersPerPx ?? 0.05,
    entryNodeCode: plan.entryNodeCode || '',
    exitNodeCode: plan.exitNodeCode || ''
  })
  planDialog.visible = true
}

function handlePlanUpload(file) {
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('平面图不能超过 2MB')
    return false
  }
  uploadFile(file).then((res) => {
    planForm.imageUrl = res.url
    const image = new Image()
    image.onload = () => {
      planForm.planWidthPx = image.naturalWidth
      planForm.planHeightPx = image.naturalHeight
    }
    image.src = res.url
    ElMessage.success('上传成功，已自动读取像素尺寸')
  })
  return false
}

async function submitPlan() {
  planDialog.saving = true
  try {
    await indoorPlanSave(planArea.id, { ...planForm })
    ElMessage.success('保存成功')
    planDialog.visible = false
    load()
  } finally {
    planDialog.saving = false
  }
}
</script>
