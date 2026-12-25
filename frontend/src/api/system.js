import request from '@/utils/request'

// ---------------- 用户 ----------------
export const userList = (params) => request.get('/api/system/user/list', { params })
export const userGet = (id) => request.get(`/api/system/user/${id}`)
export const userCreate = (data) => request.post('/api/system/user', data)
export const userUpdate = (data) => request.put('/api/system/user', data)
export const userDelete = (id) => request.delete(`/api/system/user/${id}`)
export const userResetPassword = (id, password) =>
  request.put(`/api/system/user/${id}/password`, null, { params: { password } })
export const userChangeStatus = (id, status) =>
  request.put(`/api/system/user/${id}/status`, null, { params: { status } })
export const userLotIds = (id) => request.get(`/api/system/user/${id}/lots`)
export const userSaveLots = (id, lotIds) => request.put(`/api/system/user/${id}/lots`, lotIds)

// ---------------- 角色 ----------------
export const roleList = (params) => request.get('/api/system/role/list', { params })
export const roleAll = () => request.get('/api/system/role/all')
export const roleGet = (id) => request.get(`/api/system/role/${id}`)
export const roleCreate = (data) => request.post('/api/system/role', data)
export const roleUpdate = (data) => request.put('/api/system/role', data)
export const roleDelete = (id) => request.delete(`/api/system/role/${id}`)
export const roleAssignMenus = (id, menuIds) => request.put(`/api/system/role/${id}/menus`, menuIds)

// ---------------- 菜单 ----------------
export const menuTree = () => request.get('/api/system/menu/tree')
export const menuGet = (id) => request.get(`/api/system/menu/${id}`)
export const menuCreate = (data) => request.post('/api/system/menu', data)
export const menuUpdate = (data) => request.put('/api/system/menu', data)
export const menuDelete = (id) => request.delete(`/api/system/menu/${id}`)

// ---------------- 字典 ----------------
export const dictTypeList = (params) => request.get('/api/system/dict/type/list', { params })
export const dictTypeCreate = (data) => request.post('/api/system/dict/type', data)
export const dictTypeUpdate = (data) => request.put('/api/system/dict/type', data)
export const dictTypeDelete = (id) => request.delete(`/api/system/dict/type/${id}`)

export const dictDataList = (params) => request.get('/api/system/dict/data/list', { params })
export const getDictData = (dictType) => request.get(`/api/system/dict/data/type/${dictType}`)
export const dictDataCreate = (data) => request.post('/api/system/dict/data', data)
export const dictDataUpdate = (data) => request.put('/api/system/dict/data', data)
export const dictDataDelete = (id) => request.delete(`/api/system/dict/data/${id}`)

// ---------------- 参数配置 ----------------
export const configList = (params) => request.get('/api/system/config/list', { params })
export const configGetValue = (key) => request.get(`/api/system/config/key/${key}`)
export const configCreate = (data) => request.post('/api/system/config', data)
export const configUpdate = (data) => request.put('/api/system/config', data)
export const configDelete = (id) => request.delete(`/api/system/config/${id}`)

// ---------------- 操作日志 ----------------
export const logList = (params) => request.get('/api/system/log/list', { params })
export const logDelete = (id) => request.delete(`/api/system/log/${id}`)
