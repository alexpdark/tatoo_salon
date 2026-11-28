# Tattoo Studio Manager — Этап 1: анализ и проектирование

## 1. Архитектурное решение

Система состоит из двух независимых приложений:

- `backend/` — REST API на Java 21 и Spring Boot 3;
- `frontend/` — SPA на React и TypeScript;
- `docker-compose.yml` — PostgreSQL, backend и frontend;
- `docs/` — архитектура, проект БД и API.

```text
Tattoo Studio Manager
├── backend/
│   └── src/
│       ├── main/java/com/tattoo/studio/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── repository/
│       │   ├── security/
│       │   ├── service/
│       │   └── validation/
│       └── main/resources/db/migration/
├── frontend/
│   └── src/
│       ├── api/
│       ├── auth/
│       ├── components/
│       ├── features/
│       ├── layouts/
│       ├── pages/
│       ├── router/
│       └── validation/
├── docs/
└── docker-compose.yml
```

Backend использует слоистую архитектуру:

1. `controller` принимает HTTP-запросы и выполняет только преобразование команды в вызов сервиса.
2. `service` реализует use cases, авторизационные проверки владельца записи и транзакции.
3. `repository` предоставляет доступ к PostgreSQL через Spring Data JPA.
4. `entity` описывает JPA-модель БД.
5. `dto` отделяет REST-контракт от сущностей БД.
6. `mapper` выполняет преобразования Entity ↔ DTO.
7. `security` реализует JWT-фильтр, principal и правила доступа.
8. `exception` преобразует ожидаемые ошибки в единый JSON-ответ.

Контроллеры не получают и не возвращают JPA-сущности.

## 2. Роли и разграничение доступа

| Роль | Доступ |
|---|---|
| `USER` | Регистрация, авторизация, собственный профиль и записи, публичные каталоги |
| `ADMIN` | Пользователи, мастера, услуги, все записи, расписания, платежи и статистика |
| `TATTOO_MASTER` | Зарезервирован для будущего расширения; в MVP не создаётся и не назначается |

Публичная регистрация создаёт только `USER`. Администратора создаёт начальная миграция либо защищённый процесс bootstrap.

## 3. Модель данных

### Основные сущности

- `users` — аккаунты и контактные данные клиентов.
- `masters` — мастера и их активность.
- `master_portfolio` — изображения и подписи портфолио каждого мастера.
- `services` — услуги с базовой стоимостью и длительностью.
- `schedules` — повторяющееся рабочее расписание мастера по дням недели.
- `schedule_breaks` — перерывы в конкретном расписании мастера.
- `schedule_exceptions` — выходной или переопределённое рабочее время на конкретную дату.
- `appointments` — факт записи и сохранённая на момент создания стоимость услуги.
- `appointment_status_history` — история изменения статуса записи.
- `payments` — оплата завершённой или подтверждённой записи.

Сущность для роли пока реализуется как CHECK/enum в `users.role`, так как MVP требует только `ADMIN` и `USER`. Третью роль можно позднее вынести в отдельную таблицу без изменения REST-контракта.

### ER-диаграмма

```mermaid
erDiagram
    USERS ||--o{ APPOINTMENTS : creates
    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar first_name
        varchar last_name
        varchar phone UK
        enum role
        boolean active
        timestamptz created_at
        timestamptz updated_at
    }

    MASTERS ||--o{ MASTER_PORTFOLIO : has
    MASTERS ||--o{ SCHEDULES : has
    MASTERS ||--o{ SCHEDULE_EXCEPTIONS : has
    MASTERS ||--o{ APPOINTMENTS : performs
    MASTERS {
        bigint id PK
        varchar first_name
        varchar last_name
        text description
        varchar specialization
        integer experience_years
        varchar photo_url
        varchar phone
        varchar email
        boolean active
    }

    MASTER_PORTFOLIO {
        bigint id PK
        bigint master_id FK
        varchar image_url
        varchar title
        text description
        integer position
    }

    SERVICES ||--o{ APPOINTMENTS : selected_as
    SERVICES {
        bigint id PK
        varchar name UK
        text description
        numeric price
        integer duration_minutes
        varchar image_url
        boolean active
    }

    SCHEDULES ||--o{ SCHEDULE_BREAKS : contains
    SCHEDULES {
        bigint id PK
        bigint master_id FK
        smallint day_of_week
        time start_time
        time end_time
        boolean active
    }

    SCHEDULE_BREAKS {
        bigint id PK
        bigint schedule_id FK
        time start_time
        time end_time
    }

    SCHEDULE_EXCEPTIONS {
        bigint id PK
        bigint master_id FK
        date exception_date UK
        boolean working
        time start_time
        time end_time
    }

    APPOINTMENTS ||--o{ APPOINTMENT_STATUS_HISTORY : has
    APPOINTMENTS ||--o| PAYMENTS : has
    APPOINTMENTS {
        bigint id PK
        bigint user_id FK
        bigint master_id FK
        bigint service_id FK
        timestamptz start_at
        timestamptz end_at
        numeric price
        enum status
        text comment
        timestamptz created_at
        timestamptz updated_at
    }

    APPOINTMENT_STATUS_HISTORY {
        bigint id PK
        bigint appointment_id FK
        bigint changed_by_user_id FK
        enum old_status
        enum new_status
        text comment
        timestamptz changed_at
    }

    PAYMENTS {
        bigint id PK
        bigint appointment_id FK, UK
        numeric amount
        varchar currency
        enum status
        timestamptz paid_at
        varchar external_reference
    }
```

### Ограничения и индексы

- `users.email` и `users.phone` уникальны.
- Денежные поля имеют тип `NUMERIC(12, 2)` или `BigDecimal` в Java.
- `schedules.day_of_week` ограничен диапазоном 1–7.
- Начало расписания должно быть раньше окончания; добавляется CHECK.
- Начало записи должно быть раньше окончания; добавляется CHECK.
- Уникальность `(master_id, exception_date)` в исключениях расписания.
- Индексы: `appointments(user_id)`, `appointments(master_id, start_at, end_at)`,
  `appointments(status)`, `schedules(master_id, day_of_week)`.
- Отмена и отклонение не удаляют запись: сохраняется статус и история изменений.
- Физическое удаление пользователя в административном API выполняется как деактивация,
  если существует история записей.

## 4. Бизнес-инварианты записей

1. Запись создаётся только на время в будущем.
2. Мастер должен быть активен.
3. Услуга должна быть активна.
4. Длительность берётся из услуги сервера.
5. Стоимость копируется в `appointments.price` при создании.
6. Проверяются рабочее время, перерывы и выходные по часовому поясу салона.
7. Запись считается занятыми местом, если статус `PENDING`, `CONFIRMED` или `COMPLETED`;
   `CANCELLED` и `REJECTED` не участвуют в пересечении.
8. Пересечение определяется как `new.start < existing.end AND new.end > existing.start`.
9. Создание и изменение выполняются в одной транзакции.
10. Перед доступной проверкой ряд мастера блокируется `PESSIMISTIC_WRITE`;
    одновременно выполняется поиск пересечений. Это сериализует бронирование одного мастера.
11. Для дополнительных гарантий транзакция использует `SERIALIZABLE`; источник истины
    о занятости остаётся в БД, а не во фронтенде.

Клиент может редактировать только свою запись и только в разрешённых статусах.
Администратор может изменять статус по отдельной операции и только допустимыми переходами.

## 5. Статусы записей

| Старый статус | Разрешённый переход |
|---|---|
| `PENDING` | `CONFIRMED`, `REJECTED`, `CANCELLED` |
| `CONFIRMED` | `COMPLETED`, `CANCELLED` |
| `COMPLETED` | Нет обычных переходов |
| `CANCELLED` | Нет обычных переходов |
| `REJECTED` | Нет обычных переходов |

Клиент может отменять `PENDING` и `CONFIRMED`; редактировать — `PENDING`.
Администратор может выполнять полный список допустимых переходов.

## 6. REST API

| Группа | Метод | Путь | Доступ |
|---|---|---|---|
| Auth | POST | `/api/auth/register` | Публичный |
| Auth | POST | `/api/auth/login` | Публичный |
| Auth | POST | `/api/auth/logout` | Авторизованный |
| Auth | GET | `/api/auth/me` | Авторизованный |
| Users | GET | `/api/users` | ADMIN |
| Users | GET | `/api/users/{id}` | ADMIN |
| Users | POST | `/api/users` | ADMIN |
| Users | PUT | `/api/users/{id}` | ADMIN |
| Users | DELETE | `/api/users/{id}` | ADMIN |
| Users | GET | `/api/users/me` | Авторизованный |
| Users | PUT | `/api/users/me` | Авторизованный |
| Masters | POST | `/api/masters` | ADMIN |
| Masters | GET | `/api/masters` | Публичный |
| Masters | GET | `/api/masters/{id}` | Публичный |
| Masters | PUT | `/api/masters/{id}` | ADMIN |
| Masters | DELETE | `/api/masters/{id}` | ADMIN |
| Services | POST | `/api/services` | ADMIN |
| Services | GET | `/api/services` | Публичный |
| Services | GET | `/api/services/{id}` | Публичный |
| Services | PUT | `/api/services/{id}` | ADMIN |
| Services | DELETE | `/api/services/{id}` | ADMIN |
| Appointments | POST | `/api/appointments` | Авторизованный |
| Appointments | GET | `/api/appointments` | ADMIN |
| Appointments | GET | `/api/appointments/my` | USER |
| Appointments | GET | `/api/appointments/{id}` | Владелец или ADMIN |
| Appointments | PUT | `/api/appointments/{id}` | Владелец или ADMIN по правам статуса |
| Appointments | PATCH | `/api/appointments/{id}/status` | ADMIN |
| Appointments | DELETE | `/api/appointments/{id}` | Владелец или ADMIN |
| Schedules | POST | `/api/schedules` | ADMIN |
| Schedules | GET | `/api/schedules` | ADMIN |
| Schedules | GET | `/api/schedules/{masterId}` | Публичный |
| Schedules | PUT | `/api/schedules/{id}` | ADMIN |
| Schedules | DELETE | `/api/schedules/{id}` | ADMIN |
| Schedules | GET | `/api/schedules/{masterId}/available-slots` | Публичный |
| Statistics | GET | `/api/statistics/overview` | ADMIN |
| Statistics | GET | `/api/statistics/appointments` | ADMIN |
| Statistics | GET | `/api/statistics/revenue` | ADMIN |
| Statistics | GET | `/api/statistics/masters` | ADMIN |

Коллекции поддерживают параметры `page`, `size`, `sort`, а где применимо —
фильтрацию: `active`, `status`, `masterId`, `serviceId`, `from`, `to`, `search`.

### Единый формат ошибок

```json
{
  "timestamp": "2026-11-28T16:44:06Z",
  "status": 409,
  "error": "Conflict",
  "message": "Выбранное время уже занято",
  "path": "/api/appointments",
  "fieldErrors": {}
}
```

Основные HTTP-статусы:

- `200 OK` — успешное чтение или изменение;
- `201 Created` — создание ресурса;
- `204 No Content` — удаление или выход;
- `400 Bad Request` — ошибка валидации;
- `401 Unauthorized` — отсутствует или просрочен JWT;
- `403 Forbidden` — роль или собственность записи недостаточны;
- `404 Not Found` — ресурс не найден;
- `409 Conflict` — пересечение записи или недопустимый статус;
- `422 Unprocessable Entity` — нарушена составная бизнес-логика.

## 7. Безопасность и конфигурация

- Access Token передаётся в заголовке `Authorization: Bearer <token>`.
- Пароли хешируются BCrypt.
- JWT содержит `sub`, `userId`, `roles`, `iat`, `exp`.
- Просроченные и некорректные токены возвращают `401`.
- Выход из аккаунта на MVP может очищать токен на клиенте; при необходимости в будущем
  добавляется denylist или короткий refresh-токен.
- CORS разрешает только адрес frontend.
- Секреты передаются через переменные среды, а не находятся в исходном коде.
- На этапе Docker используются `.env.example` и переменные Compose.

## 8. Критерии завершения этапа 1

- Зафиксированы границы frontend/backend и слои backend.
- Проведён анализ ролей и прав доступа.
- Спроектирована нормализованная ER-модель с обязательными таблицами.
- Определены связи и ограничения целостности.
- Определена политика истории записей.
- Зафиксированы состояния и допустимые переходы записей.
- Определена защита от одновременного бронирования.
- Составлен перечень REST endpoints и формата ошибок.
- Критических неоднозначностей не остаётся перед созданием Maven-проекта.
