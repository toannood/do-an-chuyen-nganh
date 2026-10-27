import { api } from '../../services/api'

export const sanPhamApi = {
  getAll: () => api.get('/'),
}
