# API Gateway

A comprehensive API Gateway for the Patient Management System built with Spring Cloud Gateway, providing centralized routing, authentication, rate limiting, circuit breaking, and cross-cutting concerns for all microservices.

## 🏗️ Architecture Overview

The API Gateway serves as the single entry point for all client requests, providing:

- **Centralized Routing**: Intelligent request routing to appropriate microservices
- **JWT Authentication**: Token-based authentication and authorization
- **Rate Limiting**: Request throttling and abuse prevention
- **Circuit Breaking**: Fault tolerance and service resilience
- **Load Balancing**: Distributed request handling
- **CORS Management**: Cross-origin resource sharing configuration
- **Request/Response Transformation**: Data format standardization

## 📁 Project Structure

```
api-gateway/
├── src/main/java/com/pm/gateway/
│   ├── ApiGatewayApplication.java              # Main Spring Boot application
│   ├── config/                                # Configuration classes
│   │   ├── GatewayConfig.java                 # Gateway routing configuration
│   │   └── SecurityConfig.java                # Security configuration
│   ├── controller/                            # REST controllers
│   │   ├── GatewayController.java             # Gateway management endpoints
│   │   └── FallbackController.java            # Circuit breaker fallback responses
│   ├── filter/                                # Gateway filters
│   │   ├── JwtAuthenticationFilter.java       # JWT authentication filter
│   │   └── RateLimitingFilter.java            # Rate limiting filter
│   ├── service/                               # Business logic services
│   │   ├── JwtService.java                    # JWT token validation
│   │   └── RateLimitingService.java           # Rate limiting logic
│   └── exception/                             # Exception handling
├── src/main/resources/                        # Configuration files
│   ├── application.yml                        # Main configuration
│   └── application-docker.yml                 # Docker configuration
├── src/test/                                  # Test classes
│   ├── java/com/pm/gateway/
│   │   ├── ApiGatewayApplicationTests.java
│   │   ├── controller/GatewayControllerTest.java
│   │   └── service/JwtServiceTest.java
│   └── resources/application-test.yml          # Test configuration
├── Dockerfile                                 # Docker image definition
├── docker-compose.yml                         # Docker compose setup
└── pom.xml                                    # Maven dependencies
```

## 🔧 Core Components Explained

### 1. **Main Application** (`ApiGatewayApplication.java`)
- **Purpose**: Spring Boot application entry point
- **Key Features**: 
  - Enables service discovery with Eureka
  - Configures reactive web environment
  - Starts the embedded Netty server

### 2. **Gateway Configuration** (`config/GatewayConfig.java`)
- **Route Definitions**: Maps incoming requests to backend services
- **Circuit Breaker**: Fault tolerance for each service
- **Load Balancing**: Distributes requests across service instances
- **Filter Chains**: Applies authentication, rate limiting, and other filters

### 3. **Security Configuration** (`config/SecurityConfig.java`)
- **JWT Validation**: Validates incoming JWT tokens
- **CORS Configuration**: Handles cross-origin requests
- **Public Endpoints**: Defines routes that don't require authentication
- **OAuth2 Resource Server**: JWT-based authentication

### 4. **JWT Authentication Filter** (`filter/JwtAuthenticationFilter.java`)
- **Token Extraction**: Extracts JWT from Authorization header
- **Token Validation**: Validates token signature and expiration
- **User Context**: Adds user information to request headers
- **Public Route Bypass**: Skips authentication for public endpoints

### 5. **Rate Limiting Filter** (`filter/RateLimitingFilter.java`)
- **Request Throttling**: Limits requests per IP/endpoint
- **Redis Integration**: Stores rate limit counters
- **Configurable Limits**: Different limits for different endpoints
- **Graceful Degradation**: Returns proper error responses

### 6. **Circuit Breaker Integration**
- **Fault Tolerance**: Prevents cascade failures
- **Fallback Responses**: Returns cached or default responses
- **Health Monitoring**: Tracks service health status
- **Automatic Recovery**: Attempts to restore failed services

## 🚀 Key Features

### 1. **Intelligent Routing**
- **Path-based Routing**: Routes based on URL patterns
- **Service Discovery**: Dynamic service endpoint resolution
- **Load Balancing**: Distributes load across service instances
- **Health Checks**: Routes only to healthy services

### 2. **Security & Authentication**
- **JWT Token Validation**: Validates all incoming tokens
- **Role-based Access**: Enforces user permissions
- **CORS Management**: Handles cross-origin requests
- **Request Sanitization**: Validates and sanitizes requests

### 3. **Rate Limiting & Throttling**
- **IP-based Limiting**: Limits requests per client IP
- **Endpoint-specific Limits**: Different limits for different APIs
- **Redis-backed Storage**: Scalable rate limit tracking
- **Graceful Error Responses**: Proper HTTP status codes

### 4. **Circuit Breaker Pattern**
- **Fault Tolerance**: Prevents cascade failures
- **Fallback Responses**: Returns cached responses when services are down
- **Automatic Recovery**: Attempts to restore failed services
- **Monitoring**: Tracks circuit breaker states

### 5. **Monitoring & Observability**
- **Health Endpoints**: Service health monitoring
- **Metrics Collection**: Request/response metrics
- **Logging**: Comprehensive request/response logging
- **Tracing**: Request tracing across services

## 🛠️ Technology Stack

- **Framework**: Spring Cloud Gateway 2024.0.0
- **Language**: Java 21
- **Security**: Spring Security 6 with JWT
- **Caching**: Redis (Reactive)
- **Circuit Breaker**: Resilience4j
- **Service Discovery**: Netflix Eureka
- **Load Balancing**: Spring Cloud LoadBalancer
- **Documentation**: OpenAPI/Swagger
- **Testing**: JUnit 5, WebTestClient, TestContainers
- **Containerization**: Docker
- **Build Tool**: Maven

## 📊 Service Routing Configuration

### **Authentication Service**
- **Route**: `/api/v1/auth/**`
- **Target**: `http://localhost:8084`
- **Features**: JWT validation, user management
- **Circuit Breaker**: `auth-service-cb`

### **Patient Service**
- **Route**: `/api/v1/patients/**`
- **Target**: `http://localhost:8081`
- **Features**: Patient data management
- **Circuit Breaker**: `patient-service-cb`

### **Doctor Service**
- **Route**: `/api/v1/doctors/**`
- **Target**: `http://localhost:8082`
- **Features**: Doctor information management
- **Circuit Breaker**: `doctor-service-cb`

### **Appointment Service**
- **Route**: `/api/v1/appointments/**`
- **Target**: `http://localhost:8083`
- **Features**: Appointment booking and management
- **Circuit Breaker**: `appointment-service-cb`

### **Billing Service**
- **Route**: `/api/v1/billing/**`
- **Target**: `http://localhost:8085`
- **Features**: Billing and payment processing
- **Circuit Breaker**: `billing-service-cb`

### **Notification Service**
- **Route**: `/api/v1/notifications/**`
- **Target**: `http://localhost:8086`
- **Features**: Email and SMS notifications
- **Circuit Breaker**: `notification-service-cb`

## 🔄 API Endpoints

### **Gateway Management Endpoints**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/gateway/health` | Gateway health status |
| GET | `/api/v1/gateway/services` | List all registered services |
| GET | `/api/v1/gateway/rate-limit/status` | Get rate limit status |
| POST | `/api/v1/gateway/rate-limit/reset` | Reset rate limits |

### **Fallback Endpoints**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/fallback/auth` | Authentication service fallback |
| GET | `/fallback/patient` | Patient service fallback |
| GET | `/fallback/doctor` | Doctor service fallback |
| GET | `/fallback/appointment` | Appointment service fallback |
| GET | `/fallback/billing` | Billing service fallback |
| GET | `/fallback/notification` | Notification service fallback |

### **Health & Monitoring**
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/actuator/health` | Application health |
| GET | `/actuator/metrics` | Application metrics |
| GET | `/actuator/prometheus` | Prometheus metrics |

## 🐳 Docker Deployment

### **Build and Run**
```bash
# Build the application
mvn clean package

# Build Docker image
docker build -t api-gateway .

# Run with Docker Compose
docker-compose up -d
```

### **Environment Variables**
```bash
# Redis Configuration
REDIS_HOST=redis
REDIS_PORT=6379
REDIS_PASSWORD=redis_password

# JWT Configuration
JWT_SECRET=your-256-bit-secret-key-here

# Service Discovery
EUREKA_SERVER_URL=http://eureka-server:8761/eureka
```

## 🧪 Testing

### **Unit Tests**
```bash
mvn test
```

### **Integration Tests**
```bash
mvn verify
```

### **Test Coverage**
- **Gateway Routes**: Route configuration testing
- **Authentication**: JWT validation testing
- **Rate Limiting**: Throttling logic testing
- **Circuit Breaker**: Fault tolerance testing

## 📈 Monitoring and Observability

### **Health Checks**
- Spring Boot Actuator endpoints
- Service connectivity checks
- Redis connectivity checks
- Circuit breaker status

### **Metrics**
- Request/response rates
- Error rates and types
- Circuit breaker states
- Rate limiting statistics

### **Logging**
- Structured logging with SLF4J
- Request/response logging
- Security event logging
- Performance monitoring

## 🔒 Security Features

### **JWT Authentication**
- Token validation on all protected routes
- User context propagation to downstream services
- Token blacklisting support
- Role-based access control

### **Rate Limiting**
- IP-based request limiting
- Endpoint-specific limits
- Redis-backed storage
- Graceful error responses

### **CORS Management**
- Configurable CORS policies
- Preflight request handling
- Credential support
- Origin validation

## 🚀 Getting Started

1. **Prerequisites**
   - Java 21+
   - Maven 3.8+
   - Redis 6+
   - Docker (optional)

2. **Setup Redis**
   ```bash
   # Start Redis server
   redis-server
   ```

3. **Configure Services**
   - Update `application.yml` with your service endpoints
   - Configure JWT secret key
   - Set Redis connection details

4. **Run the Gateway**
   ```bash
   mvn spring-boot:run
   ```

5. **Access Documentation**
   - Gateway Health: http://localhost:8080/actuator/health
   - Service List: http://localhost:8080/api/v1/gateway/services

## 🤝 Integration with Microservices

The API Gateway integrates with all microservices in the patient management system:

- **Authentication Service**: Validates JWT tokens
- **Patient Service**: Routes patient-related requests
- **Doctor Service**: Routes doctor-related requests
- **Appointment Service**: Routes appointment-related requests
- **Billing Service**: Routes billing-related requests
- **Notification Service**: Routes notification-related requests

## 📝 Usage Examples

### **Access Patient Service through Gateway**
```bash
curl -X GET http://localhost:8080/api/v1/patients/123 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### **Access Authentication Service through Gateway**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "SecurePass123!"
  }'
```

### **Check Gateway Health**
```bash
curl -X GET http://localhost:8080/api/v1/gateway/health
```

### **Get Rate Limit Status**
```bash
curl -X GET "http://localhost:8080/api/v1/gateway/rate-limit/status?clientIp=127.0.0.1&endpoint=/test"
```

## 📝 Configuration Examples

### **Custom Rate Limiting**
```yaml
rate-limiting:
  endpoints:
    /api/v1/auth/login:
      requests-per-minute: 10
      burst-capacity: 20
    /api/v1/patients/**:
      requests-per-minute: 200
      burst-capacity: 400
```

### **Circuit Breaker Configuration**
```yaml
spring:
  cloud:
    circuitbreaker:
      resilience4j:
        instances:
          auth-service-cb:
            failure-rate-threshold: 50
            wait-duration-in-open-state: 30s
            sliding-window-size: 10
```

## 📝 Future Enhancements

- [ ] **API Versioning**: Support for multiple API versions
- [ ] **Request/Response Transformation**: Data format conversion
- [ ] **API Analytics**: Detailed usage analytics and reporting
- [ ] **WebSocket Support**: Real-time communication routing
- [ ] **GraphQL Gateway**: GraphQL query routing and federation
- [ ] **Advanced Load Balancing**: Weighted and least-connections algorithms
- [ ] **Service Mesh Integration**: Istio/Linkerd integration
- [ ] **Advanced Monitoring**: Distributed tracing with Jaeger/Zipkin
- [ ] **API Documentation**: Centralized API documentation
- [ ] **Developer Portal**: Self-service API access management

## 📞 Support

For issues and questions:
- Check the logs for error details
- Verify service connectivity
- Ensure Redis is running and accessible
- Check JWT secret configuration
- Verify circuit breaker states

---

**Built with ❤️ for the Patient Management System**

## 🔗 Related Services

- [Authentication Service](../authentication-service/README.md)
- [Patient Service](../patient-service/README.md)
- [Doctor Service](../doctor-service/README.md)
- [Appointment Service](../appointment-booking-service/README.md)
- [Billing Service](../billing-service/README.md)
- [Notification Service](../notification-service/README.md)
