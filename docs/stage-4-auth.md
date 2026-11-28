# Этап 4 — авторизация и JWT

## Реализованное

- Публичная регистрация всегда назначает роль `USER`.
- Регистрация и авторизация работают через REST endpoints.
- Пароли хешируются BCrypt.
- Добавлены JWT generation и parsing через JJWT.
- JWT проверяется в `OncePerRequestFilter`.
- Запрос `/api/auth/me` использует authentication principal.
- Stateless-сессии и Bearer authentication подключены к SecurityFilterChain.
- Просроченный или некорректный токен не создаёт authentication и возвращает `401`.
- Добавлен единый JSON-ответ для validation, authentication и not-found ошибок.

## Структура

```text
backend/src/main/java/com/tattoo/studio/
├── controller/AuthController.java
├── dto/auth/
├── dto/user/UserResponse.java
├── mapper/UserMapper.java
├── security/
│   ├── JwtService.java
│   ├── JwtAuthenticationFilter.java
│   ├── DatabaseUserDetailsService.java
│   └── UserPrincipal.java
├── service/AuthService.java
└── exception/
    ├── ApiError.java
    └── GlobalExceptionHandler.java
```

## JWT claims

- `sub` — email пользователя;
- `userId` — числовой идентификатор пользователя;
- `roles` — текущая Spring Security authority;
- `iat` — время выдачи;
- `exp` — время истечения.

Секрет читается только из `app.security.jwt-secret`, который получает значение переменной
окружения `JWT_SECRET`. При запуске пустой или короткий секрет приводит к явной ошибке конфигурации.

## Logout

Backend не создаёт сессию, поэтому logout является stateless-операцией: frontend удаляет
access token из локального хранилища. Серверный revoke/denylist не используется в MVP.
