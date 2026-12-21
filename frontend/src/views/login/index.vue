<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="login-brand">
        <el-icon :size="42"><MapLocation /></el-icon>
        <h1>停车场管理后台</h1>
        <p>智慧停车 · 运营管理平台</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-button" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <p class="login-tip">默认账号：admin / admin123</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { addDynamicRoutes } from '@/router'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    const info = await userStore.fetchInfo()
    addDynamicRoutes(info.menus)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    router.replace(redirect ? String(redirect) : userStore.firstPath || '/')
  } catch (e) {
    // 错误提示已由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: linear-gradient(135deg, #1f2d3d 0%, #2c5364 55%, #203a43 100%);
}

.login-panel {
  width: 380px;
  padding: 36px 32px 24px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.25);
}

.login-brand {
  margin-bottom: 26px;
  text-align: center;
  color: #1f2d3d;
}

.login-brand h1 {
  margin: 12px 0 6px;
  font-size: 21px;
  font-weight: 600;
}

.login-brand p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.login-button {
  width: 100%;
}

.login-tip {
  margin: 8px 0 0;
  font-size: 12px;
  text-align: center;
  color: #a8abb2;
}
</style>
