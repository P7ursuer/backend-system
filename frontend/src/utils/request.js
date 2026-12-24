import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from './auth'

let unauthorizedHandler = null

/** 由 main.js 在应用初始化后注入，避免 request 与 router 循环依赖 */
export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler
}

const service = axios.create({
  baseURL: '/',
  timeout: 20000
})

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    // 过滤空查询参数，避免空字符串传给后端 Integer 字段导致类型转换失败
    if (config.params && typeof config.params === 'object') {
      const cleaned = {}
      Object.entries(config.params).forEach(([key, value]) => {
        if (value !== '' && value !== null && value !== undefined) {
          cleaned[key] = value
        }
      })
      config.params = cleaned
    }
    return config
  },
  (error) => Promise.reject(error)
)

function handleUnauthorized(message) {
  removeToken()
  if (unauthorizedHandler) {
    unauthorizedHandler()
  }
  const msg = message || '未登录或登录已过期'
  ElMessage.error(msg)
}

service.interceptors.response.use(
  (response) => {
    const body = response.data
    // 后端统一返回 Result{code,message,data}
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 200) {
        return body.data
      }
      if (body.code === 401) {
        handleUnauthorized(body.message)
        return Promise.reject(new Error(body.message || '未登录'))
      }
      // silent：轮询类请求失败时不弹全局提示，由页面自行处理
      if (!response.config.silent) {
        ElMessage.error(body.message || '请求失败')
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    const status = error.response?.status
    const data = error.response?.data
    if (status === 401) {
      handleUnauthorized(data?.message)
    } else if (error.config?.silent) {
      // 静默请求（如大屏轮询）不打扰用户
    } else if (status === 403) {
      ElMessage.error(data?.message || '没有操作权限')
    } else {
      ElMessage.error(data?.message || error.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default service
