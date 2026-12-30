# Multi-stage build for Render (Java 17 / Spring Boot)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline -DskipTests || true
COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd -m appuser && mkdir -p /app/uploads/posters && chown -R appuser /app
COPY --from=build /app/target/cini-ticket-1.0.0.jar app.jar
USER appuser
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"
EXPOSE 8080
# Render injects $PORT; application.properties reads server.port=${PORT:8080}
ENTRYPOINT ["java", "-jar", "app.jar"]
