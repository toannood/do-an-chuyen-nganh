import { api } from '../../services/api'

export const donHangApi = {
  createOrder: (payload) => api.post('/don-hang', payload),
  getOrderById: (id) => api.get(`/don-hang/${id}`),
  getAdminOrders: (filters = new URLSearchParams()) => {
    const query = filters.toString()
    return api.get(`/don-hang/admin${query ? `?${query}` : ''}`)
  },
  approveAdminOrder: (id) => api.patch(`/don-hang/admin/${id}/duyet`),
  deleteAdminOrder: (id) => api.delete(`/don-hang/admin/${id}`),
  getOrderHistory: (maTaiKhoan, email, soDienThoai) => {
    const params = new URLSearchParams()
    if (maTaiKhoan) params.append('maTaiKhoan', maTaiKhoan)
    if (email) params.append('email', email)
    if (soDienThoai) params.append('soDienThoai', soDienThoai)
    const queryString = params.toString()
    return api.get(`/don-hang${queryString ? `?${queryString}` : ''}`)
  },
  getPaymentMethods: () => api.get('/phuong-thuc-thanh-toan'),
  getShippingMethods: () => api.get('/phuong-thuc-van-chuyen'),
  getDiscounts: () => api.get('/giam-gia'),
  getAddressRecommendations: (maTaiKhoan) => api.get(`/dia-chi/goi-y${maTaiKhoan ? `?maTaiKhoan=${maTaiKhoan}` : ''}`),
}
