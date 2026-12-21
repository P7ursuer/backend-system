import request from '@/utils/request'

export const dashboardOverview = () => request.get('/api/dashboard/overview')
export const dashboardIncome = (days = 7) => request.get('/api/dashboard/income', { params: { days } })
