import { api } from '../../services/api'

export const mauApi = {
  getAll: () => api.get('/'),
}
