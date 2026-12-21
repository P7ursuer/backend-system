import request from '@/utils/request'

// ---------------- 异常记录 ----------------
export const exceptionList = (params) => request.get('/api/exception/list', { params })
export const exceptionReport = (data) => request.post('/api/exception/report', data)
export const exceptionHandle = (id, data) => request.put(`/api/exception/${id}/handle`, data)

// ---------------- 人工开闸 ----------------
export const openGate = (params) => request.post('/api/exception/openGate', null, { params })
export const openGateRecords = (params) => request.get('/api/exception/openGate/records', { params })

// ---------------- 工单 ----------------
export const workOrderList = (params) => request.get('/api/work-order/list', { params })
export const workOrderCreate = (data) => request.post('/api/work-order', data)
export const workOrderHandle = (id, data) => request.put(`/api/work-order/${id}/handle`, data)
