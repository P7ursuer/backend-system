import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import './styles/index.css'

import App from './App.vue'
import router, { resetDynamicRoutes } from './router'
import { useUserStore } from './store/user'
import permission from './directives/permission'
import { setUnauthorizedHandler } from './utils/request'

const app = createApp(App)
const pinia = createPinia()

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.directive('perm', permission)

// token 失效时统一清理并跳登录页
setUnauthorizedHandler(() => {
  const userStore = useUserStore()
  userStore.clear()
  resetDynamicRoutes()
  if (router.currentRoute.value.path !== '/login') {
    router.replace('/login')
  }
})

app.mount('#app')
