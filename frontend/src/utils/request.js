import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

// 创建 axios 实例
const request = axios.create({
    baseURL: '/api',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 请求拦截器
request.interceptors.request.use(
    (config) => {
        const userStore = useUserStore()
        if (userStore.token) {
            config.headers['Authorization'] = `Bearer ${userStore.token}`
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    (response) => {
        const res = response.data

        // 处理非 200 状态码
        if (res.code !== 200) {
            // 401 未授权
            if (res.code === 401) {
                ElMessageBox.confirm('登录已过期，请重新登录', '提示', {
                    confirmButtonText: '重新登录',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    const userStore = useUserStore()
                    userStore.resetState()
                    router.push('/login')
                }).catch(() => { })
                return Promise.reject(new Error(res.msg || '未授权'))
            }

            // 其他错误
            ElMessage.error(res.msg || '请求失败')
            return Promise.reject(new Error(res.msg || '请求失败'))
        }

        return res
    },
    (error) => {
        // 网络错误处理
        let message = '网络异常，请稍后重试'
        if (error.response) {
            switch (error.response.status) {
                case 400:
                    message = '请求参数错误'
                    break
                case 401:
                    message = '登录已过期'
                    const userStore = useUserStore()
                    userStore.resetState()
                    router.push('/login')
                    break
                case 403:
                    message = '没有权限访问'
                    break
                case 404:
                    message = '请求的资源不存在'
                    break
                case 500:
                    message = '服务器内部错误'
                    break
                default:
                    message = error.response.data?.msg || '请求失败'
            }
        } else if (error.code === 'ECONNABORTED') {
            message = '请求超时'
        }

        ElMessage.error(message)
        return Promise.reject(error)
    }
)

export default request
