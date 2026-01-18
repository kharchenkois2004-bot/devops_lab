# Stage 1: Build
FROM maven:3.9.12-eclipse-temurin-21 AS build
WORKDIR /app

# Копируем только файлы зависимостей для кэширования
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код и собираем проект
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre
WORKDIR /app

# Устанавливаем переменные окружения
ENV SPRING_PROFILES_ACTIVE=prod
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=userdb
ENV DB_USERNAME=postgres
ENV DB_PASSWORD=postgres

# Создаем не-root пользователя для безопасности
RUN addgroup --system spring && adduser --system spring --ingroup spring
USER spring:spring

# Копируем JAR из stage сборки
COPY --from=build /app/target/*.jar app.jar

# Открываем порт
EXPOSE 8080

# Запуск приложения
ENTRYPOINT ["java", "-jar", "app.jar"]
