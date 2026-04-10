import request from './request'

export const authApi = {
  login: data => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  getInfo: () => request.get('/auth/info')
}

export const dashboardApi = {
  getStats: () => request.get('/dashboard/stats')
}

export const productApi = {
  list: params => request.get('/product/list', { params }),
  all: () => request.get('/product/all'),
  add: data => request.post('/product', data),
  update: data => request.put('/product', data),
  delete: id => request.delete(`/product/${id}`)
}

export const stockInApi = {
  list: params => request.get('/stock-in/list', { params }),
  add: data => request.post('/stock-in', data)
}

export const stockOutApi = {
  list: params => request.get('/stock-out/list', { params }),
  add: data => request.post('/stock-out', data)
}

export const inventoryApi = {
  list: params => request.get('/inventory/list', { params }),
  warning: () => request.get('/inventory/warning')
}

export const userApi = {
  list: params => request.get('/user/list', { params }),
  add: data => request.post('/user', data),
  update: data => request.put('/user', data),
  delete: id => request.delete(`/user/${id}`)
}

export const logApi = {
  list: params => request.get('/log/list', { params })
}
