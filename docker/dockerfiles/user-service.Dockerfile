# Multi-stage build for User Service
FROM maven:3.9.5-openjdk-17 AS build

WORKDIR /app

# Copy pom.xml and download dependencies
COPY backend/user-service/pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY backend/user-service/src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:17-jre-slim

WORKDIR /app

# Copy the built JAR file
COPY --from=build /app/target/user-service-1.0.0.jar app.jar

# Create non-root user
RUN addgroup --system javauser && adduser --system --ingroup javauser javauser
USER javauser

# Expose port
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"] 