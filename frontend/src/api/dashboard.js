import request from '@/utils/request'

export const dashboardOverview = () => request.get('/api/dashboard/overview')
export const dashboardIncome = (days = 7) => request.get('/api/dashboard/income', { params: { days } })
/** 大屏实时快照；轮询请求静默失败，避免网络抖动时反复弹提示 */
export const dashboardScreen = (lotId, silent = false) =>
  request.get('/api/dashboard/screen', { params: { lotId }, silent })
