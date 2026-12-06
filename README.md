# User Service

REST API для управления пользователями. Приложение построено на Java 21 и Spring Boot, использует Spring Data JPA для работы с PostgreSQL и Apache Kafka для отправки событий другим микросервисам.

При создании или удалении пользователя приложение публикует событие в Kafka. Эти события обрабатываются микросервисом `notification-service`, который отправляет email-уведомления.

## Используемые технологии

- **Java 21** - язык программирования.
- **Maven** - сборка проекта и управление зависимостями.
- **Spring Boot 3.5.7** - основной фреймворк.
- **Spring Web** - создание REST API.
- **Spring Data JPA** - работа с базой данных.
- **Hibernate ORM** - JPA-провайдер.
- **PostgreSQL** - реляционная база данных.
- **Jakarta Bean Validation** - валидация входящих данных.
- **Spring Kafka** - интеграция с Kafka.
- **Apache Kafka 4.1.1** - брокер сообщений.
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

## Структура проекта

```text
user-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/userservice/
│   │   │   ├── controller/
│   │   │   │   └── UserController.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateUserRequest.java
│   │   │   │   ├── UpdateUserRequest.java
│   │   │   │   └── UserResponse.java
│   │   │   ├── entity/
│   │   │   │   └── User.java
│   │   │   ├── event/
│   │   │   │   ├── UserEvent.java
│   │   │   │   └── UserEventProducer.java
│   │   │   ├── exception/
│   │   │   │   ├── handler/
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   ├── DatabaseException.java
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   └── UserNotFoundException.java
│   │   │   ├── mapper/
│   │   │   │   └── UserMapper.java
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java
│   │   │   ├── service/
│   │   │   │   └── UserService.java
│   │   │   └── UserServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/userservice/
│           ├── controller/
│           │   └── UserControllerIntegrationTest.java
│           └── service/
│               └── UserServiceMockitoTest.java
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

Приложение получает настройки подключения из переменных окружения через `application.properties`.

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
5. Запустить приложение командой:

В Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Либо запустить класс `UserServiceApplication` через IntelliJ IDEA.

По умолчанию приложение использует порт `8080`.

## Запуск тестов

Для запуска всех тестов выполнить:

В Windows:

```powershell
.\mvnw.cmd test
```

В проекте используются два типа тестов:

- **Unit-тесты** - проверяют бизнес-логику `UserService` с помощью JUnit 5 и Mockito.
- **Интеграционные тесты** - проверяют REST API и взаимодействие с инфраструктурой с использованием MockMvc и Testcontainers.

Для интеграционных тестов необходим запущенный Docker Desktop.

## Логирование

Для логирования используется SLF4J и Logback.

В приложении регистрируются основные операции с пользователями и результаты их выполнения.

## Связанные проекты

- **user-service** - REST API для управления пользователями и публикации событий в Kafka.
- **notification-service** - получение событий из Kafka и отправка email-уведомлений через SMTP.