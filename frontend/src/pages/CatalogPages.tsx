import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

type Service = {
  id: number
  name: string
  description?: string
  price: number
  durationMinutes: number
  imageUrl?: string
}

type Master = {
  id: number
  firstName: string
  lastName: string
  description?: string
  specialization?: string
  experienceYears?: number
  photoUrl?: string
  phone?: string
  email?: string
}

type Review = {
  id: number
  clientName: string
  rating: number
  comment: string
  workImageUrl?: string
}

type PortfolioItem = {
  id: number
  imageUrl: string
  title?: string
  description?: string
}

export function ServicesPage() {
  const { user } = useAuth()
  const [items, setItems] = useState<Service[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get<{ content: Service[] }>('/api/services')
      .then(({ data }) => setItems(data.content))
      .catch(() => setError('Не удалось загрузить услуги'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="state">Загрузка...</div>
  if (error) return <div className="alert error">{error}</div>
  if (!items.length) return <div className="state">Услуги пока не добавлены</div>

  return (
    <section>
      <div className="section-heading">
        <span className="eyebrow">Каталог</span>
        <h1>Услуги студии</h1>
        {user?.role === 'USER' && (
          <Link className="button" to="/booking">Записаться на услугу</Link>
        )}
      </div>
      <div className="card-grid">
        {items.map((item) => (
          <article className="card" key={item.id}>
            <span className="card-kicker">{item.durationMinutes} мин</span>
            <h2>{item.name}</h2>
            <p>{item.description || 'Описание появится позже'}</p>
            <strong>{Number(item.price).toLocaleString('ru-RU')} Br</strong>
          </article>
        ))}
      </div>
    </section>
  )
}

export function MastersPage() {
  const [items, setItems] = useState<Master[]>([])
  const [reviews, setReviews] = useState<Record<number, Review[]>>({})
  const [portfolio, setPortfolio] = useState<Record<number, PortfolioItem[]>>({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get<{ content: Master[] }>('/api/masters')
      .then(async ({ data }) => {
        setItems(data.content)
        const reviewsEntries = await Promise.all(
          data.content.map(async (master) => {
            const result = await api.get<Review[]>(`/api/masters/${master.id}/reviews`)
            return [master.id, result.data] as const
          }),
        )
        setReviews(Object.fromEntries(reviewsEntries))

        const portfolioEntries = await Promise.all(
          data.content.map(async (master) => {
            const result = await api.get<PortfolioItem[]>(
              `/api/masters/${master.id}/portfolio`,
            )
            return [master.id, result.data] as const
          }),
        )
        setPortfolio(Object.fromEntries(portfolioEntries))
      })
      .catch(() => setError('Не удалось загрузить мастеров'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="state">Загрузка...</div>
  if (error) return <div className="alert error">{error}</div>
  if (!items.length) return <div className="state">Мастера пока не добавлены</div>

  return (
    <section>
      <div className="section-heading">
        <span className="eyebrow">Команда</span>
        <h1>Тату-мастера</h1>
      </div>
      <div className="card-grid">
        {items.map((item) => (
          <article className="card master-card" key={item.id}>
            {item.photoUrl ? (
              <img
                className="master-photo"
                src={item.photoUrl}
                alt={`${item.firstName} ${item.lastName}`}
              />
            ) : (
              <div className="avatar">{item.firstName[0]}{item.lastName[0]}</div>
            )}
            <h2>{item.firstName} {item.lastName}</h2>
            <span>{item.specialization || 'Индивидуальные проекты'}</span>
            {item.experienceYears !== undefined && (
              <p>Опыт: {item.experienceYears} лет</p>
            )}
            {item.description && <p className="master-description">{item.description}</p>}
            {(item.phone || item.email) && (
              <div className="master-contacts">
                {item.phone && <a href={`tel:${item.phone}`}>{item.phone}</a>}
                {item.email && <a href={`mailto:${item.email}`}>{item.email}</a>}
              </div>
            )}
            {portfolio[item.id]?.length > 0 && (
              <div className="work-preview">
                {portfolio[item.id].slice(0, 2).map((work) => (
                  <figure key={work.id}>
                    <img src={work.imageUrl} alt={work.title || 'Готовая работа'} />
                    {work.title && <figcaption>{work.title}</figcaption>}
                  </figure>
                ))}
              </div>
            )}
            {reviews[item.id]?.length > 0 && (
              <div className="review-list">
                {reviews[item.id].slice(0, 2).map((review) => (
                  <blockquote key={review.id}>
                    <span>{'★'.repeat(review.rating)}</span>
                    <p>{review.comment}</p>
                    <footer>{review.clientName}</footer>
                  </blockquote>
                ))}
              </div>
            )}
          </article>
        ))}
      </div>
    </section>
  )
}
