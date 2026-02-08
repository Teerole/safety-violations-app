# Система управления охраной труда и производственной безопасностью

Веб-приложение для фиксации и анализа нарушений производственной безопасности на опасном производственном объекте.

## 📋 Описание

Система предназначена для:
- Фиксации и отслеживания нарушений производственной безопасности
- Управления заявками на услуги охраны труда
- Мониторинга безопасности сотрудников в реальном времени (SHEQSY)
- Проведения проверок по чек-листам
- Аналитики и отчетности

## 🛠 Технологический стек

### Backend
- **Java 17+**
- **Spring Boot 3.x**
- **Spring Security** + JWT аутентификация
- **Spring Data JPA** / Hibernate
- **Spring WebSocket** (STOMP) для real-time функций
- **PostgreSQL 15+**
- **Flyway** для миграций БД

### Frontend
- **Thymeleaf** + **Bootstrap 5**
- **Leaflet.js** для карт
- **HTML5 Geolocation API**
- **SockJS + STOMP** для WebSocket

### Инструменты
- **Maven** - сборка проекта
- **Swagger/OpenAPI** - документация API
- **MapStruct** - маппинг DTO
- **Lombok** - сокращение boilerplate кода
- **Apache POI** - экспорт в Excel
- **iText** - экспорт в PDF

## 🚀 Быстрый старт

### Требования
- JDK 17 или выше
- PostgreSQL 15+
- Maven 3.8+

### Установка

1. **Клонируйте репозиторий:**
```bash
git clone <repository-url>
cd safety-violations-app
```

2. **Создайте базу данных PostgreSQL:**
```sql
CREATE DATABASE safety_violations_db;
```

3. **Настройте подключение к БД** в `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/safety_violations_db
    username: postgres
    password: your_password
```

4. **Соберите и запустите приложение:**
```bash
mvn clean install
mvn spring-boot:run
```

5. **Откройте в браузере:**
- Приложение: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## 📁 Структура проекта

```
safety-violations-app/
├── src/
│   ├── main/
│   │   ├── java/com/osd/safety/
│   │   │   ├── config/          # Конфигурации (Security, WebSocket, CORS)
│   │   │   ├── controller/      # REST контроллеры
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA сущности
│   │   │   ├── exception/       # Обработка исключений
│   │   │   ├── repository/      # Spring Data репозитории
│   │   │   ├── security/        # JWT, фильтры, UserDetails
│   │   │   ├── service/         # Бизнес-логика
│   │   │   └── websocket/       # WebSocket контроллеры
│   │   └── resources/
│   │       ├── db/migration/    # Flyway миграции
│   │       ├── templates/       # Thymeleaf шаблоны
│   │       └── application.yml  # Конфигурация
│   └── test/                    # Тесты
└── pom.xml
```

## 👥 Роли пользователей

### Пользователь (USER)
- Просмотр услуг и новостей
- Подача заявок на услуги
- Сообщение о нарушениях безопасности
- Работа с чек-листами
- Отправка SOS-сигналов
- Отслеживание местоположения
- Таймеры задач с подтверждением безопасности

### Специалист (SPECIALIST)
- Все функции пользователя
- Обработка заявок
- Рассмотрение нарушений
- Мониторинг безопасности сотрудников
- Реагирование на SOS-сигналы

### Администратор (ADMIN)
- Полный доступ ко всем функциям
- Управление пользователями и ролями
- Управление услугами, новостями, FAQ
- Аналитика и отчеты
- Экспорт данных

## 🔐 API Endpoints

### Аутентификация
- `POST /api/auth/register` - Регистрация
- `POST /api/auth/login` - Вход
- `POST /api/auth/refresh` - Обновление токена

### Пользователи
- `GET /api/users/me` - Текущий пользователь
- `PUT /api/users/me` - Обновление профиля
- `GET /api/users` - Список пользователей (Admin)

### Нарушения
- `GET /api/violations` - Список нарушений
- `POST /api/violations` - Создать нарушение
- `GET /api/violations/categories` - Категории нарушений

### Безопасность (SHEQSY)
- `POST /api/locations` - Отправить местоположение
- `POST /api/sos` - Отправить SOS-сигнал
- `GET /api/sos/active` - Активные SOS
- `POST /api/timers` - Создать таймер задачи
- `PUT /api/timers/{id}/confirm` - Подтвердить безопасность

### WebSocket
- `/ws` - Точка подключения
- `/topic/sos` - Подписка на SOS-уведомления
- `/topic/location` - Подписка на обновления локации
- `/user/queue/messages` - Личные сообщения
- `/user/queue/notifications` - Уведомления

## 📊 База данных

### Основные таблицы
- `users` - Пользователи
- `roles` - Роли
- `services` - Услуги
- `service_requests` - Заявки
- `violations` - Нарушения
- `violation_categories` - Категории нарушений
- `checklists` - Чек-листы
- `checklist_items` - Пункты чек-листов

### SHEQSY таблицы
- `location_logs` - Логи геолокации
- `sos_alerts` - SOS-сигналы
- `task_timers` - Таймеры задач
- `safety_confirmations` - Подтверждения безопасности

## ⚙️ Конфигурация

### JWT настройки
```yaml
jwt:
  secret: YourSecretKey256BitsLong
  expiration: 86400000      # 24 часа
  refresh-expiration: 604800000  # 7 дней
```

### WebSocket
Приложение использует STOMP over SockJS для real-time коммуникации.

## 🧪 Тестирование

```bash
# Запуск всех тестов
mvn test

# Запуск с отчетом о покрытии
mvn test jacoco:report
```

## 📝 Swagger документация

После запуска приложения доступна по адресу:
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/v3/api-docs

## 🔧 Разработка

### Создание миграции
Создайте файл в `src/main/resources/db/migration/` с именем `V{version}__{description}.sql`

### Добавление новой сущности
1. Создайте Entity в `entity/`
2. Создайте Repository в `repository/`
3. Создайте DTO в `dto/`
4. Создайте Service в `service/`
5. Создайте Controller в `controller/`
6. Добавьте миграцию

## 📄 Лицензия

MIT License

## 👨‍💻 Авторы

Разработано в рамках курсового проекта.
