import request from '@/utils/request'

/**
 * 导出 CSV：type 与后端 /api/export/{type} 对应，params 沿用列表页查询条件
 */
export async function exportCsv(type, params, label) {
  const blob = await request.get(`/api/export/${type}`, { params, responseType: 'blob' })
  const today = new Date().toISOString().slice(0, 10).replace(/-/g, '')
  const url = window.URL.createObjectURL(blob instanceof Blob ? blob : new Blob([blob]))
  const link = document.createElement('a')
  link.href = url
  link.download = `${label}_${today}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
