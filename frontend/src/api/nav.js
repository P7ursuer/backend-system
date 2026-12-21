import request from '@/utils/request'

export const navAvailable = (lotId) => request.get(`/api/nav/available/${lotId}`)
export const navAvailableAll = () => request.get('/api/nav/available/all')
export const navFindCar = (plateNo) => request.get('/api/nav/findCar', { params: { plateNo } })
export const navRecommend = (lotId, spaceType) =>
  request.get('/api/nav/recommend', { params: { lotId, spaceType } })
