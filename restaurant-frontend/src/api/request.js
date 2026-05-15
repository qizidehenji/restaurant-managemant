import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const getApiBaseUrl = () => {
  if (import.meta.env.VITE_API_BASE_URL) {
    return import.meta.env.VITE_API_BASE_URL
  }

  if (!import.meta.env.PROD) {
    return '/api'
  }

  const currentHost = window.location.hostname

  if (currentHost.includes('cpolar')) {
    return '/api'
  }

  return '/api'
}

const API_BASE_URL = getApiBaseUrl()

console.log('=== API 配置信息 ===')
console.log('API Base URL:', API_BASE_URL)
console.log('Environment:', import.meta.env.PROD ? 'Production' : 'Development')
console.log('Current Host:', window.location.hostname)
console.log('===================')

const service = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000
})

service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.token = userStore.token
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    console.log('请求URL:', `${config.baseURL || ''}${config.url || ''}`)
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    console.log('API响应:', response.config.url, res)

    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code === 200 || res.code === 0) {
        return res.data !== undefined ? res.data : res
      }

      ElMessage.error(res.msg || res.message || '请求失败')
      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || res.message || '请求失败'))
    }

    return res
  },
  (error) => {
    console.error('API请求错误:', error.config?.url, error.message)
    console.error('错误响应:', error.response)

    const errorMsg = error.response?.data?.msg
      || error.response?.data?.message
      || error.message
      || '网络错误'

    ElMessage.error(errorMsg)
    return Promise.reject(error)
  }
)

export default service
