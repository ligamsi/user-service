# User Service

REST API для управления пользователями. Приложение построено на Java 21 и Spring Boot, использует Spring Data JPA для работы с PostgreSQL.

## Используемые технологии

- Java 21
- Maven
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Hibernate ORM (в качестве JPA-провайдера)
- PostgreSQL
- Jakarta Bean Validation
- JUnit 5
- Mockito
- MockMvc
- Testcontainers
- SLF4J и Logback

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
├── pom.xml
├── README.md
└── .gitignore
```

## Требования для запуска

Необходимо установить:

- JDK 21 или новее.
- PostgreSQL.
- Maven.
- Docker Desktop - для запуска интеграционных тестов с Testcontainers.

## Настройка базы данных

1. Запустить PostgreSQL.
2. Создать базу данных `user_service`.
3. Настроить переменные окружения:

| Переменная | Описание |
|---|---|
| DB_URL | URL подключения к PostgreSQL |
| DB_USERNAME | Имя пользователя базы данных |
| DB_PASSWORD | Пароль пользователя базы данных |

Пример значений:

```text
DB_URL=jdbc:postgresql://localhost:5432/user_service
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

Вместо `your_password` необходимо указать собственный пароль.

Приложение получает настройки подключения из переменных окружения через `application.properties`.

Для управления схемой базы данных используется настройка Hibernate `ddl-auto=update`.

## Запуск приложения

1. Убедиться, что PostgreSQL запущен.
2. Проверить наличие базы данных `user_service`.
3. Настроить переменные окружения.
4. Запустить приложение командой:

```bash
mvn spring-boot:run
```

Либо запустить класс `UserServiceApplication` через IntelliJ IDEA.

По умолчанию приложение использует порт `8080`.

## Запуск тестов

Для запуска всех тестов выполнить:

```bash
mvn test
```

В проекте используются два типа тестов:

- **Unit-тесты** - проверяют бизнес-логику `UserService` с помощью JUnit 5 и Mockito.
- **Интеграционные тесты** - проверяют REST API через MockMvc и PostgreSQL в Testcontainers.

Для интеграционных тестов необходим запущенный Docker.

## Логирование

Для логирования используется SLF4J и Logback. В приложении регистрируются основные операции с пользователями и результаты их выполнения.