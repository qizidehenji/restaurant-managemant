import axios from 'axios'
import { ElMessage } from 'element-plus'

const getApiBaseUrl = () => {
    if (import.meta.env.VITE_API_BASE_URL) {
        return import.meta.env.VITE_API_BASE_URL
    }

    if (!import.meta.env.PROD) {
        return '/api'
    }

    return '/api'
}

const service = axios.create({
    baseURL: getApiBaseUrl(),
    timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.error('请求错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
service.interceptors.response.use(
    response => {
        // 如果后端返回的是纯文本,直接返回(不判断code)
        if (typeof response.data === 'string') {
            return response.data
        }

        // 如果后端返回的是标准格式 {code, message, data}
        const res = response.data
        if (res.code !== undefined && res.code !== 200 && res.code !== 0) {
            ElMessage.error(res.message || '请求失败')
            return Promise.reject(new Error(res.message || '请求失败'))
        }
        return res.data || res
    },
    error => {
        console.error('API请求错误:', error.config?.url, error.message)

        // 如果有响应数据,尝试提取错误信息
        if (error.response?.data) {
            const errorMsg = typeof error.response.data === 'string'
                ? error.response.data
                : error.response.data.message || '请求失败'

            // 只在真正失败时才显示错误提示
            if (error.response.status !== 200) {
                ElMessage.error(errorMsg)
            }
        } else {
            ElMessage.error(error.message || '网络错误')
        }

        return Promise.reject(error)
    }
)

export default service
