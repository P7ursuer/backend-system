import { useUserStore } from '@/store/user'

/**
 * 按钮级权限指令
 * 用法：<el-button v-perm="'system:user:add'">新增</el-button>
 */
export default {
  mounted(el, binding) {
    const userStore = useUserStore()
    if (binding.value && !userStore.hasPerm(binding.value)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
