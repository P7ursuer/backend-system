import request from '@/utils/request'

export const deviceList = (params) => request.get('/api/device/list', { params })
export const deviceGet = (id) => request.get(`/api/device/${id}`)
export const deviceCreate = (data) => request.post('/api/device', data)
export const deviceUpdate = (data) => request.put('/api/device', data)
export const deviceDelete = (id) => request.delete(`/api/device/${id}`)
export const deviceHeartbeat = (id, status) =>
  request.post(`/api/device/${id}/heartbeat`, null, { params: { status } })
export const deviceUpdateStatus = (id, status) =>
  request.put(`/api/device/${id}/status`, null, { params: { status } })
export const deviceOpenGate = (id, params) => request.post(`/api/device/${id}/openGate`, null, { params })

export const alarmList = (params) => request.get('/api/device/alarm/list', { params })
export const alarmCreate = (data) => request.post('/api/device/alarm', data)
export const alarmProcess = (id, processResult) =>
  request.put(`/api/device/alarm/${id}/process`, { processResult })
