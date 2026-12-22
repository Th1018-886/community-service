import axios from 'axios'

// 开发环境：/api 由 Vite 代理到 8080；
// 生产环境：/api 由 Nginx 反向代理到后端，不需要改代码，也不会出现 localhost 问题。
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
