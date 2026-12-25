import request from '@/utils/request'

// ---------------- 计费规则 ----------------
export const feeRuleList = (params) => request.get('/api/fee-rule/list', { params })
export const feeRuleGet = (id) => request.get(`/api/fee-rule/${id}`)
export const feeRuleCreate = (data) => request.post('/api/fee-rule', data)
export const feeRuleUpdate = (data) => request.put('/api/fee-rule', data)
export const feeRuleDelete = (id) => request.delete(`/api/fee-rule/${id}`)

// ---------------- 停车订单 ----------------
export const orderList = (params) => request.get('/api/order/list', { params })
export const orderDetail = (id) => request.get(`/api/order/${id}`)
export const orderByNo = (orderNo) => request.get(`/api/order/no/${orderNo}`)
export const orderCreate = (data) => request.post('/api/order/create', data)
export const orderSupplement = (data) => request.post('/api/order/supplement', data)
export const orderExit = (id) => request.post(`/api/order/${id}/exit`)

// ---------------- 支付流水 ----------------
export const paymentList = (params) => request.get('/api/payment/list', { params })
export const paymentCallback = (data) => request.post('/api/payment/callback', data)
export const paymentConfirm = (orderNo, channel) =>
  request.post(`/api/payment/${orderNo}/confirm`, null, { params: { channel } })

// ---------------- 退款 ----------------
export const refundList = (params) => request.get('/api/refund/list', { params })
export const refundApply = (data) => request.post('/api/refund/apply', data)
export const refundApprove = (id, data) => request.put(`/api/refund/${id}/approve`, data)
