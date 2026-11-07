import { api } from '../../services/api'

export const donHangApi = {
  createOrder: (payload) => api.post('/don-hang', payload),
  getOrderById: (id) => api.get(`/don-hang/${id}`),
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
