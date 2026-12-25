<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input v-model="query.username" placeholder="账号" clearable style="width: 160px" @keyup.enter="search" />
      <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 180px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="search">
        <el-option label="正常" :value="0" />
        <el-option label="已停用" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-perm="'export:data'" :loading="exporting" @click="handleExport">导出</el-button>
    </div>

    <div class="table-card">
      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="username" label="账号" width="150">
          <template #default="{ row }">
            {{ row.username || '—' }}
          </template>
        </el-table-column>
        <el-table-column label="手机号" width="140">
          <template #default="{ row }">
            {{ row.phone || '—' }}
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column label="登录方式" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="loginTagType(row.loginMethod)">
              {{ loginMethodText(row.loginMethod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最近登录" width="170" />
        <el-table-column prop="createTime" label="注册时间" width="170" />
        <el-table-column prop="reservationCount" label="累计预约" width="100" />
        <el-table-column label="进行中" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.activeReservationCount > 0" type="warning" size="small">
              {{ row.activeReservationCount }}
            </el-tag>
            <span v-else class="text-muted">0</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '正常' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-perm="'appUser:disable'"
              link
              :type="row.status === 0 ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 0 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { appUserList, appUserStatus } from '@/api/operation'
import { exportCsv } from '@/utils/download'

const loading = ref(false)
const exporting = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ username: '', phone: '', status: null, page: 1, pageSize: 20 })

async function handleExport() {
  exporting.value = true
  try {
    await exportCsv(
      'app-user',
      { username: query.username, phone: query.phone, status: query.status === null ? '' : query.status },
      '车主账号'
    )
  } finally {
    exporting.value = false
  }
}

function loginMethodText(method) {
  if (method === 'WECHAT') return '微信'
  if (method === 'ACCOUNT') return '账号密码'
  return '手机号'
}

function loginTagType(method) {
  if (method === 'WECHAT') return 'success'
  if (method === 'ACCOUNT') return 'primary'
  return 'info'
}

async function load() {
  loading.value = true
  try {
    const data = await appUserList({ ...query, pageNum: query.page, pageSize: query.pageSize })
    rows.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { username: '', phone: '', status: null, page: 1 })
  load()
}

async function toggleStatus(row) {
  const next = row.status === 0 ? 1 : 0
  await ElMessageBox.confirm(
    next === 1 ? '禁用后该车主将无法登录 App，确认禁用？' : '确认恢复该车主登录权限？',
    '提示',
    { type: 'warning' }
  )
  await appUserStatus(row.id, next)
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>
