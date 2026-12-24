# syntax=docker/dockerfile:1
ARG SERVICE_DIR

FROM eclipse-temurin:21-jdk-alpine AS build
ARG SERVICE_DIR
WORKDIR /app
COPY ${SERVICE_DIR}/.mvn .mvn
COPY ${SERVICE_DIR}/mvnw ${SERVICE_DIR}/pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B
COPY ${SERVICE_DIR}/src ./src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
