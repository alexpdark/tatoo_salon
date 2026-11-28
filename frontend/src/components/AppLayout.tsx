import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export function AppLayout() {
  const { user, logout } = useAuth()

  return (
    <div className="app-shell">
      <header className="topbar">
        <Link className="brand" to="/" aria-label="Tattoo Studio на главную">
          <img src="/logo.png" alt="Tattoo Studio" />
        </Link>
        <nav className="nav">
          <NavLink to="/services">Услуги</NavLink>
          <NavLink to="/masters">Мастера</NavLink>
          {(user?.role === 'USER' || user?.role === 'ADMIN') &&
            <NavLink to="/booking">Записаться</NavLink>}
          {(user?.role === 'USER' || user?.role === 'TATTOO_MASTER') &&
            <NavLink to="/account">Мои записи</NavLink>}
          {user?.role === 'USER' &&
            <NavLink to="/aftercare">Как ухаживать?</NavLink>}
          {user?.role === 'ADMIN' && <NavLink to="/admin">Админ-панель</NavLink>}
        </nav>
        <div className="account-actions">
          {user ? (
            <>
              <span className="user-name">{user.firstName}</span>
              <button type="button" onClick={logout}>Выйти</button>
            </>
          ) : (
            <>
              <Link className="button ghost" to="/login">Войти</Link>
              <Link className="button" to="/register">Регистрация</Link>
            </>
          )}
        </div>
      </header>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}
