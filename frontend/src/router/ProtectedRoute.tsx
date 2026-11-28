import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth, type Role } from '../auth/AuthContext'

export function ProtectedRoute({ roles }: { roles?: Role[] }) {
  const { user, token } = useAuth()
  const location = useLocation()

  if (!token || !user) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/" replace />
  }
  return <Outlet />
}
