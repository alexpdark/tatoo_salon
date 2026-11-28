import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'

type Appointment = {
  id: number
  clientName: string
  clientEmail: string
  clientPhone?: string
  masterName: string
  serviceName: string
  startAt: string
  status: string
  price: number
}

export function AdminPage() {
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get<{ content: Appointment[] }>('/api/appointments?size=10&sort=startAt,desc')
      .then(({ data }) => setAppointments(data.content))
      .finally(() => setLoading(false))
  }, [])

  const changeStatus = async (id: number, status: string) => {
    await api.patch(`/api/appointments/${id}/status`, { status })
    setAppointments((items) =>
      items.map((item) => item.id === id ? { ...item, status } : item),
    )
  }

  return (
    <section>
      <div className="section-heading">
        <span className="eyebrow">Администрирование</span>
        <h1>Панель управления</h1>
      </div>
      <div className="hero-actions">
        <Link className="button" to="/booking">Добавить запись клиента</Link>
        <Link className="button ghost" to="/masters">Мастера и портфолио</Link>
      </div>
      <h2>Последние записи</h2>
      {loading ? (
        <div className="state">Загрузка...</div>
      ) : !appointments.length ? (
        <div className="state">Записей пока нет</div>
      ) : (
        <div className="table-list">
          {appointments.map((item) => (
            <article className="appointment-row" key={item.id}>
              <div>
                <strong>{item.serviceName}</strong>
                <span>{item.masterName}</span>
                <div className="client-details">
                  <b>Клиент: {item.clientName}</b>
                  <span>{item.clientEmail}</span>
                  {item.clientPhone && <span>{item.clientPhone}</span>}
                </div>
              </div>
              <time>{new Date(item.startAt).toLocaleString('ru-RU')}</time>
              <span className={`status ${item.status.toLowerCase()}`}>{item.status}</span>
              {item.status === 'PENDING' && (
                <button
                  type="button"
                  className="button"
                  onClick={() => changeStatus(item.id, 'CONFIRMED')}
                >
                  Подтвердить
                </button>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
