# Этап 8 — интеграция frontend и backend

## Реализованное

- Frontend обращается к backend через Axios base URL.
- JWT автоматически добавляется interceptor'ом.
- 401 очищает сохранённый токен и состояние пользователя.
- CORS разрешает методы REST и заголовок Authorization.
- Добавлены реальные endpoints статистики только для роли `ADMIN`.
- Swagger содержит локальный server и JWT Bearer scheme.
- Публичные GET-каталоги доступны frontend без авторизации.
- Защищённые маршруты frontend совпадают с ролями backend.

## Интеграционные endpoints

- `http://localhost:8080/swagger-ui.html`
- `http://localhost:8080/v3/api-docs`
- `http://localhost:5173` — frontend

## Переменные

```text
VITE_API_BASE_URL=http://localhost:8080
CORS_ALLOWED_ORIGINS=http://localhost:5173
```
