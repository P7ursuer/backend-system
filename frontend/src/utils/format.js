/** 后端 LocalDateTime 序列化为 ISO 字符串（2026-12-21T16:37:16），统一格式化为 2026-12-21 16:37:16 */
export function fmtTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

/** 只取日期部分 */
export function fmtDate(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 10)
}

/** 金额展示，保留两位小数 */
export function fmtMoney(value) {
  if (value === null || value === undefined || value === '') return '0.00'
  return Number(value).toFixed(2)
}

/** 百分比展示 */
export function fmtPercent(value) {
  if (value === null || value === undefined || value === '') return '0%'
  return `${(Number(value) * 100).toFixed(1)}%`
}
