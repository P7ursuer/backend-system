import { reactive, ref } from 'vue'

/**
 * 列表页通用分页逻辑
 * @param {Function} fetcher 接收 query 返回 { total, list }
 * @param {Object} defaultQuery 除分页外的默认查询条件
 */
export function useTable(fetcher, defaultQuery = {}) {
  const list = ref([])
  const total = ref(0)
  const loading = ref(false)
  const query = reactive({ pageNum: 1, pageSize: 10, ...defaultQuery })

  async function load() {
    loading.value = true
    try {
      const res = await fetcher({ ...query })
      list.value = res?.list || []
      total.value = Number(res?.total || 0)
    } finally {
      loading.value = false
    }
  }

  function search() {
    query.pageNum = 1
    load()
  }

  function reset() {
    Object.keys(query).forEach((key) => {
      if (key === 'pageNum' || key === 'pageSize') return
      query[key] = defaultQuery[key] ?? ''
    })
    search()
  }

  function handleSizeChange(size) {
    query.pageSize = size
    load()
  }

  function handleCurrentChange(page) {
    query.pageNum = page
    load()
  }

  return { list, total, loading, query, load, search, reset, handleSizeChange, handleCurrentChange }
}
