import request from '@/utils/request'

// 认证API
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  getInfo: () => request.get('/auth/info')
}

// 房型管理API
export const roomTypeApi = {
  getList: () => request.get('/room-types'),
  getActive: () => request.get('/room-types/active'),
  getById: (id) => request.get(`/room-types/${id}`),
  create: (data) => request.post('/room-types', data),
  update: (id, data) => request.put(`/room-types/${id}`, data),
  delete: (id) => request.delete(`/room-types/${id}`)
}

// 客房管理API
export const roomApi = {
  getList: () => request.get('/rooms'),
  getActive: () => request.get('/rooms/active'),
  getById: (id) => request.get(`/rooms/${id}`),
  getByStatus: (status) => request.get(`/rooms/status/${status}`),
  getByRoomType: (roomTypeId) => request.get(`/rooms/room-type/${roomTypeId}`),
  getStatistics: () => request.get('/rooms/statistics'),
  create: (data) => request.post('/rooms', data),
  update: (id, data) => request.put(`/rooms/${id}`, data),
  updateStatus: (id, status) => request.patch(`/rooms/${id}/status?status=${status}`),
  delete: (id) => request.delete(`/rooms/${id}`)
}

// 客户管理API
export const customerApi = {
  getList: () => request.get('/customers'),
  getById: (id) => request.get(`/customers/${id}`),
  getByPhone: (phone) => request.get(`/customers/phone/${phone}`),
  getByIdCard: (idCard) => request.get(`/customers/idcard/${idCard}`),
  create: (data) => request.post('/customers', data),
  update: (id, data) => request.put(`/customers/${id}`, data),
  delete: (id) => request.delete(`/customers/${id}`)
}

// 订单管理API
export const bookingApi = {
  getList: () => request.get('/bookings'),
  getById: (id) => request.get(`/bookings/${id}`),
  getByStatus: (status) => request.get(`/bookings/status/${status}`),
  getByCustomer: (customerId) => request.get(`/bookings/customer/${customerId}`),
  getByRoom: (roomId) => request.get(`/bookings/room/${roomId}`),
  create: (data) => request.post('/bookings', data),
  update: (id, data) => request.put(`/bookings/${id}`, data),
  confirm: (id) => request.post(`/bookings/${id}/confirm`),
  checkIn: (id) => request.post(`/bookings/${id}/check-in`),
  checkOut: (id) => request.post(`/bookings/${id}/check-out`),
  cancel: (id) => request.post(`/bookings/${id}/cancel`),
  delete: (id) => request.delete(`/bookings/${id}`)
}

// 仪表板API
export const dashboardApi = {
  getStatistics: () => request.get('/dashboard/statistics')
}
