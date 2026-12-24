import request from '@/utils/request'

// ---------------- 楼层平面图 ----------------
export const indoorPlan = (areaId) => request.get(`/api/indoor/areas/${areaId}/plan`)
export const indoorPlanSave = (areaId, data) => request.put(`/api/indoor/areas/${areaId}/plan`, data)

// ---------------- 路网 ----------------
export const indoorGraph = (areaId) => request.get(`/api/indoor/areas/${areaId}/graph`)
export const indoorGraphSave = (areaId, data) => request.put(`/api/indoor/areas/${areaId}/graph`, data)
export const indoorValidate = (areaId) => request.get(`/api/indoor/areas/${areaId}/validate`)
export const indoorPublish = (areaId) => request.post(`/api/indoor/areas/${areaId}/publish`)
export const indoorImport = (areaId, data) => request.post(`/api/indoor/areas/${areaId}/graph/import`, data)
export const indoorAuto = (areaId) => request.post(`/api/indoor/areas/${areaId}/graph/auto`)

// ---------------- 文件上传 ----------------
export const uploadFile = (file) => {
  const data = new FormData()
  data.append('file', file)
  return request.post('/api/file/upload', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ---------------- 信标 ----------------
export const beaconList = (params) => request.get('/api/beacon/list', { params })
export const beaconByArea = (areaId) => request.get(`/api/beacon/area/${areaId}`)
export const beaconCreate = (data) => request.post('/api/beacon', data)
export const beaconUpdate = (data) => request.put('/api/beacon', data)
export const beaconDelete = (id) => request.delete(`/api/beacon/${id}`)
export const beaconImport = (data) => request.post('/api/beacon/import', data)
