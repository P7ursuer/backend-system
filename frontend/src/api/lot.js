import request from '@/utils/request'

// ---------------- 停车场 ----------------
export const lotList = (params) => request.get('/api/lot/list', { params })
export const lotAll = () => request.get('/api/lot/all')
export const lotGet = (id) => request.get(`/api/lot/${id}`)
export const lotCreate = (data) => request.post('/api/lot', data)
export const lotUpdate = (data) => request.put('/api/lot', data)
export const lotDelete = (id) => request.delete(`/api/lot/${id}`)
export const lotAppProfile = (id) => request.get(`/api/lot/${id}/app-profile`)
export const lotAppProfileSave = (id, data) => request.put(`/api/lot/${id}/app-profile`, data)

// ---------------- 区域 ----------------
export const areaList = (params) => request.get('/api/area/list', { params })
export const areaByLot = (lotId) => request.get(`/api/area/lot/${lotId}`)
export const areaCreate = (data) => request.post('/api/area', data)
export const areaUpdate = (data) => request.put('/api/area', data)
export const areaDelete = (id) => request.delete(`/api/area/${id}`)

// ---------------- 车位 ----------------
export const spaceList = (params) => request.get('/api/space/list', { params })
export const spaceGet = (id) => request.get(`/api/space/${id}`)
export const spaceCreate = (data) => request.post('/api/space', data)
export const spaceBatchCreate = (data) => request.post('/api/space/batch', data)
export const spaceUpdate = (data) => request.put('/api/space', data)
export const spaceDelete = (id) => request.delete(`/api/space/${id}`)
export const spaceUpdateStatus = (id, status) =>
  request.put(`/api/space/${id}/status`, null, { params: { status } })
export const spaceStats = (lotId) => request.get('/api/space/stats', { params: { lotId } })
