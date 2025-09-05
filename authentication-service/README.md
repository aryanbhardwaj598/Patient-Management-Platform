# Authentication Service

A comprehensive authentication and authorization microservice for the Patient Management System, built with Spring Boot 3, Spring Security 6, and JWT tokens. Provides secure, stateless authentication for Patient, Doctor, and Admin users with comprehensive role-based access control.

## 🏗️ Architecture Overview

The Authentication Service implements a centralized authentication pattern with the following components:

- **JWT Access Tokens**: Short-lived tokens (15 minutes) for API access
- **Refresh Tokens**: Long-lived tokens (7 days) stored in database for token renewal
- **Role-Based Access Control (RBAC)**: Fine-grained permissions for Patient, Doctor, and Admin roles
- **Multi-factor Authentication**: Email verification workflow
- **Session Management**: Token blacklisting and revocation capabilities

## 📁 Project Structure

```
authentication-service/
├── src/main/java/com/pm/authservice/
│   ├── AuthenticationServiceApplication.java    # Main Spring Boot application
│   ├── config/                                  # Configuration classes
│   │   └── SecurityConfig.java                  # Spring Security configuration
│   ├── controller/                              # REST API controllers
│   │   └── AuthenticationController.java        # Authentication endpoints
│   ├── dto/                                     # Data Transfer Objects
│   │   ├── AuthResponse.java                    # Authentication response
│   │   ├── UserDto.java                         # User data transfer
│   │   ├── LoginRequest.java                    # Login request
│   │   ├── PatientRegistrationRequest.java      # Patient registration
│   │   ├── DoctorRegistrationRequest.java       # Doctor registration
│   │   ├── AdminRegistrationRequest.java        # Admin registration
│   │   └── ... (other DTOs)
│   ├── entity/                                  # JPA entities
│   │   ├── User.java                            # Base user entity
│   │   ├── Patient.java                         # Patient entity
│   │   ├── Doctor.java                          # Doctor entity
│   │   ├── Admin.java                           # Admin entity
│   │   ├── Role.java                            # Role entity
│   │   ├── Permission.java                      # Permission entity
│   │   └── RefreshToken.java                    # Refresh token entity
│   ├── enums/                                   # Enumerations
│   │   ├── UserType.java                        # User types
│   │   ├── AccountStatus.java                   # Account statuses
│   │   ├── RoleName.java                        # Role names
│   │   ├── PermissionName.java                  # Permission names
│   │   ├── Specialization.java                  # Doctor specializations
│   │   └── AdminLevel.java                      # Admin levels
│   ├── repository/                              # Data access layer
│   │   ├── UserRepository.java                  # User data access
│   │   ├── PatientRepository.java               # Patient data access
│   │   ├── DoctorRepository.java                # Doctor data access
│   │   ├── AdminRepository.java                 # Admin data access
│   │   ├── RoleRepository.java                  # Role data access
│   │   ├── PermissionRepository.java            # Permission data access
│   │   └── RefreshTokenRepository.java          # Refresh token data access
│   ├── security/                                # Security components
│   │   ├── CustomUserDetails.java               # Custom user details
│   │   ├── CustomUserDetailsService.java        # User details service
│   │   ├── JwtAuthenticationFilter.java         # JWT authentication filter
│   │   ├── JwtAuthenticationEntryPoint.java     # JWT entry point
│   │   └── JwtAccessDeniedHandler.java          # JWT access denied handler
│   └── service/                                 # Business logic layer
│       ├── AuthenticationService.java           # Core authentication logic
│       ├── JwtService.java                      # JWT token management
│       └── EmailService.java                    # Email service
├── src/main/resources/                          # Configuration files
│   ├── application.yml                          # Main configuration
│   ├── application-dev.yml                      # Development profile
│   ├── application-prod.yml                     # Production profile
│   ├── application-docker.yml                   # Docker profile
│   └── data.sql                                 # Sample data
├── src/test/                                    # Test classes
│   ├── java/com/pm/authservice/
│   │   ├── AuthenticationServiceApplicationTests.java
│   │   ├── controller/AuthenticationControllerTest.java
│   │   └── service/AuthenticationServiceTest.java
│   └── resources/application-test.yml           # Test configuration
├── Dockerfile                                   # Docker image definition
├── docker-compose.yml                           # Docker compose setup
└── pom.xml                                      # Maven dependencies
```

## 🔧 Core Components Explained

### 1. **Main Application** (`AuthenticationServiceApplication.java`)
- **Purpose**: Spring Boot application entry point
- **Key Features**: 
  - Enables JPA auditing for entity timestamps
  - Configures auto-configuration
  - Starts the embedded Tomcat server

### 2. **Entities** (`entity/` package)
- **`User.java`**: Base user entity with common fields
  - Uses JPA inheritance with `@Inheritance(strategy = InheritanceType.JOINED)`
  - Includes audit fields (created/updated timestamps)
  - Manages roles and permissions

- **`Patient.java`**: Patient-specific entity
  - Extends User with patient-specific fields
  - Auto-generates patient ID (PAT-XXXXX)
  - Includes medical information

- **`Doctor.java`**: Doctor-specific entity
  - Extends User with doctor-specific fields
  - Auto-generates doctor ID (DOC-XXXXX)
  - Includes medical license and specialization

- **`Admin.java`**: Admin-specific entity
  - Extends User with admin-specific fields
  - Auto-generates admin ID (ADM-XXXXX)
  - Includes department and admin level

- **`Role.java`**: Role management entity
  - Defines user roles (PATIENT, DOCTOR, ADMIN, etc.)
  - Many-to-many relationship with permissions

- **`Permission.java`**: Permission management entity
  - Defines granular permissions
  - Resource and action-based permissions

- **`RefreshToken.java`**: Refresh token entity
  - Stores refresh tokens in database
  - Includes expiration and revocation tracking

### 3. **Security Layer** (`security/` package)
- **`CustomUserDetails.java`**: Custom user details implementation
  - Extends Spring Security's UserDetails
  - Includes user type and permissions

- **`CustomUserDetailsService.java`**: User details service
  - Loads user information for authentication
  - Handles role and permission mapping

- **`JwtAuthenticationFilter.java`**: JWT authentication filter
  - Validates JWT tokens on each request
  - Sets up Spring Security context

- **`JwtAuthenticationEntryPoint.java`**: Authentication entry point
  - Handles unauthorized access attempts
  - Returns proper error responses

- **`JwtAccessDeniedHandler.java`**: Access denied handler
  - Handles access denied scenarios
  - Returns proper error responses

### 4. **Service Layer** (`service/` package)
- **`AuthenticationService.java`**: Core authentication logic
  - User registration (Patient, Doctor, Admin)
  - Password management
  - Profile management
  - Email verification

- **`JwtService.java`**: JWT token management
  - Token generation and validation
  - Token blacklisting
  - Refresh token management

- **`EmailService.java`**: Email service
  - Sends verification emails
  - Sends password reset emails
  - Sends welcome emails

### 5. **REST Controller** (`controller/AuthenticationController.java`)
- **Endpoints**:
  - `POST /api/v1/auth/register/patient` - Patient registration
  - `POST /api/v1/auth/register/doctor` - Doctor registration (Admin only)
  - `POST /api/v1/auth/register/admin` - Admin registration (Super Admin only)
  - `POST /api/v1/auth/login` - User login
  - `POST /api/v1/auth/refresh` - Token refresh
  - `POST /api/v1/auth/logout` - User logout
  - `POST /api/v1/auth/change-password` - Change password
  - `POST /api/v1/auth/forgot-password` - Forgot password
  - `POST /api/v1/auth/reset-password` - Reset password
  - `POST /api/v1/auth/verify-email` - Email verification
  - `GET /api/v1/auth/profile` - Get user profile
  - `PUT /api/v1/auth/profile` - Update user profile

### 6. **Configuration** (`config/SecurityConfig.java`)
- **Spring Security 6 Configuration**:
  - JWT-based authentication
  - Role-based authorization
  - CORS configuration
  - Method-level security

## 🚀 Key Features

### 1. **JWT-Based Authentication**
- Short-lived access tokens (15 minutes)
- Long-lived refresh tokens (7 days)
- Token blacklisting for immediate revocation
- Secure token storage in Redis

### 2. **Role-Based Access Control (RBAC)**
- **Patient Role**: View/update own profile, book appointments
- **Doctor Role**: View patient profiles, manage appointments, prescribe medication
- **Admin Role**: Manage users, system configuration, reports
- **Super Admin Role**: Full system access

### 3. **Multi-User Type Support**
- **Patients**: Medical information, appointment booking
- **Doctors**: Medical license, specialization, consultation fees
- **Admins**: Department, admin level, system management

### 4. **Security Features**
- BCrypt password hashing (strength 12)
- Email verification workflow
- Password reset functionality
- Account status management
- Rate limiting protection

### 5. **Email Integration**
- Email verification
- Password reset emails
- Welcome emails
- Configurable SMTP settings

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.4.5
- **Language**: Java 21
- **Security**: Spring Security 6
- **JWT**: JJWT 0.12.3
- **Database**: PostgreSQL
- **Caching**: Redis
- **Email**: Spring Mail
- **Documentation**: OpenAPI/Swagger
- **Testing**: JUnit 5, Mockito, TestContainers
- **Containerization**: Docker
- **Build Tool**: Maven

## 📊 Database Schema

### Users Table (Base)
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    user_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    email_verified BOOLEAN NOT NULL DEFAULT false,
    two_factor_enabled BOOLEAN NOT NULL DEFAULT false,
    phone_number VARCHAR(20),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_login_at TIMESTAMP
);
```

### Patients Table
```sql
CREATE TABLE patients (
    id BIGINT PRIMARY KEY REFERENCES users(id),
    patient_id VARCHAR(20) UNIQUE,
    date_of_birth DATE,
    blood_group VARCHAR(10),
    address TEXT,
    emergency_contact VARCHAR(20),
    medical_history TEXT
);
```

### Doctors Table
```sql
CREATE TABLE doctors (
    id BIGINT PRIMARY KEY REFERENCES users(id),
    doctor_id VARCHAR(20) UNIQUE,
    medical_license_number VARCHAR(50) UNIQUE NOT NULL,
    specialization VARCHAR(50),
    qualifications TEXT,
    experience_years INTEGER,
    hospital_affiliation VARCHAR(200),
    consultation_fee DECIMAL(10,2)
);
```

### Admins Table
```sql
CREATE TABLE admins (
    id BIGINT PRIMARY KEY REFERENCES users(id),
    admin_id VARCHAR(20) UNIQUE,
    department VARCHAR(100),
    level VARCHAR(50) DEFAULT 'STANDARD'
);
```

### Roles and Permissions
```sql
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT
);

CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    resource VARCHAR(100),
    action VARCHAR(50)
);

CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id),
    role_id BIGINT REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id BIGINT REFERENCES roles(id),
    permission_id BIGINT REFERENCES permissions(id),
    PRIMARY KEY (role_id, permission_id)
);
```

### Refresh Tokens Table
```sql
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(500) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id),
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL,
    device_info VARCHAR(200),
    ip_address VARCHAR(45)
);
```

## 🔄 API Endpoints

### Public Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register/patient` | Patient registration |
| POST | `/api/v1/auth/login` | User login |
| POST | `/api/v1/auth/refresh` | Token refresh |
| POST | `/api/v1/auth/forgot-password` | Forgot password |
| POST | `/api/v1/auth/reset-password` | Reset password |
| POST | `/api/v1/auth/verify-email` | Email verification |

### Protected Endpoints
| Method | Endpoint | Description | Authorization |
|--------|----------|-------------|---------------|
| GET | `/api/v1/auth/profile` | Get user profile | Authenticated |
| PUT | `/api/v1/auth/profile` | Update user profile | Authenticated |
| POST | `/api/v1/auth/change-password` | Change password | Authenticated |
| POST | `/api/v1/auth/logout` | Logout | Authenticated |

### Admin Endpoints
| Method | Endpoint | Description | Authorization |
|--------|----------|-------------|---------------|
| POST | `/api/v1/auth/register/doctor` | Doctor registration | Admin+ |
| POST | `/api/v1/auth/register/admin` | Admin registration | Super Admin |

## 🐳 Docker Deployment

### Build and Run
```bash
# Build the application
mvn clean package

# Build Docker image
docker build -t authentication-service .

# Run with Docker Compose
docker-compose up -d
```

### Environment Variables
```bash
# Database
DB_USERNAME=auth_user
DB_PASSWORD=secure_password

# JWT Configuration
JWT_SECRET=your-256-bit-secret-key-here

# Redis
REDIS_PASSWORD=redis_password

# Email Configuration
EMAIL_USERNAME=your-email@domain.com
EMAIL_PASSWORD=email_app_password
EMAIL_FROM_ADDRESS=noreply@hospital.com
```

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Test Coverage
- Service layer: Business logic testing
- Controller layer: API endpoint testing
- Repository layer: Data access testing
- Security layer: Authentication/authorization testing

## 📈 Monitoring and Observability

### Health Checks
- Spring Boot Actuator endpoints
- Database connectivity checks
- Redis connectivity checks
- JWT token validation health

### Metrics
- Authentication success/failure rates
- Token generation/validation performance
- User registration metrics
- Security event counters

### Logging
- Structured logging with SLF4J
- Security event audit trail
- Performance monitoring logs
- Error tracking and alerting

## 🔒 Security Best Practices

### Token Management
- Short-lived access tokens (15 minutes)
- Long-lived refresh tokens (7 days) with secure storage
- Automatic token rotation on refresh
- Immediate token revocation capability

### Password Security
- Strong password policy enforcement
- BCrypt hashing with strength 12
- Password history prevention
- Secure reset flow with time-limited tokens

### Rate Limiting & Protection
- Login attempt limiting (5 attempts before lockout)
- IP-based rate limiting
- Account lockout protection
- Comprehensive audit logging

## 🚀 Getting Started

1. **Prerequisites**
   - Java 21+
   - Maven 3.8+
   - PostgreSQL 13+
   - Redis 6+
   - Docker (optional)

2. **Setup Database**
   ```sql
   CREATE DATABASE auth_db;
   CREATE USER auth_user WITH PASSWORD 'auth_pass';
   GRANT ALL PRIVILEGES ON DATABASE auth_db TO auth_user;
   ```

3. **Configure Services**
   - Update `application.yml` with your database and Redis settings
   - Configure email settings for verification emails
   - Set JWT secret key

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access Documentation**
   - Swagger UI: http://localhost:8080/auth-service/swagger-ui.html
   - API Docs: http://localhost:8080/auth-service/api-docs

## 🤝 Integration with Existing Services

This service integrates with:
- **Patient Service**: Validates patient authentication
- **Doctor Service**: Validates doctor authentication
- **Appointment Service**: Provides authentication for appointment booking
- **Notification Service**: Can be extended for authentication events

## 📝 Usage Examples

### Patient Registration
```bash
curl -X POST http://localhost:8080/auth-service/api/v1/auth/register/patient \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "dateOfBirth": "1990-01-01",
    "address": "123 Main St"
  }'
```

### User Login
```bash
curl -X POST http://localhost:8080/auth-service/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "SecurePass123!"
  }'
```

### Access Protected Resource
```bash
curl -X GET http://localhost:8080/auth-service/api/v1/auth/profile \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## 📝 Future Enhancements

- [ ] OAuth 2.0 Integration (Google, Facebook)
- [ ] Multi-Factor Authentication (SMS/TOTP)
- [ ] Device Management and tracking
- [ ] Advanced Analytics and user behavior
- [ ] API Rate Limiting with different tiers
- [ ] Certificate-based Authentication (mTLS)
- [ ] Advanced Threat Detection
- [ ] HIPAA/SOC2 Compliance features
- [ ] Zero-Trust Architecture
- [ ] Single Sign-On (SSO) support

## 📞 Support

For issues and questions:
- Check the logs for error details
- Review the API documentation
- Ensure all dependent services are running
- Verify database and Redis connectivity
- Check JWT secret configuration

---

**Built with ❤️ for the Patient Management System**

## 🔗 Related Services

- [Appointment Booking Service](../appointment-booking-service/README.md)
- [Patient Service](../patient-service/README.md)
- [Doctor Service](../doctor-service/README.md)
- [Billing Service](../billing-service/README.md)
- [Notification Service](../notification-service/README.md)
