# Multi-stage build for the Account Service.
# Stage 1: build the executable jar.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# Stage 2: minimal runtime image.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/account-service-*.jar app.jar
EXPOSE 8080
RUN useradd --system appuser
USER appuser
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
