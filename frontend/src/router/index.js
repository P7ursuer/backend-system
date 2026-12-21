import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import Layout from '@/layout/index.vue'

// 所有页面组件，按后端菜单里的 component 字段动态匹配
const viewModules = import.meta.glob('../views/**/*.vue')

const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    name: 'Layout',
    component: Layout
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

const addedRouteNames = []

function resolveView(component) {
  if (!component) return () => import('@/views/error/404.vue')
  const key = `../views/${component}.vue`
  if (viewModules[key]) return viewModules[key]
  return () => import('@/views/error/404.vue')
}

/** 根据后端菜单树注册动态路由（只注册 C 类型且带 component 的菜单） */
export function addDynamicRoutes(menus) {
  const flat = []
  const walk = (list) => {
    ;(list || []).forEach((menu) => {
      if (menu.menuType === 'C' && menu.path && menu.component) {
        flat.push(menu)
      }
      if (menu.children?.length) walk(menu.children)
    })
  }
  walk(menus)

  flat.forEach((menu) => {
    const name = `menu-${menu.id}`
    if (router.hasRoute(name)) return
    router.addRoute('Layout', {
      path: menu.path,
      name,
      component: resolveView(menu.component),
      meta: { title: menu.menuName, icon: menu.icon, perms: menu.perms }
    })
    addedRouteNames.push(name)
  })

  if (!router.hasRoute('NotFound')) {
    router.addRoute({
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/error/404.vue')
    })
  }
}

/** 退出登录时移除动态路由，避免下次登录权限串台 */
export function resetDynamicRoutes() {
  addedRouteNames.forEach((name) => {
    if (router.hasRoute(name)) router.removeRoute(name)
  })
  addedRouteNames.length = 0
}

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (to.meta.public) {
    if (userStore.token && to.path === '/login') return { path: '/' }
    return true
  }

  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (!userStore.loaded) {
    try {
      const info = await userStore.fetchInfo()
      addDynamicRoutes(info.menus)
      return { path: to.fullPath, replace: true }
    } catch (e) {
      userStore.clear()
      resetDynamicRoutes()
      return { path: '/login' }
    }
  }

  if (to.path === '/') {
    return userStore.firstPath || '/404'
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 停车场管理后台` : '停车场管理后台'
})

export default router
