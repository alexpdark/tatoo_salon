# Этап 10 — Docker и подготовка запуска

## Docker Compose

Compose запускает три сервиса:

- `postgres` — PostgreSQL 16 с persistent volume;
- `backend` — multi-stage Maven build и JRE-образ;
- `frontend` — production Vite build в nginx.

Frontend доступен на порту `5173`, backend — на `8080`.

## Переменные окружения

Используются переменные из `.env`; файл не должен коммититься.
Шаблон находится в `.env.example`.

Критичные переменные:

- `POSTGRES_PASSWORD`
- `JWT_SECRET`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`
- `CORS_ALLOWED_ORIGINS`
- `VITE_API_BASE_URL`

## Запуск

```powershell
Copy-Item .env.example .env
docker compose up --build
```

## Проверка среды

- Docker CLI и Docker Compose установлены.
- `docker compose config --quiet` прошёл успешно.
- Docker Desktop engine запущен и доступен.
- `docker compose up --build -d` собрал и запустил backend, frontend и PostgreSQL.
- Все три контейнера находятся в состоянии `Up`; PostgreSQL сообщает `healthy`.
- Frontend отвечает `HTTP 200` на порту `5173`.
- Backend health отвечает `{"status":"UP"}` на порту `8080`.
- Swagger UI доступен и перенаправляет на `/swagger-ui/index.html`.
- Flyway применил `V1__create_schema.sql` в PostgreSQL.
- REST smoke-тест подтверждён:
  регистрация ответила `201`, login выдал JWT, `/api/auth/me` ответил
  данными авторизованного пользователя.
