<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.username"
        placeholder="账号"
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
        <span class="page-title">用户管理</span>
        <el-button v-perm="'system:user:add'" type="primary" @click="openCreate">新增用户</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" width="140" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="角色" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="name in row.roleNames || []" :key="name" size="small" class="tag-gap">
              {{ name }}
            </el-tag>
            <span v-if="!row.roleNames?.length" class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:user:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:user:edit'" link type="primary" @click="openLots(row)">车场权限</el-button>
            <el-button v-perm="'system:user:resetPwd'" link type="primary" @click="handleResetPwd(row)">
              重置密码
            </el-button>
            <el-button v-perm="'system:user:changeStatus'" link type="warning" @click="handleToggleStatus(row)">
              {{ row.status === 0 ? '停用' : '启用' }}
            </el-button>
            <el-button v-perm="'system:user:delete'" link type="danger" @click="handleDelete(row)">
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="dialog.mode === 'edit'" placeholder="登录账号" />
        </el-form-item>
        <el-form-item v-if="dialog.mode === 'create'" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="初始密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option v-for="role in roles" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="lotDialog.visible" title="车场数据权限" width="520px">
      <p class="text-muted lot-tip">
        未勾选任何车场时，账号「{{ lotDialog.username }}」可见全部车场数据；勾选后仅能查看所选车场。
      </p>
      <el-checkbox-group v-model="lotDialog.lotIds" class="lot-group">
        <el-checkbox v-for="lot in lotOptions" :key="lot.id" :value="lot.id">
          {{ lot.lotName }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="lotDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="lotDialog.saving" @click="submitLots">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import {
  roleAll,
  userChangeStatus,
  userCreate,
  userDelete,
  userGet,
  userList,
  userLotIds,
  userResetPassword,
  userSaveLots,
  userUpdate
} from '@/api/system'
import { lotAll } from '@/api/lot'
import { fmtTime } from '@/utils/format'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  userList,
  { username: '', status: '' }
)

const roles = ref([])
const formRef = ref()
const dialog = reactive({ visible: false, mode: 'create', title: '新增用户', saving: false })
const form = reactive({})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

function emptyForm() {
  return {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    status: 0,
    remark: '',
    roleIds: []
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.mode = 'create'
  dialog.title = '新增用户'
  dialog.visible = true
}

async function openEdit(row) {
  const detail = await userGet(row.id)
  Object.assign(form, emptyForm(), detail)
  dialog.mode = 'edit'
  dialog.title = '编辑用户'
  dialog.visible = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  dialog.saving = true
  try {
    if (dialog.mode === 'create') {
      await userCreate({ ...form })
    } else {
      const payload = { ...form }
      delete payload.password
      await userUpdate(payload)
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally {
    dialog.saving = false
  }
}

async function handleResetPwd(row) {
  const { value } = await ElMessageBox.prompt(`为用户「${row.username}」设置新密码`, '重置密码', {
    inputType: 'password',
    inputPattern: /^.{6,32}$/,
    inputErrorMessage: '密码长度需为 6-32 位'
  })
  await userResetPassword(row.id, value)
  ElMessage.success('密码已重置')
}

async function handleToggleStatus(row) {
  const nextStatus = row.status === 0 ? 1 : 0
  await userChangeStatus(row.id, nextStatus)
  ElMessage.success(nextStatus === 0 ? '已启用' : '已停用')
  load()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除用户「${row.username}」吗？`, '提示', { type: 'warning' })
  await userDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

const lotOptions = ref([])
const lotDialog = reactive({ visible: false, userId: null, username: '', lotIds: [], saving: false })

async function openLots(row) {
  lotDialog.userId = row.id
  lotDialog.username = row.username
  lotDialog.lotIds = ((await userLotIds(row.id)) || []).map(Number)
  lotDialog.visible = true
  if (!lotOptions.value.length) {
    lotOptions.value = (await lotAll()) || []
  }
}

async function submitLots() {
  lotDialog.saving = true
  try {
    await userSaveLots(lotDialog.userId, lotDialog.lotIds)
    ElMessage.success('车场权限已保存')
    lotDialog.visible = false
  } finally {
    lotDialog.saving = false
  }
}

onMounted(() => {
  load()
  roleAll().then((data) => {
    roles.value = data || []
  })
})
</script>

<style scoped>
.tag-gap {
  margin-right: 6px;
}

.lot-tip {
  margin-bottom: 12px;
  line-height: 1.6;
}

.lot-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
</style>
