import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

let accessToken = null
let refreshPromise = null

export const setAccessToken = (token) => { accessToken = token }
export const getAccessToken = () => accessToken
export const clearAccessToken = () => { accessToken = null }

api.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config
    if (error.response?.status === 401 && !original._retry && !original.url?.includes('/auth/login')) {
      original._retry = true
      if (!refreshPromise) {
        refreshPromise = api.post('/auth/refresh-token').then((res) => {
          setAccessToken(res.data.accessToken)
          return res.data.accessToken
        }).catch(() => {
          clearAccessToken()
          window.location.href = '/login'
          return null
        }).finally(() => { refreshPromise = null })
      }
      const token = await refreshPromise
      if (token) {
        original.headers.Authorization = `Bearer ${token}`
        return api(original)
      }
    }
    return Promise.reject(error)
  }
)

export default api
