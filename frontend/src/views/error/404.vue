<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在，或当前账号没有该页面权限</p>
    <el-button type="primary" @click="$router.replace('/')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 70vh;
  color: #606266;
}

.not-found h1 {
  margin: 0;
  font-size: 72px;
  color: #c0c4cc;
}
</style>
