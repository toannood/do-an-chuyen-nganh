import { api } from '../../services/api'

export const kichThuocApi = {
  getAll: () => api.get('/'),
}
