import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export function HomePage() {
  const { user } = useAuth()
  return (
    <section className="hero-section">
      <div>
        <span className="eyebrow">Tattoo Studio Manager</span>
        <h1>Татуировка, которую хочется носить</h1>
        <p>Выберите мастера, формат работы и удобное время для записи.</p>
        <div className="hero-actions">
          <Link className="button" to="/services">Каталог услуг</Link>
          <Link className="button ghost" to="/masters">Наши мастера</Link>
          {user?.role === 'USER' ? (
            <Link className="button" to="/booking">Записаться к мастеру</Link>
          ) : !user ? (
            <Link className="button" to="/register">Записаться онлайн</Link>
          ) : null}
        </div>
      </div>
      <div className="hero-mark" aria-label="Tattoo Studio">
        <img src="/logo.png" alt="Tattoo Studio" />
      </div>
    </section>
  )
}
