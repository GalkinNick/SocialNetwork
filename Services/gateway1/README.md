# Gateway Microservice

API Gateway для социальной сети, построенный на Spring Cloud Gateway.

## 📋 Описание

Микросервис Gateway является единой точкой входа для всех клиентских запросов к backend-сервисам социальной сети. Он обеспечивает маршрутизацию запросов, балансировку нагрузки и интеграцию с Eureka Service Discovery.

## 🔄 Как работает Gateway

```
┌──────────────┐      ┌─────────────┐      ┌──────────────────────────┐
│   Frontend   │─────▶│   Gateway   │─────▶│    Микросервисы          │
│  (React/Vue) │      │   :8084     │      │                          │
│              │      │             │      │  ┌─────────────────────┐ │
│  /api/v1/... │      │  Роутинг    │      │  │ AUTH-SERVICE :8081  │ │
│              │      │  + Load     │      │  │ USER-SERVICE :8082  │ │
│              │      │  Balancing  │      │  │ DIALOG-SERVICE :8083│ │
└──────────────┘      └──────┬──────┘      │  │ POST-SERVICE :8085  │ │
                             │            │  └─────────────────────┘ │
                             │            └──────────────────────────┘
                             │
                             ▼
                      ┌─────────────┐
                      │   Eureka    │  ◀── Все сервисы регистрируются
                      │   Server    │      и Gateway узнаёт их адреса
                      │   :8761     │
                      └─────────────┘
```

### Принцип работы:

1. **Frontend** отправляет запрос на Gateway (например `POST http://gateway:8084/api/v1/auth/login`)
2. **Gateway** смотрит на путь запроса и находит подходящий маршрут
3. **Gateway** запрашивает у **Eureka** адрес сервиса `AUTH-SERVICE`
4. **Eureka** возвращает список инстансов сервиса (может быть несколько для балансировки)
5. **Gateway** перенаправляет запрос на один из инстансов
6. Ответ возвращается обратно клиенту

## 🛠 Технологии

- **Java 21**
- **Spring Boot 3.3.6**
- **Spring Cloud Gateway**
- **Spring Cloud Netflix Eureka Client**
- **Maven**

## 📦 Требования

- JDK 21+
- Maven 3.8+
- Eureka Server (для service discovery)

## 🚀 Запуск

### Локальный запуск

```bash
# Сборка проекта
./mvnw clean package

# Запуск приложения
./mvnw spring-boot:run
```

### Запуск через Docker

```bash
# Сборка Docker образа
docker build -t mc-gateway:latest .

# Запуск контейнера
docker run -d \
  --name mc-gateway \
  -p 8084:8084 \
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka:8761/eureka \
  mc-gateway:latest
```

## ⚙️ Конфигурация

### Основные параметры (application.yml)

| Параметр | Описание | Значение по умолчанию |
|----------|----------|----------------------|
| `server.port` | Порт сервера | `8084` |
| `spring.application.name` | Имя сервиса | `gateway` |
| `eureka.client.serviceUrl.defaultZone` | URL Eureka Server | `http://localhost:8761/eureka` |

### Переменные окружения

| Переменная | Описание |
|------------|----------|
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | URL Eureka Server |
| `SERVER_PORT` | Порт сервера |

## 🔀 Маршрутизация

### Текущие маршруты

Gateway настроен для маршрутизации запросов к следующим сервисам:

| Путь | Сервис | Описание |
|------|--------|----------|
| `/api/v1/auth/**` | AUTH-SERVICE | Аутентификация и авторизация |
| `/api/v1/users/**` | USER-SERVICE | Профили пользователей |
| `/api/v1/dialogs/**` | DIALOG-SERVICE | Личные сообщения |
| `/api/v1/posts/**` | POST-SERVICE | Посты/публикации |
| `/api/v1/friends/**` | FRIEND-SERVICE | Друзья и подписки |
| `/api/v1/notifications/**` | NOTIFICATION-SERVICE | Уведомления |

### Примеры запросов

```bash
# Запрос на авторизацию → перенаправляется на AUTH-SERVICE
curl http://localhost:8084/api/v1/auth/login -X POST -d '{"email":"test@test.com"}'

# Получить профиль → перенаправляется на USER-SERVICE  
curl http://localhost:8084/api/v1/users/123

# Получить диалоги → перенаправляется на DIALOG-SERVICE
curl http://localhost:8084/api/v1/dialogs
```

### Добавление нового маршрута

Для добавления нового маршрута отредактируйте `application.yml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: new-service-route          # Уникальный ID маршрута
          uri: lb://SERVICE-NAME         # lb:// = load balanced через Eureka
          predicates:
            - Path=/api/v1/new-path/**   # Путь для перехвата
          filters:
            - StripPrefix=0              # 0 = не удалять части пути
```

## ⚙️ Настройка микросервисов для работы с Gateway

### Что нужно настроить на стороне каждого микросервиса:

**1. Добавить зависимость Eureka Client в `pom.xml`:**

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**2. Настроить `application.yml`:**

```yaml
spring:
  application:
    name: auth-service    # ← ЭТО ИМЯ используется в Gateway для маршрутизации!
                          #   В Gateway указываем: uri: lb://AUTH-SERVICE

server:
  port: 8081

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka
  instance:
    prefer-ip-address: true
```

**3. (Опционально) Добавить аннотацию `@EnableDiscoveryClient`:**

```java
@SpringBootApplication
@EnableDiscoveryClient  // В Spring Boot 3.x обычно не требуется
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
```

### Важно! Соответствие имён:

| В микросервисе (`spring.application.name`) | В Gateway (`uri`) |
|-------------------------------------------|-------------------|
| `auth-service` | `lb://AUTH-SERVICE` |
| `user-service` | `lb://USER-SERVICE` |
| `dialog-service` | `lb://DIALOG-SERVICE` |

> ⚠️ Имя сервиса в Eureka автоматически преобразуется в UPPER-CASE

## 🔍 Отладка маршрутизации

### Посмотреть все зарегистрированные маршруты:

```bash
curl http://localhost:8084/actuator/gateway/routes | jq
```

### Посмотреть сервисы в Eureka:

Откройте в браузере: `http://localhost:8761`

### Включен DEBUG логирование:

В `application.yml` уже настроено:
```yaml
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
```

Это покажет в логах какой маршрут выбран для каждого запроса.

## 🏗 Архитектура

```
┌─────────────┐     ┌─────────────┐     ┌──────────────────┐
│   Client    │────▶│   Gateway   │────▶│  Microservices   │
│  (Frontend) │     │  :8084      │     │                  │
└─────────────┘     └──────┬──────┘     │  - Auth Service  │
                          │            │  - Dialog Service│
                          │            │  - User Service  │
                          ▼            │  - ...           │
                   ┌─────────────┐     └──────────────────┘
                   │   Eureka    │
                   │   Server    │
                   │   :8761     │
                   └─────────────┘
```

## 📁 Структура проекта

```
gateway/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/gateway/
│   │   │       └── GatewayApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/example/gateway/
│               └── GatewayApplicationTests.java
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🧪 Тестирование

```bash
# Запуск тестов
./mvnw test

# Запуск тестов с отчётом о покрытии
./mvnw test jacoco:report
```

## 🐳 Docker

### Сборка образа

```bash
docker build -t mc-gateway:latest .
```

### Docker Compose (пример)

```yaml
version: '3.8'
services:
  gateway:
    image: mc-gateway:latest
    ports:
      - "8084:8084"
    environment:
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka:8761/eureka
    depends_on:
      - eureka
    networks:
      - social-network
```

## 📊 Мониторинг

Для мониторинга рекомендуется добавить Spring Boot Actuator:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Эндпоинты:
- `/actuator/health` - состояние сервиса
- `/actuator/info` - информация о сервисе
- `/actuator/metrics` - метрики

## 👥 Команда

Микросервис разработан в рамках проекта социальной сети.

## 📝 Лицензия

Проприетарная лицензия. Все права защищены.

