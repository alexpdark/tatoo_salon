# Этап 2 — настройка Backend

## Реализованное

- Создан Maven-проект Spring Boot 3 для Java 21.
- Подключены Spring Web, Security, Data JPA, Validation, Actuator и Flyway.
- Подключены PostgreSQL JDBC, Lombok, JJWT и Springdoc OpenAPI.
- Добавлены конфигурации application profiles для PostgreSQL и тестов H2.
- Добавлен базовый SecurityFilterChain.
- Добавлена конфигурация CORS для frontend на `http://localhost:5173`.
- Настроена JWT Bearer схема в OpenAPI.
- Добавлен стартовый интеграционный тест Spring context.

## Структура новых файлов

```text
backend/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/tattoo/studio/
│   │   │   ├── TattooStudioApplication.java
│   │   │   └── config/
│   │   │       ├── CorsConfig.java
│   │   │       ├── OpenApiConfig.java
│   │   │       └── SecurityConfig.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-test.yml
│   │       └── db/migration/.gitkeep
│   └── test/
│       └── java/com/tattoo/studio/
│           └── TattooStudioApplicationTests.java
└── .env.example
```

## Назначение ключевых классов

- `TattooStudioApplication` запускает Spring Boot application context.
- `SecurityConfig` включает stateless-сессии, CSRF отключён для REST API,
  health и Swagger разрешены публично, остальные endpoints требуют аутентификации.
- `CorsConfig` ограничивает browser-доступ адресом frontend.
- `OpenApiConfig` добавляет Swagger UI и JWT Bearer authentication.

На этом этапе добавлена только инфраструктура безопасности. Реальная JWT-аутентификация,
регистрация и пользовательские детали будут реализованы на этапе 4.

## Проверка

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.13.102-hotspot"
$env:PATH="$env:JAVA_HOME\bin;$env:LOCALAPPDATA\apache-maven\apache-maven-3.9.9\bin;$env:PATH"
cd backend
mvn test
```

Результат проверки: Spring context успешно запускается с H2 test-профилем.
