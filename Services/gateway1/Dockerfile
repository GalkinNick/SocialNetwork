# Multi-stage build для оптимизации размера образа

# Этап 1: Сборка приложения
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Копируем файлы зависимостей для кеширования
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код и собираем приложение
COPY src ./src
RUN mvn clean package -DskipTests

# Этап 2: Запуск приложения
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Создаём пользователя для безопасности
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Копируем JAR файл из этапа сборки
COPY --from=builder /app/target/*.jar app.jar

# Устанавливаем владельца
RUN chown -R appuser:appgroup /app

USER appuser

# Порт приложения
EXPOSE 8084

# Healthcheck
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8084/actuator/health || exit 1

# Запуск приложения с оптимизированными параметрами JVM
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]


