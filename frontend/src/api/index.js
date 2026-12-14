import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const api = axios.create({ baseURL: '/api', timeout: 15000 })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('cm_token')
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

api.interceptors.response.use(res => {
  const data = res.data
  if (data && data.code === 1) {
    ElMessage.error(data.message || '操作失败')
    return Promise.reject(new Error(data.message))
  }
  return data
}, err => {
  if (err.response && err.response.status === 401) {
    localStorage.removeItem('cm_token')
    localStorage.removeItem('cm_user')
    router.push('/login')
    ElMessage.error('登录已过期，请重新登录')
  } else {
    ElMessage.error(err.response?.data?.message || '网络错误')
  }
  return Promise.reject(err)
})

export default api
