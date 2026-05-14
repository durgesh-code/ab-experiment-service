# Multi-stage build for lightweight production image

# ---- Build Stage ----
FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /app

# Install Maven wrapper
COPY mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml ./

# Download dependencies (cached layer)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copy source code and build
COPY src/ ./src/
RUN ./mvnw package -DskipTests -B

# ---- Runtime Stage ----
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/ab-experiment-service-0.0.1-SNAPSHOT.jar app.jar

# Run as non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]