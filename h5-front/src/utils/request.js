import axios from 'axios'

// 开发：Vite 把 /api 代理到 8080；生产：Nginx 把 /api 反向代理到后端
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 8000
})

request.interceptors.response.use(
  (res) => res.data,
  (err) => {
    console.error('接口请求失败：', err)
    return Promise.reject(err)
  }
)

export default request
