import { api } from '../../services/api'

export const gioHangApi = {
  getAll: () => api.get('/'),
}
