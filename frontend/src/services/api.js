import axios from 'axios'

export const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
const KEY = 'qr.auth'

export const authStore = {
  get: () => { try { return JSON.parse(localStorage.getItem(KEY)) } catch { return null } },
  set: (v) => localStorage.setItem(KEY, JSON.stringify(v)),
  clear: () => localStorage.removeItem(KEY),
}

const api = axios.create({ baseURL: API_BASE })

api.interceptors.request.use((config) => {
  const a = authStore.get()
  if (a?.accessToken && config.url?.startsWith('/api/owner')) config.headers.Authorization = `Bearer ${a.accessToken}`
  return config
})

let refreshing = null
api.interceptors.response.use(
  (r) => r,
  async (error) => {
    const original = error.config
    const a = authStore.get()
    if (error.response?.status === 401 && a?.refreshToken && !original._retry && original.url?.startsWith('/api/owner')) {
      original._retry = true
      try {
        refreshing = refreshing || axios.post(`${API_BASE}/api/auth/refresh`, { refreshToken: a.refreshToken })
        const { data } = await refreshing
        authStore.set(data)
        original.headers.Authorization = `Bearer ${data.accessToken}`
        return api(original)
      } catch {
        authStore.clear()
        window.location.assign('/login')
      } finally { refreshing = null }
    }
    return Promise.reject(error)
  },
)

export const errorMessage = (e, fallback = 'Something went wrong. Try again.') =>
  e?.response?.data?.fields ? Object.values(e.response.data.fields)[0] : e?.response?.data?.error || fallback

export default api
