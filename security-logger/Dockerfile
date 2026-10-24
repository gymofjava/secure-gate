# Stage 1 — Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

# Stage 2 — Run
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Logs will be mounted inside /logs/security via docker-compose
VOLUME /logs/security

EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]