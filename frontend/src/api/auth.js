import request from '@/utils/request'

export const loginApi = (data) => request.post('/api/auth/login', data)
export const infoApi = () => request.get('/api/auth/info')
export const logoutApi = () => request.post('/api/auth/logout')
