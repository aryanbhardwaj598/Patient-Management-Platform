# Appointment Booking Service

A comprehensive microservice for managing patient appointments in a healthcare system, built with Spring Boot, gRPC, and Kafka for event-driven architecture.

## 🏗️ Architecture Overview

The Appointment Booking Service is designed as a microservice that integrates with the existing patient management system through:

- **REST API** for external client interactions
- **gRPC** for internal service communication
- **Kafka** for event-driven notifications
- **PostgreSQL** for data persistence
- **Docker** for containerization

## 📁 Project Structure

```
appointment-booking-service/
├── src/main/java/com/pm/appointmentservice/
│   ├── AppointmentBookingServiceApplication.java    # Main Spring Boot application
│   ├── client/                                      # gRPC clients for external services
│   │   ├── DoctorServiceClient.java                 # Client for doctor-service communication
│   │   └── PatientServiceClient.java                # Client for patient-service communication
│   ├── config/                                      # Configuration classes
│   │   └── GlobalExceptionHandler.java              # Global exception handling
│   ├── controller/                                  # REST API controllers
│   │   └── AppointmentController.java               # Main REST endpoints
│   ├── dto/                                         # Data Transfer Objects
│   │   ├── AppointmentDto.java                      # Appointment data transfer
│   │   ├── AvailableSlotDto.java                    # Available time slots
│   │   └── DoctorAvailabilityDto.java               # Doctor availability data
│   ├── entity/                                      # JPA entities
│   │   ├── Appointment.java                         # Core appointment entity
│   │   ├── DoctorAvailability.java                  # Doctor schedule management
│   │   └── TimeSlot.java                            # Time slot tracking
│   ├── enums/                                       # Enumerations
│   │   ├── AppointmentStatus.java                   # Appointment statuses
│   │   └── AppointmentType.java                     # Appointment types
│   ├── event/                                       # Kafka event handling
│   │   ├── AppointmentBookedEvent.java              # Appointment booking events
│   │   ├── AppointmentCancelledEvent.java           # Cancellation events
│   │   ├── AppointmentRescheduledEvent.java         # Rescheduling events
│   │   └── AppointmentEventPublisher.java           # Event publisher service
│   ├── exception/                                   # Custom exceptions
│   │   ├── AppointmentNotFoundException.java        # Appointment not found
│   │   ├── DoctorNotFoundException.java             # Doctor not found
│   │   ├── InvalidAppointmentStatusException.java   # Invalid status operations
│   │   ├── PatientNotFoundException.java            # Patient not found
│   │   └── SlotNotAvailableException.java           # Time slot conflicts
│   ├── grpc/                                        # gRPC service implementation
│   │   └── AppointmentGrpcService.java              # gRPC service endpoints
│   ├── repository/                                  # Data access layer
│   │   ├── AppointmentRepository.java               # Appointment data access
│   │   ├── DoctorAvailabilityRepository.java        # Availability data access
│   │   └── TimeSlotRepository.java                  # Time slot data access
│   ├── request/                                     # Request DTOs
│   │   ├── CreateAppointmentRequest.java            # Appointment creation
│   │   ├── CreateAvailabilityRequest.java           # Availability creation
│   │   └── RescheduleRequest.java                   # Rescheduling requests
│   └── service/                                     # Business logic layer
│       └── AppointmentService.java                  # Core business logic
├── src/main/proto/                                  # Protocol buffer definitions
│   ├── appointment_service.proto                    # Main appointment service
│   ├── doctor_service.proto                         # Doctor service interface
│   └── patient_service.proto                        # Patient service interface
├── src/main/resources/                              # Configuration files
│   ├── application.yml                              # Main configuration
│   ├── application-dev.yml                          # Development profile
│   ├── application-prod.yml                         # Production profile
│   ├── application-docker.yml                       # Docker profile
│   └── data.sql                                     # Sample data
├── src/test/                                        # Test classes
│   ├── java/com/pm/appointmentservice/
│   │   ├── AppointmentBookingServiceApplicationTests.java
│   │   ├── controller/AppointmentControllerTest.java
│   │   └── service/AppointmentServiceTest.java
│   └── resources/application-test.yml               # Test configuration
├── Dockerfile                                       # Docker image definition
├── docker-compose.yml                               # Docker compose setup
└── pom.xml                                          # Maven dependencies
```

## 🔧 Core Components Explained

### 1. **Main Application** (`AppointmentBookingServiceApplication.java`)
- **Purpose**: Spring Boot application entry point
- **Key Features**: 
  - Enables Kafka for event processing
  - Configures auto-configuration
  - Starts the embedded Tomcat server

### 2. **Entities** (`entity/` package)
- **`Appointment.java`**: Core business entity representing a patient appointment
  - Tracks appointment details (ID, patient, doctor, time, duration, status, type)
  - Uses JPA annotations for database mapping
  - Includes audit fields (created/updated timestamps)

- **`DoctorAvailability.java`**: Manages doctor's available time slots
  - Defines when doctors are available
  - Configurable slot durations and max concurrent appointments
  - Supports flexible scheduling patterns

- **`TimeSlot.java`**: Tracks individual time slots for conflict prevention
  - Prevents double-booking
  - Links to specific appointments
  - Manages slot availability status

### 3. **Repositories** (`repository/` package)
- **`AppointmentRepository.java`**: Data access for appointments
  - Custom queries for finding appointments by patient/doctor
  - Date-based filtering
  - Conflict detection queries

- **`DoctorAvailabilityRepository.java`**: Manages doctor schedules
  - Date range queries for availability
  - Upcoming availability lookups
  - Availability validation

- **`TimeSlotRepository.java`**: Time slot management
  - Conflict detection algorithms
  - Exact time matching
  - Appointment-linked slot queries

### 4. **Service Layer** (`service/AppointmentService.java`)
- **Purpose**: Core business logic implementation
- **Key Methods**:
  - `bookAppointment()`: Creates new appointments with validation
  - `getAvailableSlots()`: Finds available time slots
  - `rescheduleAppointment()`: Changes appointment times
  - `cancelAppointment()`: Cancels appointments
  - `getPatientAppointments()`: Retrieves patient's appointments
  - `getDoctorAppointments()`: Retrieves doctor's schedule

- **Business Rules**:
  - Validates patient and doctor existence via gRPC
  - Prevents scheduling conflicts
  - Manages time slot allocation
  - Publishes events for notifications

### 5. **REST Controller** (`controller/AppointmentController.java`)
- **Purpose**: HTTP API endpoints for external clients
- **Endpoints**:
  - `GET /api/v1/appointments/availability` - Get available slots
  - `POST /api/v1/appointments` - Book new appointment
  - `GET /api/v1/appointments/patient/{id}` - Get patient appointments
  - `GET /api/v1/appointments/doctor/{id}` - Get doctor appointments
  - `PUT /api/v1/appointments/{id}/reschedule` - Reschedule appointment
  - `PUT /api/v1/appointments/{id}/cancel` - Cancel appointment
  - `POST /api/v1/appointments/availability` - Set doctor availability

- **Features**:
  - OpenAPI/Swagger documentation
  - Comprehensive error handling
  - Request validation
  - Pagination support

### 6. **gRPC Service** (`grpc/AppointmentGrpcService.java`)
- **Purpose**: Internal service communication
- **Methods**: Mirrors REST endpoints for microservice communication
- **Features**:
  - Protocol buffer serialization
  - Error handling with gRPC status codes
  - Stream processing for large datasets

### 7. **gRPC Clients** (`client/` package)
- **`DoctorServiceClient.java`**: Communicates with doctor-service
  - Validates doctor existence
  - Retrieves doctor information
  - Handles gRPC errors gracefully

- **`PatientServiceClient.java`**: Communicates with patient-service
  - Validates patient existence
  - Retrieves patient information
  - Error handling and logging

### 8. **Event System** (`event/` package)
- **`AppointmentEventPublisher.java`**: Publishes Kafka events
  - Appointment booking notifications
  - Cancellation events
  - Rescheduling notifications

- **Event Types**:
  - `AppointmentBookedEvent`: New appointment created
  - `AppointmentCancelledEvent`: Appointment cancelled
  - `AppointmentRescheduledEvent`: Appointment time changed

### 9. **Exception Handling** (`exception/` package)
- **Custom Exceptions**:
  - `AppointmentNotFoundException`: Appointment not found
  - `PatientNotFoundException`: Patient validation failed
  - `DoctorNotFoundException`: Doctor validation failed
  - `SlotNotAvailableException`: Time conflict detected
  - `InvalidAppointmentStatusException`: Invalid status operations

- **`GlobalExceptionHandler.java`**: Centralized error handling
  - Maps exceptions to HTTP status codes
  - Provides consistent error responses
  - Logs errors for monitoring

### 10. **Configuration** (`resources/` package)
- **`application.yml`**: Main configuration
  - Database connection settings
  - Kafka configuration
  - gRPC client settings
  - Logging configuration

- **Profile-specific configs**:
  - `application-dev.yml`: Development settings
  - `application-prod.yml`: Production settings
  - `application-docker.yml`: Container settings
  - `application-test.yml`: Test settings

## 🚀 Key Features

### 1. **Real-time Conflict Prevention**
- Time slot management prevents double-booking
- Concurrent appointment support
- Flexible slot duration configuration

### 2. **Event-Driven Architecture**
- Kafka integration for notifications
- Decoupled service communication
- Audit trail through events

### 3. **Multi-Protocol Support**
- REST API for web clients
- gRPC for microservice communication
- Protocol buffer serialization

### 4. **Comprehensive Validation**
- Patient and doctor existence validation
- Time slot availability checking
- Business rule enforcement

### 5. **Scalable Design**
- Stateless service design
- Database connection pooling
- Horizontal scaling support

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.4.5
- **Language**: Java 21
- **Database**: PostgreSQL
- **Messaging**: Apache Kafka
- **Communication**: gRPC
- **Documentation**: OpenAPI/Swagger
- **Testing**: JUnit 5, Mockito, TestContainers
- **Containerization**: Docker
- **Build Tool**: Maven

## 📊 Database Schema

### Appointments Table
```sql
CREATE TABLE appointments (
    appointment_id VARCHAR(255) PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_date_time TIMESTAMP NOT NULL,
    duration_minutes INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL,
    type VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Doctor Availability Table
```sql
CREATE TABLE doctor_availability (
    availability_id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_duration_minutes INTEGER NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT true,
    max_appointments INTEGER NOT NULL DEFAULT 1
);
```

### Time Slots Table
```sql
CREATE TABLE time_slots (
    slot_id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    is_booked BOOLEAN NOT NULL DEFAULT false,
    appointment_id VARCHAR(255)
);
```

## 🔄 API Endpoints

### REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/appointments/availability` | Get available time slots |
| POST | `/api/v1/appointments` | Book new appointment |
| GET | `/api/v1/appointments/{id}` | Get appointment details |
| GET | `/api/v1/appointments/patient/{id}` | Get patient appointments |
| GET | `/api/v1/appointments/doctor/{id}` | Get doctor appointments |
| PUT | `/api/v1/appointments/{id}/reschedule` | Reschedule appointment |
| PUT | `/api/v1/appointments/{id}/cancel` | Cancel appointment |
| POST | `/api/v1/appointments/availability` | Set doctor availability |

### gRPC Service Methods

| Method | Description |
|--------|-------------|
| `BookAppointment` | Create new appointment |
| `GetAvailableSlots` | Retrieve available time slots |
| `CancelAppointment` | Cancel existing appointment |
| `RescheduleAppointment` | Change appointment time |
| `GetAppointment` | Get appointment details |
| `GetPatientAppointments` | Get patient's appointments |
| `GetDoctorAppointments` | Get doctor's appointments |

## 🐳 Docker Deployment

### Build and Run
```bash
# Build the application
mvn clean package

# Build Docker image
docker build -t appointment-booking-service .

# Run with Docker Compose
docker-compose up -d
```

### Environment Variables
- `DB_HOST`: Database host
- `DB_PORT`: Database port
- `DB_NAME`: Database name
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka servers
- `DOCTOR_SERVICE_HOST`: Doctor service host
- `PATIENT_SERVICE_HOST`: Patient service host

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
- gRPC service: Protocol testing

## 📈 Monitoring and Observability

### Health Checks
- Spring Boot Actuator endpoints
- Database connectivity checks
- Kafka connectivity checks
- gRPC service health

### Metrics
- Application metrics via Micrometer
- Custom business metrics
- Performance monitoring
- Error rate tracking

### Logging
- Structured logging with SLF4J
- Request/response logging
- Error tracking
- Performance logging

## 🔒 Security Considerations

- Input validation and sanitization
- SQL injection prevention
- Rate limiting (recommended)
- Authentication/authorization (to be implemented)
- Data encryption in transit
- Secure configuration management

## 🚀 Getting Started

1. **Prerequisites**
   - Java 21+
   - Maven 3.8+
   - PostgreSQL 13+
   - Apache Kafka 2.8+
   - Docker (optional)

2. **Setup Database**
   ```sql
   CREATE DATABASE appointment_db;
   CREATE USER appointment_user WITH PASSWORD 'appointment_pass';
   GRANT ALL PRIVILEGES ON DATABASE appointment_db TO appointment_user;
   ```

3. **Configure Services**
   - Update `application.yml` with your database and Kafka settings
   - Ensure doctor-service and patient-service are running

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access Documentation**
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Docs: http://localhost:8080/api-docs

## 🤝 Integration with Existing Services

This service integrates with:
- **Patient Service**: Validates patient existence and retrieves patient information
- **Doctor Service**: Validates doctor existence and retrieves doctor information
- **Notification Service**: Publishes appointment events for email notifications
- **Billing Service**: Can be extended to trigger billing upon appointment completion

## 📝 Future Enhancements

- [ ] Authentication and authorization
- [ ] Appointment reminders
- [ ] Recurring appointments
- [ ] Waitlist management
- [ ] Advanced scheduling algorithms
- [ ] Mobile app support
- [ ] Real-time notifications
- [ ] Analytics and reporting
- [ ] Multi-language support
- [ ] Appointment templates

## 📞 Support

For issues and questions:
- Check the logs for error details
- Review the API documentation
- Ensure all dependent services are running
- Verify database connectivity
- Check Kafka connectivity

---

**Built with ❤️ for the Patient Management System**





