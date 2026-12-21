import { defineStore } from 'pinia'
import { loginApi, infoApi, logoutApi } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    user: null,
    roles: [],
    permissions: [],
    menus: [],
    loaded: false
  }),
  getters: {
    /** 第一个可访问的菜单路径，用于登录后默认落地 */
    firstPath(state) {
      const walk = (list) => {
        for (const menu of list) {
          if (menu.menuType === 'C' && menu.path) return menu.path
          if (menu.children?.length) {
            const found = walk(menu.children)
            if (found) return found
          }
        }
        return null
      }
      return walk(state.menus)
    },
    displayName(state) {
      return state.user?.realName || state.user?.username || '管理员'
    }
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      setToken(data.token)
      this.user = { username: data.username, realName: data.realName }
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      return data
    },
    async fetchInfo() {
      const data = await infoApi()
      this.user = data.user
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      this.menus = data.menus || []
      this.loaded = true
      return data
    },
    hasPerm(perm) {
      if (!perm) return true
      if (this.roles.includes('admin')) return true
      return this.permissions.includes(perm)
    },
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 后端登出失败不影响本地清理
      }
      this.clear()
    },
    clear() {
      this.token = ''
      this.user = null
      this.roles = []
      this.permissions = []
      this.menus = []
      this.loaded = false
      removeToken()
    }
  }
})
