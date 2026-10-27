import { api } from '../../services/api'

export const donHangApi = {
  getAll: () => api.get('/'),
}
