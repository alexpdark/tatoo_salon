# Tattoo Studio Manager Backend

## Требования

- JDK 21
- Maven 3.9+
- PostgreSQL 16+

## Запуск

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/tattoo_studio"
$env:DB_USERNAME="tattoo"
$env:DB_PASSWORD="tattoo"
$env:JWT_SECRET="<длинный случайный секрет минимум 32 байта>"
mvn spring-boot:run
```

## Проверка

- Health: `http://localhost:8080/actuator/health`
- Swagger: `http://localhost:8080/swagger-ui.html`

На этапе 2 доменные endpoints ещё не добавлены. Все неразрешённые маршруты требуют аутентификации.
