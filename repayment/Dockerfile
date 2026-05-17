# Stage 1: Build stage — use a Gradle image that includes JDK 21 to match build.gradle toolchain
FROM gradle:8.7-jdk21 AS builder

WORKDIR /app

# Copy Gradle wrapper and build files first (caching)
COPY gradlew gradlew.bat ./
COPY gradle/ gradle/
COPY build.gradle settings.gradle ./

# Copy source and resources
COPY src/ src/

# Ensure wrapper is executable and build (skip tests to speed up & avoid test-related failures)
RUN chmod +x gradlew && ./gradlew clean bootJar -x test --no-daemon

# Stage 2: Small runtime image with Java 21 JRE
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="Loan Application Team"
LABEL version="1.0"
LABEL description="Repayment Service - Loan Repayment Processing"

WORKDIR /app

# Copy the produced jar from builder stage
COPY --from=builder /app/build/libs/*repayment*.jar app.jar

# Expose the service port configured in application.yaml (default 8085)
EXPOSE 8085

# Optional healthcheck (requires /actuator/health to exist)
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8085/actuator/health || exit 1

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
