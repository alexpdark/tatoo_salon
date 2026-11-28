import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { Link, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'

const loginSchema = z.object({
  email: z.string().email('Введите корректный email'),
  password: z.string().min(8, 'Минимум 8 символов'),
})

const registerSchema = loginSchema.extend({
  firstName: z.string().min(1, 'Укажите имя'),
  lastName: z.string().min(1, 'Укажите фамилию'),
  phone: z.string().optional(),
})

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const form = useForm<z.infer<typeof loginSchema>>({
    resolver: zodResolver(loginSchema),
  })

  const submit = form.handleSubmit(async (values) => {
    setError('')
    try {
      const { data } = await api.post('/api/auth/login', values)
      login(data.accessToken, data.user)
      navigate(data.user.role === 'ADMIN' ? '/admin' : '/account')
    } catch (reason: any) {
      setError(reason.response?.data?.message || 'Не удалось войти')
    }
  })

  return (
    <section className="auth-layout">
      <div className="auth-card">
        <span className="eyebrow">Личный кабинет</span>
        <h1>Вход</h1>
        {error && <div className="alert error">{error}</div>}
        <form onSubmit={submit}>
          <label>Email
            <input type="email" {...form.register('email')} />
          </label>
          {form.formState.errors.email && <small>{form.formState.errors.email.message}</small>}
          <label>Пароль
            <input type="password" {...form.register('password')} />
          </label>
          {form.formState.errors.password && <small>{form.formState.errors.password.message}</small>}
          <button className="button" disabled={form.formState.isSubmitting}>
            {form.formState.isSubmitting ? 'Входим...' : 'Войти'}
          </button>
        </form>
        <p>Нет аккаунта? <Link to="/register">Зарегистрироваться</Link></p>
      </div>
    </section>
  )
}

export function RegisterPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const form = useForm<z.infer<typeof registerSchema>>({
    resolver: zodResolver(registerSchema),
  })

  const submit = form.handleSubmit(async (values) => {
    setError('')
    try {
      const { data } = await api.post('/api/auth/register', values)
      login(data.accessToken, data.user)
      navigate('/account')
    } catch (reason: any) {
      setError(reason.response?.data?.message || 'Не удалось зарегистрироваться')
    }
  })

  return (
    <section className="auth-layout">
      <div className="auth-card">
        <span className="eyebrow">Новый клиент</span>
        <h1>Регистрация</h1>
        {error && <div className="alert error">{error}</div>}
        <form onSubmit={submit}>
          <div className="form-row">
            <label>Имя
              <input {...form.register('firstName')} />
            </label>
            <label>Фамилия
              <input {...form.register('lastName')} />
            </label>
          </div>
          <label>Email
            <input type="email" {...form.register('email')} />
          </label>
          <label>Телефон
            <input {...form.register('phone')} />
          </label>
          <label>Пароль
            <input type="password" {...form.register('password')} />
          </label>
          {Object.values(form.formState.errors).map((item, index) =>
            item?.message ? <small key={index}>{item.message}</small> : null,
          )}
          <button className="button" disabled={form.formState.isSubmitting}>
            {form.formState.isSubmitting ? 'Создаем...' : 'Создать аккаунт'}
          </button>
        </form>
        <p>Уже есть аккаунт? <Link to="/login">Войти</Link></p>
      </div>
    </section>
  )
}
