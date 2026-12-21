import { reactive } from 'vue'
import { getDictData } from '@/api/system'

const cache = new Map()
const pending = new Map()

/** 加载字典并缓存，重复调用不会重复请求 */
export function loadDict(type) {
  if (!type) return Promise.resolve({})
  if (cache.has(type)) return Promise.resolve(cache.get(type))
  if (pending.has(type)) return pending.get(type)

  const task = getDictData(type)
    .then((list) => {
      const map = {}
      ;(list || []).forEach((item) => {
        map[item.dictValue] = item.dictLabel
      })
      cache.set(type, map)
      pending.delete(type)
      return map
    })
    .catch(() => {
      pending.delete(type)
      return {}
    })

  pending.set(type, task)
  return task
}

/**
 * 用法：const { label } = useDict('space_status')
 * 模板中：{{ label('space_status', row.status) }}
 */
export function useDict(...types) {
  const dicts = reactive({})
  types.forEach((type) => {
    dicts[type] = cache.get(type) || {}
    loadDict(type).then((map) => {
      dicts[type] = map
    })
  })

  function label(type, value) {
    if (value === null || value === undefined || value === '') return '-'
    return dicts[type]?.[value] ?? value
  }

  /** 转成 el-select 可用的 options */
  function options(type) {
    return Object.entries(dicts[type] || {}).map(([value, text]) => ({ value, label: text }))
  }

  return { dicts, label, options }
}
