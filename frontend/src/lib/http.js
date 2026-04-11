import axios from 'axios'
import { ElMessage } from 'element-plus'

export const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true,
})

http.interceptors.request.use(
  (config) => {
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

http.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || res.message || '请求失败')
      return Promise.reject(new Error(res.msg || res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.response) {
      if (error.response.status === 401) {
        ElMessage.error('请先登录')
        window.location.href = '/login'
      } else if (error.response.status === 403) {
        ElMessage.error('没有权限')
      } else if (error.response.status >= 500) {
        ElMessage.error('服务器错误，请稍后再试')
      } else {
        ElMessage.error(error.response.data?.msg || error.response.data?.message || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查网络或后端服务是否启动')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)