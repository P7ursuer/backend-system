import request from '@/utils/request'

// ---------------- 车辆档案 ----------------
export const vehicleList = (params) => request.get('/api/vehicle/list', { params })
export const vehicleGet = (id) => request.get(`/api/vehicle/${id}`)
export const vehicleCreate = (data) => request.post('/api/vehicle', data)
export const vehicleUpdate = (data) => request.put('/api/vehicle', data)
export const vehicleDelete = (id) => request.delete(`/api/vehicle/${id}`)

// ---------------- 黑白名单 ----------------
export const vehicleListQuery = (params) => request.get('/api/vehicle-list/list', { params })
export const vehicleListCreate = (data) => request.post('/api/vehicle-list', data)
export const vehicleListUpdate = (data) => request.put('/api/vehicle-list', data)
export const vehicleListDelete = (id) => request.delete(`/api/vehicle-list/${id}`)

// ---------------- 月租卡 ----------------
export const monthlyCardList = (params) => request.get('/api/monthly-card/list', { params })
export const monthlyCardGet = (id) => request.get(`/api/monthly-card/${id}`)
export const monthlyCardCreate = (data) => request.post('/api/monthly-card', data)
export const monthlyCardUpdate = (data) => request.put('/api/monthly-card', data)
export const monthlyCardDelete = (id) => request.delete(`/api/monthly-card/${id}`)

// ---------------- 进出记录 ----------------
export const accessRecordList = (params) => request.get('/api/access-record/list', { params })
export const accessRecordCorrect = (id, plateNo) =>
  request.put(`/api/access-record/${id}/correct`, null, { params: { plateNo } })
