import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 开发环境使用代理，生产环境使用 cpolar 地址
const API_BASE_URL = import.meta.env.PROD
    ? 'http://api-restaurant.cpolar.cn'  // 替换为你的后端 cpolar 地址
    : '/api'

const service = axios.create({
    baseURL: API_BASE_URL,
    timeout: 10000
})

service.interceptors.request.use(
    (config) => {
        const userStore = useUserStore()
        if (userStore.token) {
            config.headers['token'] = userStore.token
            config.headers['Authorization'] = `Bearer ${userStore.token}`
        }
        console.log('请求URL:', config.baseURL + config.url)
        return config
    },
    (error) => Promise.reject(error)
)

service.interceptors.response.use(
    (response) => {
        const res = response.data
        console.log('API响应:', response.config.url, res)

        // 如果返回的是标准格式 {code, msg, data}
        if (res && typeof res === 'object' && 'code' in res) {
            if (res.code === 200 || res.code === 0) {
                return res.data !== undefined ? res.data : res
            } else {
                ElMessage.error(res.msg || res.message || '请求失败')
                if (res.code === 401) {
                    const userStore = useUserStore()
                    userStore.logout()
                    window.location.href = '/login'
                }
                return Promise.reject(new Error(res.msg || res.message || '请求失败'))
            }
        }
        // 如果直接返回数组或对象数据
        else if (Array.isArray(res) || (res && typeof res === 'object')) {
            return res
        }
        // 如果返回字符串
        else if (typeof res === 'string') {
            return res
        }
        // 其他情况
        else {
            return res
        }
    },
    (error) => {
        console.error('API请求错误:', error.config?.url, error.message)
        console.error('错误响应:', error.response)

        let errorMsg = '网络错误'
        if (error.response?.data) {
            const resData = error.response.data
            errorMsg = resData.msg || resData.message || error.message || '请求失败'
        } else {
            errorMsg = error.message || '网络错误'
        }

        ElMessage.error(errorMsg)
        return Promise.reject(error)
    }
)

export default service
