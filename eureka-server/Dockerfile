# Stage 1: Build Stage with Java 17 (matches build.gradle requirement)
FROM gradle:7.6-jdk17 AS builder

WORKDIR /app

# Copy Gradle wrapper files first for better caching
COPY gradlew gradlew.bat ./
COPY gradle/ gradle/
COPY build.gradle settings.gradle ./
COPY src/ src/

# Build using gradlew wrapper (more reliable than system gradle)
RUN chmod +x gradlew && ./gradlew clean build -x test --no-daemon

# Stage 2: Runtime Stage - minimal image
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="Loan Application Team"
LABEL version="1.0"
LABEL description="Eureka Server - Service Registry and Discovery"

WORKDIR /app

COPY --from=builder /app/build/libs/eureka-server-*.jar app.jar

EXPOSE 8761

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8761/eureka/apps || exit 1

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
