# Tattoo Studio Manager

Полнофункциональное приложение для автоматизации тату-студии:
Spring Boot REST API и React SPA.

## Требования

- Docker Desktop
- Docker Compose v2

## Быстрый запуск

1. Создайте локальный файл настроек:

```powershell
Copy-Item .env.example .env
```

2. Замените в `.env` все значения `change-me`, а JWT-секрет создайте случайным:

```text
POSTGRES_PASSWORD=случайный-пароль
JWT_SECRET=случайная-строка-минимум-32-байта
ADMIN_PASSWORD=случайный-пароль-администратора
```

3. Соберите и запустите все сервисы:

```powershell
docker compose up --build
```

## Адреса

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- PostgreSQL: localhost:5432

## Демо-аккаунты

| Роль | Email | Пароль |
|---|---|---|
| ADMIN | `admin@tattoo.local` | `Admin123!` |
| USER | `client@tattoo.local` | `User123!` |
| TATTOO_MASTER | `master@tattoo.local` | `Master123!` |

## Проверка кода

```powershell
cd backend
mvn test

cd ../frontend
npm.cmd run build
```

## Документация этапов

- [`docs/architecture-stage-1.md`](docs/architecture-stage-1.md)
- [`docs/stage-2-backend.md`](docs/stage-2-backend.md)
- [`docs/stage-3-database.md`](docs/stage-3-database.md)
- [`docs/stage-4-auth.md`](docs/stage-4-auth.md)
- [`docs/stage-5-crud.md`](docs/stage-5-crud.md)
- [`docs/stage-6-appointments.md`](docs/stage-6-appointments.md)
- [`docs/stage-7-frontend.md`](docs/stage-7-frontend.md)
- [`docs/stage-8-integration.md`](docs/stage-8-integration.md)
- [`docs/stage-9-testing.md`](docs/stage-9-testing.md)

## Демонстрационный сценарий

1. Настройте `.env` и запустите `docker compose up --build`.
2. Откройте Swagger и выполните регистрацию пользователя.
3. Войдите под bootstrap-администратором.
4. Создайте мастера, услугу и рабочее расписание.
5. Зарегистрируйтесь как новый пользователь или выполните вход.
6. Создайте запись через личный кабинет.
7. Проверьте конфликтную запись и изменение статуса администратором.
8. Откройте Dashboard статистики и проверьте агрегированные значения.
