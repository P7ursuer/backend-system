<template>
  <div class="page-container">
    <div class="table-card">
      <div class="table-toolbar">
        <div>
          <span class="page-title">菜单管理</span>
          <span class="text-muted" style="margin-left: 12px">目录 M / 菜单 C / 按钮 F</span>
        </div>
        <div>
          <el-button @click="load">刷新</el-button>
          <el-button v-perm="'system:menu:add'" type="primary" @click="openCreate(0)">新增菜单</el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        border
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="menuTypeTag(row.menuType)" size="small">{{ menuTypeText(row.menuType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" />
        <el-table-column prop="component" label="组件路径" min-width="180" />
        <el-table-column prop="perms" label="权限标识" min-width="160" />
        <el-table-column prop="icon" label="图标" width="110" />
        <el-table-column prop="sort" label="排序" width="70" />
        <el-table-column label="显示" width="80">
          <template #default="{ row }">
            <el-tag :type="row.visible === 0 ? 'success' : 'info'" size="small">
              {{ row.visible === 0 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:menu:add'" link type="primary" @click="openCreate(row.id)">
              新增子项
            </el-button>
            <el-button v-perm="'system:menu:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:menu:delete'" link type="danger" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'menuName', children: 'children', value: 'id' }"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="显示名称" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="路由路径">
          <el-input v-model="form.path" placeholder="如 /system/user" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'C'" label="组件路径">
          <el-input v-model="form.component" placeholder="如 system/user/index（对应 src/views 下的文件）" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="如 system:user:add" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="图标">
          <el-input v-model="form.icon" placeholder="如 user、setting" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="显示">
          <el-radio-group v-model="form.visible">
            <el-radio :value="0">显示</el-radio>
            <el-radio :value="1">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { menuCreate, menuDelete, menuGet, menuTree, menuUpdate } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增菜单', saving: false })
const form = reactive({})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

const parentOptions = computed(() => [
  { id: 0, menuName: '顶级菜单', children: tableData.value }
])

function menuTypeText(type) {
  return { M: '目录', C: '菜单', F: '按钮' }[type] || type
}

function menuTypeTag(type) {
  return { M: 'warning', C: 'primary', F: 'info' }[type] || 'info'
}

async function load() {
  loading.value = true
  try {
    tableData.value = (await menuTree()) || []
  } finally {
    loading.value = false
  }
}

function emptyForm() {
  return {
    id: null,
    parentId: 0,
    menuName: '',
    menuType: 'C',
    path: '',
    component: '',
    perms: '',
    icon: '',
    sort: 0,
    visible: 0,
    status: 0
  }
}

function openCreate(parentId) {
  Object.assign(form, emptyForm(), { parentId })
  dialog.mode = 'create'
  dialog.title = '新增菜单'
  dialog.visible = true
}

async function openEdit(row) {
  const detail = await menuGet(row.id)
  Object.assign(form, emptyForm(), detail)
  dialog.mode = 'edit'
  dialog.title = '编辑菜单'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await menuCreate({ ...form })
    } else {
      await menuUpdate({ ...form })
    }
    ElMessage.success('保存成功，刷新页面后菜单生效')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除菜单「${row.menuName}」吗？子菜单会一并失效。`, '提示', {
    type: 'warning'
  })
  await menuDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
