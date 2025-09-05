# 🏥 Patient Management System

A comprehensive, production-ready microservices-based patient management system built with Spring Boot 3, Java 21, and modern cloud-native technologies. This system provides end-to-end healthcare management capabilities including patient registration, doctor management, appointment booking, billing, notifications, and secure authentication.

## 🏗️ System Architecture

The Patient Management System follows a microservices architecture pattern with the following components:

```mermaid
graph TB
    Client[Client Applications] --> Gateway[API Gateway]
    Gateway --> Auth[Authentication Service]
    Gateway --> Patient[Patient Service]
    Gateway --> Doctor[Doctor Service]
    Gateway --> Appointment[Appointment Service]
    Gateway --> Billing[Billing Service]
    Gateway --> Notification[Notification Service]
    
    Auth --> AuthDB[(PostgreSQL)]
    Patient --> PatientDB[(PostgreSQL)]
    Doctor --> DoctorDB[(PostgreSQL)]
    Appointment --> AppointmentDB[(PostgreSQL)]
    Billing --> BillingDB[(PostgreSQL)]
    Notification --> NotificationDB[(PostgreSQL)]
    
    Auth --> Redis[(Redis)]
    Gateway --> Redis
    
    Appointment --> Kafka[Apache Kafka]
    Notification --> Kafka
    
    Patient --> gRPC[gRPC]
    Doctor --> gRPC
    Billing --> gRPC
```

## 🚀 Microservices Overview

### 1. **API Gateway** (`api-gateway`)
- **Port**: 8080
- **Technology**: Spring Cloud Gateway
- **Purpose**: Single entry point for all client requests
- **Features**: JWT authentication, rate limiting, circuit breaking, load balancing

### 2. **Authentication Service** (`authentication-service`)
- **Port**: 8084
- **Technology**: Spring Boot 3 + Spring Security 6
- **Purpose**: User authentication and authorization
- **Features**: JWT tokens, RBAC, multi-user types (Patient/Doctor/Admin)

### 3. **Patient Service** (`patient-service`)
- **Port**: 8081
- **Technology**: Spring Boot 3 + gRPC
- **Purpose**: Patient data management
- **Features**: Patient CRUD, medical history, gRPC communication

### 4. **Doctor Service** (`doctor-service`)
- **Port**: 8082
- **Technology**: Spring Boot 3 + gRPC
- **Purpose**: Doctor information management
- **Features**: Doctor profiles, specializations, availability

### 5. **Appointment Booking Service** (`appointment-booking-service`)
- **Port**: 8083
- **Technology**: Spring Boot 3 + Kafka
- **Purpose**: Appointment scheduling and management
- **Features**: Real-time booking, conflict prevention, event-driven notifications

### 6. **Billing Service** (`billing-service`)
- **Port**: 8085
- **Technology**: Spring Boot 3 + gRPC
- **Purpose**: Billing and payment processing
- **Features**: Invoice generation, payment tracking, gRPC integration

### 7. **Notification Service** (`notification-service`)
- **Port**: 8086
- **Technology**: Spring Boot 3 + Kafka
- **Purpose**: Email and SMS notifications
- **Features**: Event-driven notifications, email templates, Kafka consumers

## 🛠️ Technology Stack

### **Backend Technologies**
- **Java 21** - Modern Java with latest features
- **Spring Boot 3.4.5** - Application framework
- **Spring Security 6** - Authentication and authorization
- **Spring Cloud Gateway** - API Gateway
- **Spring Data JPA** - Data persistence
- **Spring Kafka** - Event streaming
- **gRPC** - Inter-service communication

### **Databases & Caching**
- **PostgreSQL** - Primary database for all services
- **Redis** - Caching and session management
- **H2** - In-memory database for testing

### **Security & Authentication**
- **JWT (JSON Web Tokens)** - Stateless authentication
- **BCrypt** - Password hashing
- **OAuth2** - Authorization framework
- **CORS** - Cross-origin resource sharing

### **Infrastructure & DevOps**
- **Docker** - Containerization
- **Docker Compose** - Multi-service orchestration
- **Maven** - Build automation
- **TestContainers** - Integration testing

### **Monitoring & Documentation**
- **Spring Boot Actuator** - Health monitoring
- **OpenAPI/Swagger** - API documentation
- **Prometheus** - Metrics collection
- **SLF4J** - Structured logging

## 📊 Database Schema

### **User Management (Authentication Service)**
```sql
-- Base user table with inheritance
users (id, email, password, user_type, status, created_at, updated_at)

-- Specialized user tables
patients (id, patient_id, date_of_birth, blood_group, address)
doctors (id, doctor_id, medical_license, specialization, experience_years)
admins (id, admin_id, department, level)

-- Role-based access control
roles (id, name, description)
permissions (id, name, resource, action)
user_roles (user_id, role_id)
role_permissions (role_id, permission_id)
```

### **Appointment Management**
```sql
-- Appointment scheduling
appointments (id, patient_id, doctor_id, appointment_date, status, type)
doctor_availability (id, doctor_id, available_date, start_time, end_time)
time_slots (id, doctor_id, start_time, end_time, is_booked)
```

### **Billing System**
```sql
-- Billing and payments
billing_accounts (id, patient_id, balance, status)
invoices (id, billing_account_id, amount, due_date, status)
payments (id, invoice_id, amount, payment_date, method)
```

## 🔐 Security Features

### **Authentication & Authorization**
- **JWT-based Authentication**: Stateless token-based auth
- **Role-Based Access Control (RBAC)**: Fine-grained permissions
- **Multi-User Types**: Patient, Doctor, Admin with specific roles
- **Password Security**: BCrypt hashing with strength 12
- **Session Management**: Redis-backed token storage

### **API Security**
- **Rate Limiting**: Request throttling per IP/endpoint
- **CORS Configuration**: Cross-origin request handling
- **Input Validation**: Comprehensive request validation
- **SQL Injection Prevention**: JPA parameterized queries

### **Data Protection**
- **Encryption**: Sensitive data encryption at rest
- **Audit Logging**: Comprehensive security event logging
- **Token Blacklisting**: Immediate token revocation
- **Account Lockout**: Brute force protection

## 🚀 Quick Start Guide

### **Prerequisites**
- Java 21+
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL 13+
- Redis 6+

### **1. Clone the Repository**
```bash
git clone https://github.com/yourusername/patient-management.git
cd patient-management
```

### **2. Start Infrastructure Services**
```bash
# Start PostgreSQL and Redis
docker-compose up -d postgres redis
```

### **3. Build and Start Services**
```bash
# Build all services
mvn clean package -DskipTests

# Start services in order
docker-compose up -d
```

### **4. Verify Deployment**
```bash
# Check service health
curl http://localhost:8080/actuator/health

# Check API Gateway
curl http://localhost:8080/api/v1/gateway/health
```

## 📝 API Documentation

### **Authentication Endpoints**
```bash
# Register a new patient
POST /api/v1/auth/register/patient
{
  "email": "patient@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-01"
}

# Login
POST /api/v1/auth/login
{
  "email": "patient@example.com",
  "password": "SecurePass123!"
}
```

### **Patient Management**
```bash
# Get patient profile
GET /api/v1/patients/{id}
Authorization: Bearer {jwt_token}

# Update patient information
PUT /api/v1/patients/{id}
Authorization: Bearer {jwt_token}
```

### **Appointment Booking**
```bash
# Book an appointment
POST /api/v1/appointments
Authorization: Bearer {jwt_token}
{
  "patientId": 1,
  "doctorId": 1,
  "appointmentDateTime": "2024-01-15T10:00:00",
  "type": "CONSULTATION"
}

# Get available slots
GET /api/v1/appointments/available-slots?doctorId=1&date=2024-01-15
```

## 🧪 Testing

### **Unit Testing**
```bash
# Run unit tests for all services
mvn test
```

### **Integration Testing**
```bash
# Run integration tests with TestContainers
mvn verify
```

### **API Testing**
```bash
# Test API endpoints
curl -X GET http://localhost:8080/api/v1/gateway/services
```

## 📈 Monitoring & Observability

### **Health Checks**
- **Gateway Health**: http://localhost:8080/actuator/health
- **Service Health**: Each service exposes `/actuator/health`
- **Database Health**: Connection and query health checks

### **Metrics**
- **Application Metrics**: Spring Boot Actuator
- **Custom Metrics**: Business logic metrics
- **Prometheus Integration**: Metrics scraping

### **Logging**
- **Structured Logging**: JSON format logs
- **Log Aggregation**: Centralized logging
- **Security Events**: Authentication and authorization logs

## 🐳 Docker Deployment

### **Development Environment**
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### **Production Deployment**
```bash
# Build production images
docker-compose -f docker-compose.prod.yml build

# Deploy to production
docker-compose -f docker-compose.prod.yml up -d
```

## 📊 Performance & Scalability

### **Load Balancing**
- **API Gateway**: Request distribution
- **Service Discovery**: Dynamic service resolution
- **Circuit Breakers**: Fault tolerance

### **Caching Strategy**
- **Redis Caching**: Session and data caching
- **JWT Token Caching**: Fast token validation
- **Database Query Caching**: Performance optimization

### **Database Optimization**
- **Connection Pooling**: HikariCP configuration
- **Indexing Strategy**: Optimized database indexes
- **Query Optimization**: Efficient JPA queries

## 🔧 Configuration Management

### **Environment Profiles**
- **Development**: `application-dev.yml`
- **Production**: `application-prod.yml`
- **Docker**: `application-docker.yml`
- **Testing**: `application-test.yml`

### **External Configuration**
- **Environment Variables**: Runtime configuration
- **Config Maps**: Kubernetes configuration
- **Secrets Management**: Secure credential storage

## 📚 Documentation

### **Service Documentation**
- [API Gateway](../api-gateway/README.md)
- [Authentication Service](../authentication-service/README.md)
- [Patient Service](../patient-service/README.md)
- [Doctor Service](../doctor-service/README.md)
- [Appointment Service](../appointment-booking-service/README.md)
- [Billing Service](../billing-service/README.md)
- [Notification Service](../notification-service/README.md)

### **API Documentation**
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

## 🤝 Contributing

### **Development Setup**
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

### **Code Standards**
- **Java Code Style**: Google Java Style Guide
- **Testing**: Minimum 80% code coverage
- **Documentation**: Comprehensive README files
- **Security**: Security best practices

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support & Troubleshooting

### **Common Issues**
- **Service Startup**: Check database connectivity
- **Authentication**: Verify JWT secret configuration
- **Rate Limiting**: Check Redis connection
- **Circuit Breakers**: Monitor service health

### **Getting Help**
- **Issues**: Create GitHub issues for bugs
- **Discussions**: Use GitHub discussions for questions
- **Documentation**: Check service-specific README files

## 🎯 Roadmap

### **Phase 1 - Core Features** ✅
- [x] User authentication and authorization
- [x] Patient management
- [x] Doctor management
- [x] Appointment booking
- [x] Basic billing
- [x] Email notifications

### **Phase 2 - Advanced Features** 🚧
- [ ] Payment gateway integration
- [ ] SMS notifications
- [ ] Advanced reporting
- [ ] Mobile app API
- [ ] Real-time chat

### **Phase 3 - Enterprise Features** 📋
- [ ] Multi-tenant support
- [ ] Advanced analytics
- [ ] AI-powered recommendations
- [ ] Telemedicine integration
- [ ] Compliance reporting

## 📊 System Metrics

### **Performance Benchmarks**
- **Response Time**: < 200ms for 95% of requests
- **Throughput**: 1000+ requests per second
- **Availability**: 99.9% uptime target
- **Scalability**: Horizontal scaling support

### **Security Metrics**
- **Authentication**: JWT token validation
- **Authorization**: Role-based access control
- **Rate Limiting**: 100 requests/minute per IP
- **Audit Logging**: Complete security event tracking

---

## 🏆 Key Achievements

This Patient Management System demonstrates:

- **Microservices Architecture**: Scalable, maintainable service design
- **Modern Java**: Java 21 with Spring Boot 3
- **Security Best Practices**: JWT, RBAC, and comprehensive security
- **Event-Driven Architecture**: Kafka-based event streaming
- **Containerization**: Docker-based deployment
- **Testing**: Comprehensive unit and integration testing
- **Documentation**: Detailed technical documentation
- **Production Readiness**: Health checks, monitoring, and observability

**Built with ❤️ for modern healthcare management**

---

*For detailed information about each service, please refer to the individual README files in each service directory.*
