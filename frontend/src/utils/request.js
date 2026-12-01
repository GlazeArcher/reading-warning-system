import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { getToken, clearAuth } from './auth'

const request = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 5000
})

request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    if (response.config?.responseType === 'blob' || response.config?.responseType === 'arraybuffer') {
      return response.data
    }

    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  async (error) => {
    const status = error?.response?.status
    let errorMessage = error?.response?.data?.message || error.message || '网络异常'

    if (error?.config?.responseType === 'blob' && error?.response?.data instanceof Blob) {
      const blob = error.response.data
      if (blob.type && blob.type.includes('application/json')) {
        try {
          const text = await blob.text()
          const json = JSON.parse(text)
          errorMessage = json?.message || errorMessage
        } catch {
          errorMessage = error.message || errorMessage
        }
      }
    }

    if (status === 401) {
      clearAuth()
      ElMessage.error('登录已失效，请重新登录')
      router.push('/login')
    } else if (status === 403) {
      ElMessage.error('无权限访问')
    } else {
      ElMessage.error(errorMessage)
    }

    return Promise.reject(error)
  }
)

export default request
