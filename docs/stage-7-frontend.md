# Этап 7 — Frontend

## Реализованное

- React, TypeScript и Vite в отдельной директории `frontend/`.
- React Router с public и protected маршрутиами.
- Axios-клиент с Bearer-токеном из `localStorage`.
- Auth context для пользователя, токена и выхода.
- React Hook Form и Zod для форм входа, регистрации и записи.
- Темная адаптивная цветовая схема.
- Публичные страницы услуг и мастеров.
- Главная страница и навигация.
- Личный кабинет с записью и отменой.
- Страница создания записи.
- Каркас административной панели.
- Состояния загрузки, пустого списка и ошибок API.

## Маршруты

- `/` — главная;
- `/services` — каталог услуг;
- `/masters` — каталог мастеров;
- `/login`, `/register` — авторизация;
- `/account`, `/booking` — USER или ADMIN;
- `/admin` — только ADMIN.

## Переменная окружения

```text
VITE_API_BASE_URL=http://localhost:8080
```

## Проверка

```powershell
cd frontend
npm.cmd run build
```

Результат: TypeScript-компиляция и production-сборка Vite прошли успешно.
