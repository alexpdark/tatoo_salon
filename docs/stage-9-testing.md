# Этап 9 — тестирование

## Выполненные проверки

- Запуск Spring application context.
- Регистрация, дубликат email, авторизация и валидация.
- Некорректный и отсутствующий JWT.
- Генерация и parsing JWT.
- Публичные каталоги услуг и мастеров.
- Запрет административных операций для роли `USER`.
- Admin CRUD для мастеров и услуг.
- Профиль и собственные записи пользователя.
- Прошедшее время записи.
- Конфликт пересекающихся записей.
- Запись вне рабочего расписания.
- Допустимые и запрещённые переходы статусов.
- Попытка чтения чужой записи.
- Небезопасный или короткий JWT-секрет.

## Результат Surefire

| Набор тестов | Тестов | Ошибок |
|---|---:|---:|
| AppointmentServiceIntegrationTest | 4 | 0 |
| AuthControllerIntegrationTest | 4 | 0 |
| CrudAccessIntegrationTest | 4 | 0 |
| JwtServiceTest | 3 | 0 |
| TattooStudioApplicationTests | 1 | 0 |

Всего: 16 тестов, failures 0, errors 0.

## Команда запуска

```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.13.102-hotspot"
$env:PATH="$env:JAVA_HOME\bin;$env:LOCALAPPDATA\apache-maven\apache-maven-3.9.9\bin;$env:PATH"
mvn test
```
