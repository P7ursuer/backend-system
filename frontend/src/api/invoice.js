import request from '@/utils/request'

// ---------------- 发票管理（处理 App 开票申请） ----------------
export const invoiceList = (params) => request.get('/api/invoice/list', { params })
export const invoiceDetail = (id) => request.get(`/api/invoice/${id}`)
export const invoiceIssue = (id, data) => request.put(`/api/invoice/${id}/issue`, data)
export const invoiceReject = (id, data) => request.put(`/api/invoice/${id}/reject`, data)
