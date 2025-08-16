# Wiremit Backend Service

##  Overview

Wiremit Backend consists of two microservices:

1. **Auth Service** (Port 8081) - User authentication and JWT token management
2. **Forex Service** (Port 8082) - Forex rate aggregation from multiple APIs


## Technology Stack

- **Java 21** with modern features (var, records, text blocks)
- **Spring Boot 3.4.8** with Spring Security
- **Lombok** for boilerplate reduction
- **JWT** for stateless authentication
- **Feign Client** for service-to-service communication
- **Swagger/OpenAPI** for API documentation
- **MySQL** for data persistence
- **Docker** for containerization
- **Resilience4j** for circuit breaker patterns


## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd wiremitbackendservices
```

###  Build and Run Services

#### Option A: Using Maven

```bash
# Terminal 1 - Auth Service
cd auth
mvn clean install
mvn spring-boot:run

# Terminal 2 - Forex Service
cd forexservice
mvn clean install
mvn spring-boot:run
```

#### Option B: Using Docker

```bash
# Build images
docker build -t auth-service:latest ./auth-service
docker build -t forex-service:latest ./forex-service

# Run with Docker Compose
docker-compose up -d
```

## API Endpoints

### Auth Service (Port 8081)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/signup` | User registration | No |
| POST | `/api/auth/login` | User authentication | No |
| GET | `/api/auth/me` | Get current user | Yes |
| GET | `/api/auth/validate` | Validate JWT token | Yes |

### Forex Service (Port 8082)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/forex/rates` | Get current rates | Yes |
| GET | `/api/forex/rates/{pair}` | Get specific currency pair | Yes |
| GET | `/api/forex/historical/rates` | Get historical rates | Yes |
| POST | `/api/forex/rates/refresh` | Manual refresh rates | Yes |
| GET | `/api/forex/supported-pairs` | Get supported pairs | No |

## Authentication Flow

### 1. User Registration

```bash
curl -X POST http://localhost:8081/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "john@example.com",
  "name": "John Doe",
  "expiresAt": "2024-01-16T10:30:00"
}
```

### 2. User Login

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

### 3. Access Protected Endpoints

```bash
curl -X GET http://localhost:8082/api/forex/rates \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

##  API Documentation

### Swagger UI

- **Forex Service**: http://localhost:8082/swagger-ui.html

### Testing with Swagger

1. **Open Forex Service Swagger**: http://localhost:8082/swagger-ui.html
2. **Get JWT Token**: 
   - Use Auth Service at http://localhost:8081/api/auth/login
   - Copy the `token` from response
3. **Authorize in Swagger**:
   - Click the **"Authorize"** button
   - Enter: `Bearer <your-token>`
   - Click **"Authorize"**
4. **Test Endpoints**: Now you can test all protected endpoints!

