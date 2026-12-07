import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

type Master = {
  id: number
  firstName: string
  lastName: string
  specialization?: string
  experienceYears?: number
  photoUrl?: string
}

type Service = {
  id: number
  name: string
  description?: string
  price: number
  durationMinutes: number
}

type Client = {
  id: number
  firstName: string
  lastName: string
  role: 'ADMIN' | 'USER' | 'TATTOO_MASTER'
}

type Slot = {
  startAt: string
  endAt: string
}

export function BookingPage() {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [masters, setMasters] = useState<Master[]>([])
  const [services, setServices] = useState<Service[]>([])
  const [clients, setClients] = useState<Client[]>([])
  const [step, setStep] = useState(1)
  const [masterId, setMasterId] = useState('')
  const [serviceId, setServiceId] = useState('')
  const [clientId, setClientId] = useState('')
  const [date, setDate] = useState('')
  const [slots, setSlots] = useState<Slot[]>([])
  const [slotStart, setSlotStart] = useState('')
  const [comment, setComment] = useState('')
  const [addSketch, setAddSketch] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    const requests: Promise<any>[] = [
      api.get<{ content: Master[] }>('/api/masters'),
      api.get<{ content: Service[] }>('/api/services'),
    ]
    if (user?.role === 'ADMIN') {
      requests.push(api.get<{ content: Client[] }>('/api/users?size=100'))
    }
    Promise.all(requests).then((results) => {
      const masterResult = results[0] as { data: { content: Master[] } }
      const serviceResult = results[1] as { data: { content: Service[] } }
      setMasters(masterResult.data.content)
      setServices(serviceResult.data.content)
      if (user?.role === 'ADMIN' && results[2]) {
        setClients(
          (results[2] as unknown as { data: { content: Client[] } }).data.content
            .filter((client) => client.role === 'USER'),
        )
      }
    })
  }, [user?.role])

  useEffect(() => {
    if (!masterId || !serviceId || !date) return
    const service = services.find((item) => item.id === Number(serviceId))
    if (!service) return
    const sketch = services.find((item) =>
      item.name.toLowerCase().includes('эскиз'),
    )
    const totalDuration = service.durationMinutes +
      (addSketch && sketch ? sketch.durationMinutes : 0)

    setLoading(true)
    setError('')
    setSlotStart('')
    api.get<Slot[]>(
      `/api/schedules/${masterId}/available-slots`,
      { params: { date, durationMinutes: totalDuration } },
    )
      .then(({ data }) => setSlots(data))
      .catch((reason) => {
        setSlots([])
        setError(reason.response?.data?.message || 'Не удалось загрузить свободное время')
      })
      .finally(() => setLoading(false))
  }, [masterId, serviceId, date, services, addSketch])

  const selectedMaster = masters.find((item) => item.id === Number(masterId))
  const selectedService = services.find((item) => item.id === Number(serviceId))
  const sketchService = services.find((item) =>
    item.name.toLowerCase().includes('эскиз'),
  )
  const selectedTotalPrice = selectedService
    ? Number(selectedService.price) + (addSketch && sketchService
      ? Number(sketchService.price)
      : 0)
    : 0
  const selectedTotalDuration = selectedService
    ? selectedService.durationMinutes + (addSketch && sketchService
      ? sketchService.durationMinutes
      : 0)
    : 0

  const submit = async () => {
    if (!slotStart) {
      setError('Выберите свободное время')
      return
    }
    if (user?.role === 'ADMIN' && !clientId) {
      setError('Выберите клиента')
      return
    }
    setError('')
    setSubmitting(true)
    try {
      await api.post('/api/appointments', {
        ...(user?.role === 'ADMIN' ? { userId: Number(clientId) } : {}),
        masterId: Number(masterId),
        serviceId: Number(serviceId),
        startAt: slotStart,
        comment,
        additionalServiceIds: addSketch && sketchService
          ? [sketchService.id]
          : [],
      })
      navigate('/account')
    } catch (reason: any) {
      setError(reason.response?.data?.message || 'Не удалось создать запись')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="booking-page">
      <div className="booking-heading">
        <div>
          <span className="eyebrow">Онлайн-запись</span>
          <h1>Выберите удобное время</h1>
        </div>
        <div className="booking-steps" aria-label="Шаги записи">
          {[1, 2, 3, 4].map((item) => (
            <span key={item} className={item <= step ? 'active' : ''}>{item}</span>
          ))}
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      {step === 1 && (
        <div className="booking-section">
          <h2>1. Выберите мастера</h2>
          <div className="booking-choice-grid">
            {masters.map((master) => (
              <button
                type="button"
                key={master.id}
                className={`choice-card ${masterId === String(master.id) ? 'selected' : ''}`}
                onClick={() => setMasterId(String(master.id))}
              >
                {master.photoUrl ? (
                  <img src={master.photoUrl} alt={`${master.firstName} ${master.lastName}`} />
                ) : (
                  <span className="choice-avatar">{master.firstName[0]}</span>
                )}
                <strong>{master.firstName} {master.lastName}</strong>
                <small>{master.specialization || 'Тату-мастер'}</small>
                {master.experienceYears !== undefined && (
                  <small>Опыт: {master.experienceYears} лет</small>
                )}
              </button>
            ))}
          </div>
          <button
            type="button"
            className="button"
            disabled={!masterId}
            onClick={() => setStep(2)}
          >
            Далее
          </button>
        </div>
      )}

      {step === 2 && (
        <div className="booking-section">
          <h2>2. Выберите услугу</h2>
          <div className="service-choice-list">
            {services.map((service) => (
              <button
                type="button"
                key={service.id}
                className={`service-choice ${serviceId === String(service.id) ? 'selected' : ''}`}
                onClick={() => setServiceId(String(service.id))}
              >
                <div>
                  <strong>{service.name}</strong>
                  <small>{service.durationMinutes} мин</small>
                </div>
                <span>{Number(service.price).toLocaleString('ru-RU')} Br</span>
              </button>
            ))}
          </div>
          {sketchService && selectedService?.id !== sketchService.id && (
            <label className="addon-choice">
              <input
                type="checkbox"
                checked={addSketch}
                onChange={(event) => {
                  setAddSketch(event.target.checked)
                  setSlotStart('')
                }}
              />
              <span>
                <strong>Дополнительно: разработка индивидуального эскиза</strong>
                <small>
                  +{Number(sketchService.price).toLocaleString('ru-RU')} Br, +
                  {sketchService.durationMinutes} мин
                </small>
              </span>
            </label>
          )}
          <div className="booking-actions">
            <button type="button" className="button ghost" onClick={() => setStep(1)}>Назад</button>
            <button type="button" className="button" disabled={!serviceId} onClick={() => setStep(3)}>
              Далее
            </button>
          </div>
        </div>
      )}

      {step === 3 && (
        <div className="booking-section">
          <h2>3. Выберите дату и время</h2>
          <label className="date-field">
            Дата
            <input
              type="date"
              min={new Date().toLocaleDateString('en-CA')}
              value={date}
              onChange={(event) => setDate(event.target.value)}
            />
          </label>
          {loading ? (
            <div className="state">Загрузка свободного времени...</div>
          ) : date ? slots.length ? (
            <div className="slot-grid">
              {slots.map((slot) => {
                const time = new Date(slot.startAt).toLocaleTimeString('ru-RU', {
                  hour: '2-digit',
                  minute: '2-digit',
                })
                return (
                  <button
                    type="button"
                    key={slot.startAt}
                    className={`slot ${slotStart === slot.startAt ? 'selected' : ''}`}
                    onClick={() => setSlotStart(slot.startAt)}
                  >
                    {time}
                  </button>
                )
              })}
            </div>
          ) : (
            <div className="state">На эту дату свободного времени нет</div>
          ) : (
            <div className="state">Выберите дату для просмотра свободных слотов</div>
          )}
          <div className="booking-actions">
            <button type="button" className="button ghost" onClick={() => setStep(2)}>Назад</button>
            <button type="button" className="button" disabled={!slotStart} onClick={() => setStep(4)}>
              Далее
            </button>
          </div>
        </div>
      )}

      {step === 4 && (
        <div className="booking-section">
          <h2>4. Подтвердите запись</h2>
          {user?.role === 'ADMIN' && (
            <label className="confirm-field">
              Клиент
              <select value={clientId} onChange={(event) => setClientId(event.target.value)}>
                <option value="">Выберите клиента</option>
                {clients.map((client) => (
                  <option key={client.id} value={client.id}>
                    {client.firstName} {client.lastName}
                  </option>
                ))}
              </select>
            </label>
          )}
          <div className="booking-summary">
            <div><span>Мастер</span><strong>{selectedMaster?.firstName} {selectedMaster?.lastName}</strong></div>
            <div>
              <span>Услуги</span>
              <strong>
                {selectedService?.name}
                {addSketch && sketchService ? ` + ${sketchService.name}` : ''}
              </strong>
            </div>
            <div>
              <span>Стоимость</span>
              <strong>{selectedTotalPrice.toLocaleString('ru-RU')} Br</strong>
            </div>
            <div>
              <span>Продолжительность</span>
              <strong>{selectedTotalDuration} мин</strong>
            </div>
            <div><span>Время</span><strong>{slotStart ? new Date(slotStart).toLocaleString('ru-RU') : ''}</strong></div>
          </div>
          <label className="confirm-field">
            Комментарий
            <textarea
              rows={4}
              value={comment}
              onChange={(event) => setComment(event.target.value)}
              placeholder="Опишите желаемую работу..."
            />
          </label>
          <div className="booking-actions">
            <button type="button" className="button ghost" onClick={() => setStep(3)}>Назад</button>
            <button type="button" className="button" disabled={submitting} onClick={submit}>
              {submitting ? 'Создаем запись...' : 'Подтвердить запись'}
            </button>
          </div>
        </div>
      )}
    </section>
  )
}
