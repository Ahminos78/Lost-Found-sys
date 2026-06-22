import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/authStore'

// 创建 Axios 实例
const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器 —— 自动注入 JWT Token
http.interceptors.request.use(
  config => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 —— 统一处理错误
http.interceptors.response.use(
  response => {
    const res = response.data
    // 业务成功
    if (res.code === 200) {
      return res
    }
    // 业务失败
    ElMessage.warning(res.message || '请求失败')
    return Promise.reject(new Error(res.message))
  },
  error => {
    if (error.response) {
      const status = error.response.status
      const msg = error.response.data?.message

      switch (status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          useAuthStore().signOut()
          break
        case 403:
          ElMessage.error('权限不足')
          break
        case 400:
          ElMessage.warning(msg || '请求参数错误')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        default:
          ElMessage.error('服务器异常，请稍后重试')
      }
    } else {
      ElMessage.error('网络连接失败，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default http
