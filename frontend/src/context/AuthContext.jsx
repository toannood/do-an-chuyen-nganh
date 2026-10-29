import { createContext, useContext, useMemo, useState } from 'react'

const AuthContext = createContext(null)
const STORAGE_KEY = 'torano-auth'

function readStoredAuth() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    return stored ? JSON.parse(stored) : { user: null, token: null }
  } catch {
    return { user: null, token: null }
  }
}

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(readStoredAuth)

  const value = useMemo(() => ({
    user: auth.user,
    token: auth.token,
    // Backend auth response hiện trả user nhưng chưa phát hành token.
    isAuthenticated: Boolean(auth.user),
    login(user, token) {
      const nextAuth = { user, token }
      localStorage.setItem(STORAGE_KEY, JSON.stringify(nextAuth))
      setAuth(nextAuth)
    },
    logout() {
      localStorage.removeItem(STORAGE_KEY)
      setAuth({ user: null, token: null })
    },
  }), [auth])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth phải được dùng bên trong AuthProvider')
  return context
}
