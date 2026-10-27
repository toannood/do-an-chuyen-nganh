import { api } from '../../services/api'

export const danhMucApi = {
  getAll: () => api.get('/'),
}
