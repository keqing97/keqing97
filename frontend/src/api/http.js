import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({ baseURL: '/api', timeout: 20000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('aidrama_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 0) return { data: body.data, message: body.message }
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return { data: body }
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常'
    ElMessage.error(message)
    if (status === 401 && !location.pathname.startsWith('/login')) {
      localStorage.removeItem('aidrama_token')
      localStorage.removeItem('aidrama_user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default http
