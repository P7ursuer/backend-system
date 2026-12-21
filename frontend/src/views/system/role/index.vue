<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.roleName"
        placeholder="角色名称"
        clearable
        style="width: 200px"
        @keyup.enter="search"
      />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option label="正常" :value="0" />
        <el-option label="停用" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">角色管理</span>
        <el-button v-perm="'system:role:add'" type="primary" @click="openCreate">新增角色</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="roleName" label="角色名称" width="160" />
        <el-table-column prop="roleKey" label="角色标识" width="140" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="数据范围" width="120">
          <template #default="{ row }">{{ dataScopeText(row.dataScope) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:role:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:role:edit'" link type="primary" @click="openAssign(row)">
              分配权限
            </el-button>
            <el-button v-perm="'system:role:delete'" link type="danger" @click="handleDelete(row)">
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="如：运营管理员" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="如：operator" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="数据范围">
          <el-select v-model="form.dataScope" style="width: 100%">
            <el-option label="全部数据" :value="1" />
            <el-option label="本停车场" :value="2" />
            <el-option label="仅本人" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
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

    <el-dialog v-model="assignDialog.visible" title="分配菜单权限" width="480px" destroy-on-close>
      <div class="assign-tip">
        角色：<b>{{ assignDialog.roleName }}</b>
      </div>
      <el-tree
        ref="treeRef"
        :data="menuOptions"
        :props="{ label: 'menuName', children: 'children' }"
        node-key="id"
        show-checkbox
        default-expand-all
        check-strictly
        class="assign-tree"
      />
      <template #footer>
        <el-button @click="assignDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="assignDialog.saving" @click="submitAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import {
  menuTree,
  roleAssignMenus,
  roleCreate,
  roleDelete,
  roleGet,
  roleList,
  roleUpdate
} from '@/api/system'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  roleList,
  { roleName: '', status: '' }
)

const formRef = ref()
const treeRef = ref()
const menuOptions = ref([])
const dialog = reactive({ visible: false, mode: 'create', title: '新增角色', saving: false })
const assignDialog = reactive({ visible: false, roleId: null, roleName: '', saving: false })
const form = reactive({})

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

function dataScopeText(scope) {
  return { 1: '全部数据', 2: '本停车场', 3: '仅本人' }[scope] || '-'
}

function emptyForm() {
  return { id: null, roleName: '', roleKey: '', sort: 0, status: 0, dataScope: 1, remark: '' }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增角色'
  dialog.visible = true
}

async function openEdit(row) {
  const detail = await roleGet(row.id)
  Object.assign(form, emptyForm(), detail)
  dialog.mode = 'edit'
  dialog.title = '编辑角色'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await roleCreate({ ...form })
    } else {
      await roleUpdate({ ...form })
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function openAssign(row) {
  const detail = await roleGet(row.id)
  assignDialog.roleId = row.id
  assignDialog.roleName = row.roleName
  assignDialog.visible = true
  await nextTick()
  treeRef.value?.setCheckedKeys(detail.menuIds || [])
}

async function submitAssign() {
  assignDialog.saving = true
  try {
    const checked = treeRef.value.getCheckedKeys()
    const halfChecked = treeRef.value.getHalfCheckedKeys()
    await roleAssignMenus(assignDialog.roleId, [...checked, ...halfChecked])
    ElMessage.success('权限已保存，重新登录后生效')
    assignDialog.visible = false
  } finally {
    assignDialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除角色「${row.roleName}」吗？`, '提示', { type: 'warning' })
  await roleDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  load()
  menuTree().then((data) => {
    menuOptions.value = data || []
  })
})
</script>

<style scoped>
.assign-tip {
  margin-bottom: 10px;
  color: #606266;
}

.assign-tree {
  max-height: 420px;
  overflow-y: auto;
  padding: 8px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}
</style>
