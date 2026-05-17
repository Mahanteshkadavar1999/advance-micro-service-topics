# Loan Application Microservices

A comprehensive microservices-based loan application platform built with Spring Boot, Spring Cloud, and Docker. This system manages the complete loan lifecycle from user authentication and KYC verification through loan disbursement and repayment management.

## Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Services](#services)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Service Ports](#service-ports)
- [Database Configuration](#database-configuration)
- [Troubleshooting](#troubleshooting)
- [Project Structure](#project-structure)

## Project Overview

This loan application platform is built using a microservices architecture, enabling scalability, independent deployment, and modular development. The system orchestrates multiple services to handle authentication, user profiling, KYC (Know Your Customer) verification, loan processing, and repayment management.

### Key Features

- **User Authentication**: JWT-based authentication with OTP verification
- **User Profiling**: Manage user personal and financial information
- **KYC Verification**: Automated KYC process with PAN and Aadhaar verification
- **Loan Management**: End-to-end loan creation, processing, and approval workflow
- **Repayment Processing**: Integrated payment processing with Razorpay
- **Service Discovery**: Eureka-based service registry for dynamic service location
- **API Gateway**: Centralized routing with authentication filters and rate limiting
- **Caching**: Redis-based caching for improved performance
- **Database Isolation**: Separate MySQL databases for each service (Database per Service pattern)

## Architecture

\\\
┌─────────────────────────────────────────────────────────────────┐
│                        API Gateway (8080)                       │
│                  (Spring Cloud Gateway)                         │
└────────┬────────────┬─────────────┬──────────────┬──────────────┘
         │            │             │              │
    ┌────▼──┐  ┌─────▼──┐  ┌──────▼─┐  ┌───────▼──┐
    │ Auth  │  │Profile │  │  KYC   │  │  Loan    │
    │(8081) │  │(8082)  │  │(8083)  │  │(8084)    │
    └────┬──┘  └────┬───┘  └────┬───┘  └────┬─────┘
         │         │            │          │
         ├─────────┼────────────┼──────────┤
         │      ┌──▼────────────▼─┐        │
         │      │   Repayment    │        │
         │      │    (8085)      │        │
         │      └────────────────┘        │
         │                                │
    ┌────▼────────────────────────────────▼───┐
    │      Service Registry (Eureka)          │
    │          Server (8761)                   │
    └────────────────┬───────────────────────┘
         ┌───────────┼───────────┐
         │           │           │
    ┌────▼──┐   ┌────▼──┐   ┌───▼──┐
    │ MySQL │   │ Redis │   │Docker│
    │(3306) │   │(6379) │   │      │
    └───────┘   └───────┘   └──────┘
\\\

## Services

### 1. **Eureka Server** (Port: 8761)
- **Purpose**: Service registry and discovery
- **Role**: Maintains a registry of all running services
- **URL**: \http://localhost:8761\
- **Dependencies**: None

### 2. **Auth Service** (Port: 8081)
- **Purpose**: User authentication and authorization
- **Key Features**:
  - User registration and login
  - JWT token generation (24-hour expiration)
  - JWT refresh token (7-day expiration)
  - OTP-based verification (5-minute expiry)
  - Logout functionality
- **Database**: \loan_auth_db\
- **Swagger UI**: \http://localhost:8081/swagger-ui.html\
- **Dependencies**: Eureka Server, MySQL, Redis

### 3. **Profiling Service** (Port: 8082)
- **Purpose**: User profile management
- **Key Features**:
  - Store and retrieve user personal information
  - Financial profile management
  - User document storage
  - Profile validation
- **Database**: \loan_profiling_db\
- **Swagger UI**: \http://localhost:8082/swagger-ui.html\
- **Dependencies**: Eureka Server, MySQL, Auth Service

### 4. **KYC Service** (Port: 8083)
- **Purpose**: Know Your Customer verification
- **Key Features**:
  - PAN verification
  - Aadhaar verification
  - Identity verification
  - Document validation
  - KYC status tracking
- **Database**: \loan_kyc_db\
- **Swagger UI**: \http://localhost:8083/swagger-ui.html\
- **External Integration**: KYC provider (sandbox: \https://kyc-sandbox.example.com\)
- **Dependencies**: Eureka Server, MySQL, Profiling Service

### 5. **Loan Service** (Port: 8084)
- **Purpose**: Loan application and management
- **Key Features**:
  - Loan application creation
  - Loan eligibility assessment
  - Loan approval workflow
  - E-sign integration for loan documents
  - Loan disbursement processing
  - Interest calculation
- **Database**: \loan_onboarding_db\
- **Swagger UI**: \http://localhost:8084/swagger-ui.html\
- **External Integration**: E-sign provider and Payment provider (sandbox URLs configured)
- **Dependencies**: Eureka Server, MySQL, Auth Service, KYC Service, Profiling Service

### 6. **Repayment Service** (Port: 8085)
- **Purpose**: Loan repayment management
- **Key Features**:
  - EMI calculation
  - Payment processing via Razorpay
  - Payment tracking
  - Default management
  - Payment reconciliation
  - Webhook handling for payment updates
- **Database**: \loan_repayment_db\
- **Swagger UI**: \http://localhost:8085/swagger-ui.html\
- **External Integration**: Razorpay (Sandbox credentials configured)
- **Dependencies**: Eureka Server, MySQL, Loan Service

### 7. **API Gateway** (Port: 8080)
- **Purpose**: Centralized API routing and management
- **Key Features**:
  - Request routing to appropriate services
  - JWT authentication filter
  - Rate limiting (10 requests/sec, 20 burst for auth)
  - CORS configuration
  - Request/Response transformation
- **Routes**:
  - \/api/v1/auth/**\ → Auth Service (with rate limiting)
  - \/api/v1/profile/**\ → Profiling Service (authenticated)
  - \/api/v1/kyc/**\ → KYC Service (authenticated)
  - \/api/v1/loan/**\ → Loan Service (authenticated)
  - \/api/v1/repayment/**\ → Repayment Service (authenticated)
- **Swagger UI**: \http://localhost:8080/swagger-ui.html\
- **Dependencies**: Eureka Server, Redis, all microservices

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Runtime** | Java | 17 (Recommended) |
| **Framework** | Spring Boot | 2.7.18 |
| **Cloud** | Spring Cloud | 2021.0.9 |
| **Service Discovery** | Netflix Eureka | Included in Spring Cloud |
| **API Gateway** | Spring Cloud Gateway | Included in Spring Cloud |
| **HTTP Client** | Spring Cloud OpenFeign | Included in Spring Cloud |
| **Security** | Spring Security & JWT | JJWT 0.12.5 |
| **Database** | MySQL | 8.0 |
| **Cache** | Redis | 7-alpine |
| **API Documentation** | SpringDoc OpenAPI | 2.4.0 |
| **Build Tool** | Gradle | 8.5 |
| **Containerization** | Docker & Docker Compose | Latest |
| **ORM** | Hibernate/JPA | Included |

## Prerequisites

Before setting up the project, ensure you have the following installed:

- **Java Development Kit (JDK)**: Java 17 or higher
  \\\ash
  java -version
  \\\
- **Gradle**: 8.5 or higher
  \\\ash
  gradle --version
  \\\
- **Docker**: Latest version
  \\\ash
  docker --version
  \\\
- **Docker Compose**: Latest version
  \\\ash
  docker-compose --version
  \\\
- **MySQL Server**: 8.0 or higher (if running locally without Docker)
- **Redis**: 7.0 or higher (if running locally without Docker)
- **Git**: For cloning the repository

### System Requirements

- **RAM**: Minimum 4GB (8GB recommended for all services + databases)
- **Disk Space**: 5GB for Docker images and application builds
- **Ports Available**: 8080, 8081, 8082, 8083, 8084, 8085, 8761, 3306, 6379

## Installation & Setup

### Option 1: Docker Compose Setup (Recommended)

This is the quickest way to get all services running together with minimal configuration.

#### Step 1: Clone the Repository

\\\ash
git clone <repository-url>
cd loanapplication
\\\

#### Step 2: Build All Services

\\\ash
docker-compose build
\\\

This command will:
- Build the Eureka Server image
- Build all microservice images (Auth, Profiling, KYC, Loan, Repayment)
- Build the API Gateway image
- Note: MySQL and Redis are pulled from Docker Hub (not built)

**Build Time**: Approximately 5-10 minutes depending on internet speed and system resources

#### Step 3: Start All Services

\\\ash
docker-compose up -d
\\\

This command will:
- Start the MySQL database
- Start the Redis cache
- Start the Eureka Server
- Start all microservices
- Start the API Gateway

#### Step 4: Verify Services are Running

\\\ash
docker-compose ps
\\\

Expected output (all services should be \Up\):
\\\
NAME               STATUS
eureka-server      Up 2 minutes
auth-service       Up 2 minutes
profiling-service  Up 2 minutes
kyc-service        Up 2 minutes
loan-service       Up 2 minutes
repayment-service  Up 2 minutes
api-gateway        Up 2 minutes
mysql-db           Up 2 minutes
redis              Up 2 minutes
\\\

#### Step 5: Check Service Health

- Eureka Dashboard: \http://localhost:8761\
  - Verify all instances are registered (should show 7 instances after 30 seconds)
- API Gateway: \http://localhost:8080/swagger-ui.html\

#### Step 6: Stopping Services

\\\ash
# Stop all services but keep volumes
docker-compose down

# Stop all services and remove volumes (clears all data)
docker-compose down -v
\\\

### Option 2: Local Development Setup

If you prefer to run services locally without Docker:

#### Step 1: Clone the Repository

\\\ash
git clone <repository-url>
cd loanapplication
\\\

#### Step 2: Start Infrastructure (MySQL & Redis)

**Using Docker** (recommended):
\\\ash
docker run -d --name mysql-loan -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:8.0
docker run -d --name redis-loan -p 6379:6379 redis:7-alpine
\\\

**Using Local Installation**: Ensure MySQL and Redis are installed and running on default ports.

#### Step 3: Build All Services

\\\ash
# Build Eureka Server
cd eureka-server
./gradlew clean build -x test
cd ..

# Build each service
for service in auth profiling kyc loan repayment apigateway; do
  cd \
  ./gradlew clean build -x test
  cd ..
done
\\\

#### Step 4: Start Services in Order

**Terminal 1: Start Eureka Server**
\\\ash
cd eureka-server
./gradlew bootRun
\\\

**Wait 10 seconds, then in Terminal 2-8, start other services (order doesn't matter after Eureka):**

\\\ash
# Terminal 2: Auth Service
cd auth && ./gradlew bootRun

# Terminal 3: Profiling Service
cd profiling && ./gradlew bootRun

# Terminal 4: KYC Service
cd kyc && ./gradlew bootRun

# Terminal 5: Loan Service
cd loan && ./gradlew bootRun

# Terminal 6: Repayment Service
cd repayment && ./gradlew bootRun

# Terminal 7: API Gateway
cd apigateway && ./gradlew bootRun
\\\

## Running the Application

### Using Docker Compose (Easiest)

\\\ash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# View logs for specific service
docker-compose logs -f auth-service

# Stop all services
docker-compose down
\\\

### Using Individual Services (Local Development)

Each service can be started independently with:
\\\ash
cd <service-directory>
./gradlew bootRun
\\\

**Important**: Always start Eureka Server first. Other services will wait for it to register.

## API Documentation

### Accessing Swagger UI

Each service has an interactive API documentation available via Swagger UI:

| Service | URL |
|---------|-----|
| API Gateway | \http://localhost:8080/swagger-ui.html\ |
| Auth Service | \http://localhost:8081/swagger-ui.html\ |
| Profiling Service | \http://localhost:8082/swagger-ui.html\ |
| KYC Service | \http://localhost:8083/swagger-ui.html\ |
| Loan Service | \http://localhost:8084/swagger-ui.html\ |
| Repayment Service | \http://localhost:8085/swagger-ui.html\ |

### OpenAPI JSON Specification

For programmatic access to API specifications:

| Service | URL |
|---------|-----|
| API Gateway | \http://localhost:8080/api-docs\ |
| Auth Service | \http://localhost:8081/api-docs\ |
| Profiling Service | \http://localhost:8082/api-docs\ |
| KYC Service | \http://localhost:8083/api-docs\ |
| Loan Service | \http://localhost:8084/api-docs\ |
| Repayment Service | \http://localhost:8085/api-docs\ |

### Sample API Calls

#### 1. User Registration & Login

**Register User:**
\\\ash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "9876543210",
    "email": "user@example.com",
    "password": "securePassword123"
  }'
\\\

**Send OTP:**
\\\ash
curl -X POST http://localhost:8080/api/v1/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "9876543210"
  }'
\\\

**Verify OTP & Get Tokens:**
\\\ash
curl -X POST http://localhost:8080/api/v1/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "9876543210",
    "otp": "123456"
  }'
\\\

Response:
\\\json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 86400000
}
\\\

#### 2. Update User Profile

\\\ash
curl -X POST http://localhost:8080/api/v1/profile/update \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access-token>" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-15",
    "gender": "M",
    "address": "123 Main St, City, State 12345"
  }'
\\\

#### 3. Start KYC Process

\\\ash
curl -X POST http://localhost:8080/api/v1/kyc/verify \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access-token>" \
  -d '{
    "panNumber": "ABCDE1234F",
    "aadhaarNumber": "123456789012",
    "documentType": "PAN"
  }'
\\\

#### 4. Create Loan Application

\\\ash
curl -X POST http://localhost:8080/api/v1/loan/apply \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access-token>" \
  -d '{
    "loanAmount": 500000,
    "loanTenure": 60,
    "loanType": "PERSONAL",
    "purpose": "Home renovation"
  }'
\\\

#### 5. Process Payment

\\\ash
curl -X POST http://localhost:8080/api/v1/repayment/pay \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access-token>" \
  -d '{
    "loanId": "LOAN123456",
    "amount": 15000,
    "paymentMethod": "CARD"
  }'
\\\

## Service Ports

| Service | Port | Database Port | Purpose |
|---------|------|-----------------|---------|
| Eureka Server | 8761 | - | Service Registry & Discovery |
| Auth Service | 8081 | 3306 | Authentication & Authorization |
| Profiling Service | 8082 | 3306 | User Profile Management |
| KYC Service | 8083 | 3306 | Identity Verification |
| Loan Service | 8084 | 3306 | Loan Management |
| Repayment Service | 8085 | 3306 | Payment Processing |
| API Gateway | 8080 | - | Centralized API Routing |
| MySQL | 3306 | - | Data Storage |
| Redis | 6379 | - | Caching & Session Storage |

## Database Configuration

### MySQL Databases

Each service has its own dedicated database (Database per Service pattern):

| Service | Database Name | Connection String (Docker) |
|---------|---------------|-----------------------------|
| Auth | \loan_auth_db\ | \jdbc:mysql://mysql-db:3306/loan_auth_db\ |
| Profiling | \loan_profiling_db\ | \jdbc:mysql://mysql-db:3306/loan_profiling_db\ |
| KYC | \loan_kyc_db\ | \jdbc:mysql://mysql-db:3306/loan_kyc_db\ |
| Loan | \loan_onboarding_db\ | \jdbc:mysql://mysql-db:3306/loan_onboarding_db\ |
| Repayment | \loan_repayment_db\ | \jdbc:mysql://mysql-db:3306/loan_repayment_db\ |

**Default Credentials** (for local development):
- Username: \oot\
- Password: \oot\

### Database Creation

Databases are automatically created when services start due to \spring.jpa.hibernate.ddl-auto: update\ configuration.

### Connecting to MySQL

**Using Docker:**
\\\ash
docker exec -it mysql-database mysql -u root -proot_password
\\\

**Using MySQL CLI (local):**
\\\ash
mysql -u root -p root
\\\

**View Database Size:**
\\\sql
SELECT table_schema, ROUND(SUM(data_length + index_length) / 1024 / 1024, 2) AS size_mb
FROM information_schema.tables
WHERE table_schema IN ('loan_auth_db', 'loan_profiling_db', 'loan_kyc_db', 'loan_onboarding_db', 'loan_repayment_db')
GROUP BY table_schema;
\\\

## Configuration Management

### Environment Variables (Docker)

Services are configured via environment variables in \docker-compose.yml\:

| Variable | Value | Purpose |
|----------|-------|---------|
| \EUREKA_CLIENT_SERVICEURL_DEFAULTZONE\ | \http://eureka-server:8761/eureka/\ | Eureka service discovery URL |
| \SPRING_DATASOURCE_URL\ | Service-specific DB URL | Database connection |
| \SPRING_REDIS_HOST\ | \edis\ | Redis host for caching |

### Application Properties

Each service has its own \pplication.yaml\ configuration file in \src/main/resources/\:

Example structure:
\\\yaml
server:
  port: 8081

spring:
  application:
    name: auth-service
  datasource:
    url: jdbc:mysql://localhost:3306/loan_auth_db
    username: root
    password: root

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
\\\

### External Service Configuration

#### KYC Service
- **Provider**: KYC Verification API (Sandbox)
- **Base URL**: \https://kyc-sandbox.example.com/api\
- **Test API Key**: \	est_kyc_key_sandbox_12345\

#### Loan Service - E-Sign
- **Provider**: E-Sign API (Sandbox)
- **Base URL**: \https://esign-sandbox.example.com/api\
- **Test API Key**: \	est_esign_key_sandbox_abc123\

#### Loan Service - Disbursal
- **Provider**: Payment Provider (Sandbox)
- **Base URL**: \https://payment-sandbox.example.com/api\
- **Test API Key**: \	est_disbursal_key_sandbox_xyz789\

#### Repayment Service - Razorpay
- **Key ID**: \zp_test_1234567890ABCD\
- **Key Secret**: \	est_secret_razorpay_abcde12345\
- **Base URL**: \https://api.razorpay.com/v1\
- **Webhook Secret**: \whsec_test_razorpay_xyz\

**Note**: Replace sandbox credentials with production values before deploying to production.

## Troubleshooting

### Common Issues & Solutions

#### 1. Services Not Registering with Eureka

**Problem**: Eureka dashboard shows no instances registered.

**Solution**:
- Verify Eureka Server is running: \curl http://localhost:8761\
- Check service logs for connection errors: \docker-compose logs eureka-server\
- Ensure network connectivity (for Docker): Services are on the same \microservices-network\
- Wait 30 seconds after starting services (initial registration delay)

#### 2. "Connection Refused" Errors

**Problem**: Services can't connect to each other or databases.

**Solution**:
- Verify all services are running: \docker-compose ps\
- Check MySQL is running: \docker-compose logs mysql-db\
- Check Redis is running: \docker-compose logs redis\
- For local development: Verify MySQL/Redis are running locally
- Check firewall settings for port access

#### 3. Database Connection Failures

**Problem**: \java.sql.SQLException: Unable to load MySQL driver\

**Solution**:
- Verify MySQL container is running: \docker ps | grep mysql\
- Check Docker network: \docker network ls\
- Test MySQL connection:
  \\\ash
  docker exec mysql-database mysql -u root -proot_password -e "SELECT 1;"
  \\\
- Verify connection string in \pplication.yaml\

#### 4. Build Failures

**Problem**: \gradle build\ fails with dependency errors.

**Solution**:
- Clean build artifacts: \./gradlew clean\
- Update dependencies: \./gradlew dependencies --refresh-dependencies\
- Check Java version: \java -version\ (should be 17+)
- Clear Gradle cache: \m -rf ~/.gradle/caches\
- Re-build: \./gradlew build\

#### 5. Docker Build Timeout

**Problem**: Docker build stops with "context canceled" error.

**Solution**:
- Increase Docker memory: Docker Desktop → Preferences → Resources (set to 4-6GB)
- Rebuild with increased build context timeout:
  \\\ash
  docker-compose build --build-arg BUILDKIT_CONTEXT_KEEP_GIT_DIR=1
  \\\
- Use local builds instead: \./gradlew build\ then \docker build\

#### 6. Swagger UI Not Loading

**Problem**: Accessing \http://localhost:8081/swagger-ui.html\ shows 404.

**Solution**:
- Verify service is running: \docker-compose ps auth-service\
- Check logs: \docker-compose logs auth-service\
- Try direct API docs: \curl http://localhost:8081/api-docs\
- Wait 30 seconds after startup (Spring initialization time)
- Check port is not blocked: \
etstat -an | grep 8081\ (Windows) or \lsof -i :8081\ (Mac/Linux)

#### 7. Redis Connection Issues

**Problem**: \ERR Protocol error: invalid multibulk length\

**Solution**:
- Restart Redis: \docker-compose restart redis\
- Check Redis is running: \docker-compose logs redis\
- Flush Redis data: \docker exec redis-cache redis-cli FLUSHALL\
- Increase Redis memory if needed

#### 8. JWT Token Validation Fails

**Problem**: API Gateway rejects requests with "Invalid Token".

**Solution**:
- Get fresh token from auth service
- Verify token hasn't expired (24-hour TTL)
- Use token in Authorization header: \Authorization: Bearer <token>\
- Check JWT secret configuration in auth service
- Ensure API Gateway has same JWT secret as Auth Service

#### 9. Out of Memory Errors

**Problem**: \java.lang.OutOfMemoryError: Java heap space\

**Solution**:
- Increase heap size for services:
  \\\ash
  export _JAVA_OPTIONS="-Xmx1024m -Xms512m"
  ./gradlew bootRun
  \\\
- Or in Docker, update \docker-compose.yml\:
  \\\yaml
  environment:
    - JAVA_OPTS=-Xmx1024m -Xms512m
  \\\

#### 10. Checking Service Health

**Verify All Services**:
\\\ash
# Check Docker containers
docker-compose ps

# Check Eureka registration
curl http://localhost:8761/eureka/apps

# Check individual service health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8085/actuator/health

# View logs
docker-compose logs --tail=50
docker-compose logs -f <service-name>
\\\

### Debug Mode

Enable debug logging by updating \pplication.yaml\:

\\\yaml
logging:
  level:
    root: INFO
    com.mk: DEBUG
    org.springframework.cloud: DEBUG
    org.springframework.security: DEBUG
\\\

## Project Structure

\\\
loanapplication/
├── docker-compose.yml                 # Docker Compose configuration
├── eureka-server/                     # Service Registry
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/mk/eureka_server/
│   │   │   │       └── EurekaServerApplication.java
│   │   │   └── resources/
│   │   │       └── application.yaml
│   │   └── test/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
├── auth/                              # Authentication Service
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/mk/auth/
│   │   │   │       ├── AuthApplication.java
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── entity/
│   │   │   │       ├── repository/
│   │   │   │       └── config/
│   │   │   └── resources/
│   │   │       └── application.yaml
│   │   └── test/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
├── profiling/                         # User Profiling Service
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
├── kyc/                               # KYC Verification Service
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
├── loan/                              # Loan Management Service
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
├── repayment/                         # Repayment Service
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile
│   └── gradlew
│
└── apigateway/                        # API Gateway
    ├── src/
    ├── build.gradle
    ├── Dockerfile
    └── gradlew
\\\

## Key Features & Workflows

### 1. User Registration & Authentication Flow

\\\
User Registration
    ↓
Send OTP to Phone
    ↓
Verify OTP
    ↓
Generate JWT Token
    ↓
Store in Redis Cache
    ↓
Return to Client
\\\

### 2. Loan Application Flow

\\\
Create Loan Application
    ↓
KYC Verification (Parallel)
    ↓
Profile Check
    ↓
Eligibility Assessment
    ↓
Document E-Sign
    ↓
Loan Approval
    ↓
Disbursal Processing
    ↓
EMI Schedule Creation
\\\

### 3. Repayment Flow

\\\
Payment Initiation (Razorpay)
    ↓
Payment Processing
    ↓
Webhook Notification
    ↓
Payment Reconciliation
    ↓
EMI Update
    ↓
Default Management (if applicable)
\\\

## Production Considerations

Before deploying to production:

1. **Update Credentials**:
   - Change all test API keys with production keys
   - Update JWT secret with a strong, unique value
   - Change database passwords

2. **Security**:
   - Enable HTTPS/TLS for all services
   - Implement request signing for webhook validation
   - Enable CORS restrictions (currently allows all origins)
   - Implement rate limiting with proper limits

3. **Monitoring**:
   - Integrate with monitoring tool (Prometheus, New Relic, DataDog)
   - Set up centralized logging (ELK Stack, Splunk)
   - Configure alerts for service failures

4. **Scaling**:
   - Use Kubernetes for orchestration instead of Docker Compose
   - Implement horizontal scaling for services
   - Use managed database services (AWS RDS, Azure Database)
   - Use managed cache services (AWS ElastiCache, Azure Cache)

5. **Performance**:
   - Enable query optimization in JPA
   - Implement database indexing
   - Configure connection pooling
   - Optimize Redis expiration policies

6. **Compliance**:
   - Ensure PCI-DSS compliance for payment processing
   - Implement data encryption at rest and in transit
   - Set up audit logging for regulatory compliance
   - Regular security audits and penetration testing

## Contributing

When adding new services or modifying existing ones:

1. Follow the existing project structure
2. Add comprehensive Swagger documentation
3. Update \docker-compose.yml\ with new service configuration
4. Update this README with new service details
5. Ensure backward compatibility with existing services
6. Add error handling and logging

## Support & Documentation

- **Swagger UI**: Available on each service for interactive API documentation
- **Spring Cloud Documentation**: https://spring.io/projects/spring-cloud
- **Eureka Documentation**: https://github.com/Netflix/eureka/wiki
- **Spring Gateway Documentation**: https://spring.io/projects/spring-cloud-gateway

## License

This project is licensed under the MIT License - see the LICENSE file for details.

---

**Last Updated**: May 17, 2026
**Maintainer**: Loan Application Team
**Version**: 1.0.0
