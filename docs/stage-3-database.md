# Этап 3 — база данных и ORM

## Реализованное

- Добавлена Flyway-миграция `V1__create_schema.sql`.
- Созданы таблицы для пользователей, мастеров, портфолио, услуг, расписаний,
  перерывов, исключений расписания, записей, истории статусов и платежей.
- Настроены первичные ключи, внешние ключи, уникальности и CHECK-ограничения.
- Добавлены индексы для поиска пользователей и конфликтных окон записей.
- Добавлены JPA-сущности и Spring Data репозитории.
- Денежные значения реализованы как `BigDecimal` с precision `12` и scale `2`.
- Время записей хранится как `Instant`; локальное время расписания — `LocalTime`.

## Структура новых файлов

```text
backend/src/main/
├── java/com/tattoo/studio/
│   ├── entity/
│   │   ├── Role.java
│   │   ├── AppointmentStatus.java
│   │   ├── PaymentStatus.java
│   │   ├── User.java
│   │   ├── Master.java
│   │   ├── TattooService.java
│   │   ├── MasterPortfolio.java
│   │   ├── Schedule.java
│   │   ├── ScheduleBreak.java
│   │   ├── ScheduleException.java
│   │   ├── Appointment.java
│   │   ├── AppointmentStatusHistory.java
│   │   └── Payment.java
│   └── repository/
│       ├── UserRepository.java
│       ├── MasterRepository.java
│       ├── TattooServiceRepository.java
│       ├── MasterPortfolioRepository.java
│       ├── ScheduleRepository.java
│       ├── ScheduleBreakRepository.java
│       ├── ScheduleExceptionRepository.java
│       ├── AppointmentRepository.java
│       ├── AppointmentStatusHistoryRepository.java
│       └── PaymentRepository.java
└── resources/db/migration/
    └── V1__create_schema.sql
```

## Ключевые связи

- `User` связан с `Appointment` как владелец записи.
- `Master` связан с расписаниями, исключениями, портфолио и записями.
- `TattooService` копируется в `Appointment.price` при создании записи.
- `Schedule` содержит несколько `ScheduleBreak`.
- `Appointment` хранит историю изменений через `AppointmentStatusHistory`.
- `Payment` имеет один-единственный платеж для записи.

## Защита целостности

- Запись времени и стоимости дополнительно проверяется ограничениями БД.
- Мастер не может иметь два рабочих блока на один день недели.
- Исключение расписания уникально для пары мастер и дата.
- История статусов сохраняется отдельно от текущего статуса записи.
- Деактивация владельца предпочтительнее удаления при наличии связанных записей.

## Проверка

```powershell
cd backend
mvn test
```

Результат: 10 репозиториев обнаружены, JPA-контекст Spring Boot и H2-тестовый профиль
запускаются без ошибок маппинга.
