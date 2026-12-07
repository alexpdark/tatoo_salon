import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { Link } from 'react-router-dom'

type Appointment = {
  id: number
  masterName: string
  clientName?: string
  clientPhone?: string
  clientEmail?: string
  serviceName: string
  startAt: string
  endAt: string
  status: string
  price: number
}

export function AccountPage() {
  const { user } = useAuth()
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get<{ content: Appointment[] }>('/api/appointments/my')
      .then(({ data }) => setAppointments(data.content))
      .finally(() => setLoading(false))
  }, [])

  const cancel = async (id: number) => {
    await api.delete(`/api/appointments/${id}`)
    setAppointments((items) =>
      items.map((item) => item.id === id ? { ...item, status: 'CANCELLED' } : item),
    )
  }

  return (
    <section>
      <div className="section-heading">
        <span className="eyebrow">Личный кабинет</span>
        <h1>{user?.firstName} {user?.lastName}</h1>
        {user?.role === 'TATTOO_MASTER' &&
          <p>Записи, назначенные на выбранного мастера.</p>}
      </div>
      <div className="profile-strip">
        <div><span>Email</span><strong>{user?.email}</strong></div>
      </div>
      {user?.role === 'USER' && (
        <div className="account-booking-action">
          <Link className="button" to="/booking">Записаться к мастеру</Link>
        </div>
      )}
      <h2>Мои записи</h2>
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
                {user?.role === 'TATTOO_MASTER' && (
                  <div className="client-details">
                    <b>{item.clientName || 'Клиент не указан'}</b>
                    {item.clientPhone && (
                      <a href={`tel:${item.clientPhone}`}>{item.clientPhone}</a>
                    )}
                  </div>
                )}
              </div>
              <time>{new Date(item.startAt).toLocaleString('ru-RU')}</time>
              <span className={`status ${item.status.toLowerCase()}`}>{item.status}</span>
              {(item.status === 'PENDING' || item.status === 'CONFIRMED') && (
                <button type="button" className="button ghost" onClick={() => cancel(item.id)}>
                  Отменить
                </button>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
