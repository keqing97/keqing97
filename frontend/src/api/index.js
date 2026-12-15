import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me')
}

export const dramaApi = {
  page: (params) => http.get('/dramas', { params }),
  detail: (id) => http.get(`/dramas/${id}`),
  create: (data) => http.post('/dramas', data),
  update: (id, data) => http.put(`/dramas/${id}`, data),
  remove: (id) => http.delete(`/dramas/${id}`),
  play: (id) => http.post(`/dramas/${id}/play`),
  favorite: (id) => http.post(`/dramas/${id}/favorite`),
  unfavorite: (id) => http.delete(`/dramas/${id}/favorite`),
  offline: (id) => http.post(`/dramas/${id}/offline`),
  resubmit: (id) => http.post(`/dramas/${id}/resubmit`),
  auditLogs: (id) => http.get(`/dramas/${id}/audit-logs`)
}

export const episodeApi = {
  list: (dramaId) => http.get(`/dramas/${dramaId}/episodes`),
  create: (dramaId, data) => http.post(`/dramas/${dramaId}/episodes`, data),
  update: (id, data) => http.put(`/episodes/${id}`, data),
  remove: (id) => http.delete(`/episodes/${id}`),
  play: (id) => http.post(`/episodes/${id}/play`)
}

export const myApi = {
  dramas: (params) => http.get('/my/dramas', { params }),
  favorites: (params) => http.get('/my/favorites', { params })
}

export const adminApi = {
  dramas: (params) => http.get('/admin/dramas', { params }),
  approve: (id, data) => http.post(`/admin/dramas/${id}/approve`, data || {}),
  reject: (id, data) => http.post(`/admin/dramas/${id}/reject`, data || {}),
  users: (params) => http.get('/admin/users', { params })
}

export const statsApi = {
  overview: () => http.get('/stats/overview'),
  category: () => http.get('/stats/category'),
  top: (limit = 10) => http.get('/stats/top', { params: { limit } }),
  trend: (days = 7) => http.get('/stats/trend', { params: { days } })
}

export const fileApi = {
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/files/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  }
}
