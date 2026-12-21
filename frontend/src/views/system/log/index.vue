<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-input
        v-model="query.operName"
        placeholder="操作人"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-input
        v-model="query.title"
        placeholder="模块标题"
        clearable
        style="width: 180px"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">操作日志</span>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="模块" width="130" />
        <el-table-column prop="businessType" label="业务类型" width="110" />
        <el-table-column prop="requestMethod" label="方式" width="80" />
        <el-table-column prop="operName" label="操作人" width="110" />
        <el-table-column prop="operUrl" label="请求地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operIp" label="IP" width="140" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.operTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-perm="'system:log:delete'" link type="danger" @click="handleDelete(row)">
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

    <el-drawer v-model="drawer.visible" title="日志详情" size="45%">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="模块">{{ drawer.row?.title }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ drawer.row?.businessType }}</el-descriptions-item>
        <el-descriptions-item label="方法">{{ drawer.row?.method }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ drawer.row?.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="请求地址">{{ drawer.row?.operUrl }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ drawer.row?.operName }}</el-descriptions-item>
        <el-descriptions-item label="IP">{{ drawer.row?.operIp }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ drawer.row?.status === 0 ? '成功' : '失败' }}
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ fmtTime(drawer.row?.operTime) }}</el-descriptions-item>
        <el-descriptions-item label="请求参数">
          <pre class="log-pre">{{ drawer.row?.operParam }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="drawer.row?.errorMsg" label="错误信息">
          <pre class="log-pre">{{ drawer.row?.errorMsg }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTable } from '@/composables/useTable'
import { logDelete, logList } from '@/api/system'
import { fmtTime } from '@/utils/format'

const { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange } = useTable(
  logList,
  { operName: '', title: '' }
)

const drawer = reactive({ visible: false, row: null })

function openDetail(row) {
  drawer.row = row
  drawer.visible = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确认删除该条日志吗？', '提示', { type: 'warning' })
  await logDelete(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.log-pre {
  max-height: 220px;
  margin: 0;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-all;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
}
</style>
