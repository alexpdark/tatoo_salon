import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'

export type Role = 'ADMIN' | 'USER' | 'TATTOO_MASTER'

export type User = {
  id: number
  firstName: string
  lastName: string
  email: string
  phone?: string
  role: Role
  active: boolean
}

type AuthContextType = {
  user: User | null
  token: string | null
  login: (token: string, user: User) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextType | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() =>
    localStorage.getItem('tattoo_access_token'),
  )
  const [user, setUser] = useState<User | null>(() => {
    const value = localStorage.getItem('tattoo_user')
    return value ? JSON.parse(value) : null
  })

  useEffect(() => {
    if (!token) setUser(null)
  }, [token])

  const login = (nextToken: string, nextUser: User) => {
    localStorage.setItem('tattoo_access_token', nextToken)
    localStorage.setItem('tattoo_user', JSON.stringify(nextUser))
    setToken(nextToken)
    setUser(nextUser)
  }

  const logout = () => {
    localStorage.removeItem('tattoo_access_token')
    localStorage.removeItem('tattoo_user')
    setToken(null)
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, token, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
