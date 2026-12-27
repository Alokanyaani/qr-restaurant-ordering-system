import { createContext, useCallback, useContext, useMemo, useState } from 'react'
import axios from 'axios'
import api, { API_BASE, authStore } from '../services/api.js'

const AuthContext = createContext(null)
export const useAuth = () => useContext(AuthContext)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => authStore.get())

  const save = useCallback((data) => { authStore.set(data); setAuth(data); return data }, [])
  const login = useCallback(async (body) => save((await api.post('/api/auth/login', body)).data), [save])
  const register = useCallback(async (body) => save((await api.post('/api/auth/register', body)).data), [save])
  const logout = useCallback(async () => {
    const a = authStore.get()
    try { if (a?.refreshToken) await axios.post(`${API_BASE}/api/auth/logout`, { refreshToken: a.refreshToken }) } catch { /* ignore */ }
    authStore.clear(); setAuth(null)
  }, [])

  const value = useMemo(() => ({ auth, user: auth?.user, restaurant: auth?.restaurant, login, register, logout }),
    [auth, login, register, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
