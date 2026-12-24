import request from '@/utils/request'

// ---------------- 车主账号 ----------------
export const appUserList = (params) => request.get('/api/app-user/list', { params })
export const appUserStatus = (id, status) =>
  request.put(`/api/app-user/${id}/status`, null, { params: { status } })

// ---------------- 车位预约 ----------------
export const reservationList = (params) => request.get('/api/reservation/list', { params })
export const reservationCancel = (id) => request.post(`/api/reservation/${id}/cancel`)
