markdown
# 🏦 Bank Card Management System

Backend-приложение для управления банковскими картами на Spring Boot.

## 📋 Функциональность

### 👤 Пользователь (USER)
- Просмотр своих карт с пагинацией и фильтрацией
- Просмотр баланса карт
- Запрос на блокировку карты
- Переводы между своими картами
- Просмотр истории транзакций

### 👑 Администратор (ADMIN)
- Создание, блокировка, активация, удаление карт
- Просмотр всех карт в системе
- Подтверждение запросов на блокировку
- Управление пользователями

## 🛠 Технологии

- **Java 17**
- **Spring Boot 4.1.0-M1**
- **Spring Security + JWT**
- **Spring Data JPA**
- **MySQL 5.7**
- **Liquibase** (миграции БД)
- **Docker & Docker Compose**
- **Swagger/OpenAPI 3.0** (документация API)

## 🚀 Быстрый старт

### 1. Клонирование репозитория
```bash
git clone https://github.com/ваш-username/bank-card-system.git
cd bank-card-system
```

### 2. Запуск базы данных (Docker)
```bash
docker-compose up -d
```
### 3. Запуск приложения
### Через IDE (рекомендуется)
1. Откройте проект в IntelliJ IDEA/Eclipse
2. Запустите `BankCardSystemApplication.java`
3. Тесты запускаются через меню IDE

### Через командную строку (если установлен Maven)
```bash
mvn spring-boot:run
```

### 4. Документация API
После запуска открой: http://localhost:8080/swagger-ui/index.html

### 🔧 Конфигурация
Основные настройки в application.yml:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/bankcard_db
    username: root
    password: root
    
app:
  jwt:
    secret: bank-card-system-secret-key-2026-spring-boot-jwt
    expiration-ms: 86400000 # 24 часа
```
### 👥 Тестовые пользователи
При старте создаются автоматически:
```text
Username	        Password	        Роли
admin	                admin123	        ADMIN, USER
user1	                admin123	        USER
```
### 📡 API Endpoints
```
Аутентификация
POST /api/auth/login - вход, получение JWT токена

Карты
GET /api/cards/my - мои карты (USER)

GET /api/cards/{id} - детали карты

POST /api/cards/{id}/request-block - запрос блокировки (USER)

POST /api/cards - создание карты (ADMIN)

POST /api/cards/cardId/activate - активация карты (ADMIN)

POST /api/cards/{id}/block - блокировка карты (ADMIN)

GET /api/cards/all - все карты (ADMIN)

Переводы
POST /api/transfers - перевод между своими картами

GET /api/transfers/my - история транзакций пользователя

GET /api/transfers/transactionId - просмотр транзакции по Id

GET /api/transfers/all - история всех транзакций (ADMIN)
```
### 🧪 Тестирование
### Запуск тестов
### Через IDE (рекомендуется)
1. Откройте проект в IntelliJ IDEA/Eclipse
2. Запустите `src/test/java/com/service/impl/CardServiceImplTest.java` или `src/test/java/com/service/impl/TransferServiceImplTest.java`
### Через командную строку (если установлен Maven)
```bash
mvn test 
```

### 📁 Структура проекта
```text
src/
├── main/
│   ├── java/com/example/bankcards/
│   │   ├── config/          # Конфигурации
│   │   ├── controller/      # REST контроллеры
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA сущности
│   │   ├── repository/     # Spring Data репозитории
│   │   ├── service/        # Бизнес-логика
│   │   ├── security/       # Spring Security + JWT
│   │   └── exception/      # Обработка ошибок
│   └── resources/
│       ├── db/migration/   # Liquibase миграции
│       └── application.yml # Конфигурация
└── test/                  # Юнит-тесты
```
### 🔐 Безопасность
JWT аутентификация

Шифрование номеров карт (AES)

Маскирование номеров при отображении

Ролевой доступ (ADMIN/USER)

Валидация входных данных

### 📄 Лицензия
MIT

---