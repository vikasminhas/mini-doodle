# Meeting Scheduler Service

A high‑performance meeting scheduling platform built with **Spring Boot** and **Java**. This service enables users to efficiently manage time slots, schedule meetings, and handle availability at scale.

## Features

- **Time Slot Management**: Create, update, delete, and manage time slots with configurable duration.
- **Meeting Scheduling**: Convert available slots into meetings with title, description, and participants.
- **Calendar Management**: Personal calendars for each user to manage their time.
- **Availability Queries**: Query free or busy slots within a selected time frame.
- **High Performance**: Optimized for hundreds of users and thousands of slots.
- **RESTful APIs**: Comprehensive REST APIs with OpenAPI/Swagger documentation.
- **Metrics & Monitoring**: Built‑in Actuator endpoints for health checks and metrics.

## Technology Stack

- **Java 17+**
- **Spring Boot 3.2.x**
- **Spring Data JPA**
- **PostgreSQL 15+**
- **Spring Cache (Caffeine)**
- **Spring Boot Actuator**
- **OpenAPI / Swagger**
- **Docker & Docker Compose**
- **Maven**

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- Docker & Docker Compose (recommended)
- PostgreSQL (if running without Docker)

## Quick Start

### Using Docker Compose (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd meeting-scheduler
   ```

2. **Start the services**
   ```bash
   docker-compose up -d
   ```

This will start:
- PostgreSQL database
- Meeting Scheduler application

### Verify the Application

- Application health:
  ```
  http://localhost:8080/actuator/health
  ```

- Swagger UI:
  ```
  http://localhost:8080/swagger-ui.html
  ```

## Running Without Docker

### 1. Start PostgreSQL

Create a database and user:
```sql
CREATE DATABASE meeting_scheduler;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE meeting_scheduler TO postgres;
```

### 2. Configure Application

Update `application.yml` / `application.properties` with database credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/meeting_scheduler
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Build and Run

```bash
mvn clean package
java -jar target/meeting-scheduler-1.0.0.jar
```

## Configuration

### Environment Variables

| Variable | Description | Default |
|---------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `default` |
| `SERVER_PORT` | Application port | `8080` |
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `meeting_scheduler` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |

### Application Properties (Sample)

```properties
server.port=8080
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.open-in-view=false
spring.datasource.hikari.maximum-pool-size=20
```

## Error Handling

The application uses a **Global Exception Handler** based on `@ControllerAdvice` to ensure consistent API error responses.

### Standard Error Response

```json
{
  "timestamp": "2026-02-05T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/meetings"
}
```

Handled exception categories:
- Validation errors (`MethodArgumentNotValidException`)
- Resource not found exceptions
- Illegal state / business rule violations
- Generic unhandled exceptions

## API Documentation


- **Base URL**: `http://localhost:8080/api/v1`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`

### Sample API Modules

- **User Management**
    - Create user
    - Get user details

- **Time Slot Management**
    - Create slot
    - Update slot
    - Delete slot
    - Query availability

- **Meeting Management**
    - Schedule meeting
    - Update meeting
    - Cancel meeting

## Project Structure

```text
src/main/java
├── controller      # REST controllers
├── service         # Business logic
├── repository      # JPA repositories
├── entity          # JPA entities
├── dto             # Request/Response models
├── exception       # Custom exceptions & handlers
└── config          # Configuration classes
```

## Monitoring & Health


- Health: `/actuator/health`
- Metrics: `/actuator/metrics`

## Build Artifacts

- Executable JAR is generated in the `target/` directory.

## Future Enhancements

- Authentication & Authorization (OAuth2 / JWT)
- Calendar integrations (Google / Outlook)
- Notification service (Email / SMS)
- Advanced availability rules

## License

This project is licensed under the MIT License.

