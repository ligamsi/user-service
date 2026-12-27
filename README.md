# User Service

REST API для управления пользователями. Приложение построено на Java 21 и Spring Boot, использует Spring Data JPA для работы с PostgreSQL и Apache Kafka для отправки событий другим микросервисам.

При создании или удалении пользователя приложение публикует событие в Kafka. Эти события обрабатываются микросервисом `notification-service`, который отправляет email-уведомления.

## Используемые технологии

- **Java 21** - язык программирования.
- **Maven** - сборка проекта и управление зависимостями.
- **Spring Boot 4.2.0** - основной фреймворк.
- **Spring Cloud 2026.0.0** - интеграция с микросервисной инфраструктурой.
- **Spring Cloud Config Client** - получение внешней конфигурации.
- **Spring Cloud Netflix Eureka Client** - регистрация в Service Discovery.
- **Spring Web** - создание REST API.
- **Spring Data JPA** - работа с базой данных.
- **Hibernate ORM** - JPA-провайдер.
- **PostgreSQL** - реляционная база данных.
- **Jakarta Bean Validation** - валидация входящих данных.
- **Spring Kafka** - интеграция с Kafka.
- **Apache Kafka 4.1.1** - брокер сообщений.
- **Springdoc OpenAPI** - автоматическая генерация документации API.
- **Swagger UI** - веб-интерфейс для изучения и тестирования API.
- **Spring HATEOAS** - добавление навигационных ссылок в ответы API.
- **JUnit 5** - написание тестов.
- **Mockito** - создание mock-объектов.
- **MockMvc** - тестирование REST API.
- **Testcontainers** - интеграционное тестирование с использованием Docker.
- **SLF4J и Logback** - логирование.

## Возможности приложения

Приложение поддерживает CRUD-операции через REST API:

- **Create** - создание пользователя.
- **Read** - получение пользователя по ID и получение списка всех пользователей.
- **Update** - обновление данных пользователя.
- **Delete** - удаление пользователя.

Дополнительные возможности:

- Валидация входящих данных.
- Проверка уникальности электронной почты.
- Обработка ошибок и возврат соответствующих HTTP-статусов.
- Использование DTO для передачи данных между API и клиентом.
- Разделение приложения на Controller, Service и Repository.
- Логирование операций.
- Публикация событий в Apache Kafka при создании и удалении пользователей.
- Автоматическая документация API с помощью OpenAPI.
- Тестирование API через Swagger UI.
- Поддержка HATEOAS для навигации между ресурсами.
- Модульные и интеграционные тесты.

## Структура сущности User

| Поле | Тип | Описание |
|---|---|---|
| id | Long | Уникальный идентификатор пользователя |
| name | String | Имя пользователя |
| email | String | Адрес электронной почты |
| age | Integer | Возраст пользователя |
| createdAt | LocalDateTime | Дата и время создания записи |

## REST API

Базовый адрес: `/api/users`

| Метод | Endpoint | Описание | Успешный статус |
|---|---|---|---|
| GET | `/api/users` | Получить всех пользователей | 200 OK |
| GET | `/api/users/{id}` | Получить пользователя по ID | 200 OK |
| POST | `/api/users` | Создать пользователя | 201 Created |
| PUT | `/api/users/{id}` | Обновить пользователя | 200 OK |
| DELETE | `/api/users/{id}` | Удалить пользователя | 204 No Content |

### Создание пользователя

**POST** `/api/users`

Пример JSON:

```json
{
  "name": "Ivan",
  "email": "ivan@example.com",
  "age": 25
}
```

### Обновление пользователя

**PUT** `/api/users/{id}`

Пример JSON:

```json
{
  "name": "Ivan Updated",
  "email": "ivan.updated@example.com",
  "age": 26
}
```

### Обработка ошибок

| HTTP-статус | Описание |
|---|---|
| 400 Bad Request | Некорректные входные данные |
| 404 Not Found | Пользователь не найден |
| 409 Conflict | Электронная почта уже используется |
| 500 Internal Server Error | Внутренняя ошибка сервера |

## Swagger и OpenAPI

Для документирования REST API используется Springdoc OpenAPI.

Swagger UI позволяет просматривать описание доступных endpoint-ов, изучать параметры запросов и выполнять запросы непосредственно через браузер.

После запуска приложения документация доступна по адресам:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## HATEOAS

Для поддержки HATEOAS используется Spring HATEOAS.

API возвращает не только данные пользователя, но и ссылки для навигации между ресурсами.

Пример ответа при получении пользователя через `GET /api/users/{id}`:

```json
{
  "id": 2,
  "name": "Vasya",
  "email": "vasya@mail.ru",
  "age": 21,
  "createdAt": "2026-11-14T11:31:46.183521",
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/users/2"
    },
    "collection": {
      "href": "http://localhost:8080/api/users"
    }
  }
}
```

Используемые ссылки:

- `self` - ссылка на текущего пользователя.
- `collection` - ссылка на коллекцию пользователей.

При получении списка пользователей `GET /api/users` API возвращает коллекцию с элементами в `_embedded` и ссылкой `self` на саму коллекцию. Каждый пользователь также содержит собственные навигационные ссылки.

Для формирования ссылок используется отдельный компонент `UserModelAssembler`, реализующий `RepresentationModelAssembler`.

## Интеграция с Apache Kafka

Приложение использует Apache Kafka для обмена событиями с другими микросервисами.

При создании или удалении пользователя `user-service` публикует событие в топик `user-events`.

Каждое событие содержит:

| Поле | Тип | Описание |
|---|---|---|
| eventId | UUID | Уникальный идентификатор события |
| email | String | Email пользователя |
| operation | Operation | Тип операции |

Поддерживаемые операции:

- `CREATED` - пользователь создан.
- `DELETED` - пользователь удалён.

Пример события:

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "ivan@example.com",
  "operation": "CREATED"
}
```

Kafka используется для асинхронного взаимодействия между сервисами: `user-service` публикует событие, а `notification-service` получает его и отправляет соответствующее email-уведомление.

## Интеграция со Spring Cloud

Приложение получает внешнюю конфигурацию из `config-server` по адресу `http://localhost:8888`. Настройки подключения к PostgreSQL, Kafka и логирование находятся в файле `config-server/config-repo/user-service.yml`. В локальном `application.properties` остаются только имя приложения и импорт конфигурации.

После запуска `user-service` регистрируется в Eureka:

- **Eureka Dashboard:** `http://localhost:8761/`
- **Config Server:** `http://localhost:8888`

Доступ к REST API возможен через API Gateway:

- **API Gateway:** `http://localhost:8082/api/users`

Примеры запросов через Gateway:

```powershell
curl.exe http://localhost:8082/api/users
curl.exe http://localhost:8082/api/users/1
curl.exe -X POST http://localhost:8082/api/users `
  -H "Content-Type: application/json" `
  -d '{"name":"Ivan","email":"ivan@example.com","age":25}'
curl.exe -X PUT http://localhost:8082/api/users/1 `
  -H "Content-Type: application/json" `
  -d '{"name":"Ivan Updated","email":"ivan.updated@example.com","age":26}'
curl.exe -X DELETE http://localhost:8082/api/users/1
```

## Структура проекта

```text
user-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/userservice/
│   │   │   ├── assembler/
│   │   │   │   └── UserModelAssembler.java
│   │   │   ├── controller/
│   │   │   │   └── UserController.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateUserRequest.java
│   │   │   │   ├── UpdateUserRequest.java
│   │   │   │   ├── package-info.java
│   │   │   │   └── UserResponse.java
│   │   │   ├── entity/
│   │   │   │   └── User.java
│   │   │   ├── event/
│   │   │   │   └── UserEvent.java
│   │   │   ├── exception/
│   │   │   │   ├── handler/
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   ├── DatabaseException.java
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   └── UserNotFoundException.java
│   │   │   ├── kafka/
│   │   │   │   └── UserEventProducer.java
│   │   │   ├── mapper/
│   │   │   │   └── UserMapper.java
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java
│   │   │   ├── service/
│   │   │   │   ├── UserService.java
│   │   │   │   └── UserServiceImpl.java
│   │   │   └── UserServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/userservice/
│           ├── controller/
│           │   └── UserControllerIntegrationTest.java
│           └── service/
│               └── UserServiceImplMockitoTest.java
├── docker-compose.yml
├── pom.xml
├── README.md
└── .gitignore
```

## Требования для запуска

Необходимо установить:

- JDK 21 или новее.
- PostgreSQL.
- Docker Desktop.
- Maven (можно использовать Maven Wrapper, уже включённый в проект).
- IntelliJ IDEA или другую Java IDE.

## Настройка базы данных

1. Запустить PostgreSQL.
2. Создать базу данных `user_service`.
3. Настроить переменные окружения:

| Переменная | Описание |
|---|---|
| `DB_URL` | URL подключения к PostgreSQL |
| `DB_USERNAME` | Имя пользователя базы данных |
| `DB_PASSWORD` | Пароль пользователя базы данных |

Пример значений:

```text
DB_URL=jdbc:postgresql://localhost:5432/user_service
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

Вместо `your_password` необходимо указать собственный пароль.

Приложение получает настройки подключения из Config Server (`config-server/config-repo/user-service.yml`), где используются переменные окружения `DB_URL`, `DB_USERNAME` и `DB_PASSWORD`.

Для управления схемой базы данных используется настройка Hibernate `ddl-auto=update`.

## Настройка и запуск Kafka

Kafka запускается через Docker Compose из корневой папки проекта.

Для запуска брокера выполните:

```powershell
docker compose up -d
```

Для проверки запущенных контейнеров:

```powershell
docker ps
```

По умолчанию приложение подключается к Kafka по адресу:

```properties
spring.kafka.bootstrap-servers=localhost:9092
```

## Запуск приложения

1. Убедиться, что PostgreSQL запущен.
2. Проверить наличие базы данных `user_service`.
3. Настроить переменные окружения.
4. Запустить Kafka через Docker Compose.
5. Запустить `discovery-server` (порт `8761`) и `config-server` (порт `8888`).
6. Запустить приложение командой:

В Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Либо запустить класс `UserServiceApplication` через IntelliJ IDEA.

По умолчанию приложение использует порт `8080`.

После запуска Swagger UI доступен по адресу:

`http://localhost:8080/swagger-ui/index.html`

REST API также доступно через API Gateway: `http://localhost:8082/api/users`.

## Запуск тестов

Для запуска всех тестов выполнить:

В Windows:

```powershell
.\mvnw.cmd test
```

В проекте используются два типа тестов:

- **Unit-тесты** - проверяют бизнес-логику `UserServiceImpl` с помощью JUnit 5 и Mockito.
- **Интеграционные тесты** - проверяют REST API и взаимодействие с инфраструктурой с использованием MockMvc и Testcontainers.

Для интеграционных тестов необходим запущенный Docker Desktop. Тестовая конфигурация находится в `src/test/resources/application.properties`: Config Server и Eureka отключены, а PostgreSQL запускается через Testcontainers.

## Логирование

Для логирования используется SLF4J и Logback.

В приложении регистрируются основные операции с пользователями и результаты их выполнения.

## Связанные проекты

- **user-service** - REST API для управления пользователями и публикации событий в Kafka.
- **notification-service** - получение событий из Kafka и отправка email-уведомлений через SMTP.
- **api-gateway** - единая точка входа и маршрутизация запросов к микросервисам.
- **discovery-server** - Eureka Server для регистрации и обнаружения сервисов.
- **config-server** - внешняя конфигурация сервисов.