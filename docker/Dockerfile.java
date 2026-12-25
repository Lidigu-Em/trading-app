# syntax=docker/dockerfile:1
FROM eclipse-temurin:21-jre-alpine
ARG SERVICE_DIR
WORKDIR /app
COPY ${SERVICE_DIR}/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
