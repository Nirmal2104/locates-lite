
# Locates Lite - Logistics & Shipment Tracking System

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.1-green)
![Architecture](https://img.shields.io/badge/Architecture-Microservices-purple)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Project Overview

Locates Lite is a backend logistics and shipment tracking system
designed to manage shipments throughout their delivery lifecycle.

The application consists of two independently running Spring Boot
microservices responsible for shipment management and tracking
event management.

The project demonstrates REST API development, microservices
architecture, database persistence, business validation,
exception handling and interactive API documentation.

Apache Kafka integration is planned to enable asynchronous
event-driven communication between the microservices.

## Project Status

Under active development.

Currently implemented:

- Shipment Service
- Tracking Service
- Independent database schemas
- Seven REST API endpoints
- Shipment lifecycle validation
- Tracking event history
- Latest tracking status retrieval
- Centralized exception handling
- Request validation
- Database indexing
- Swagger / OpenAPI documentation
- Spring Boot Actuator health monitoring
- Manual API testing using Postman

Both microservices currently operate independently.
Automatic event synchronization through Apache Kafka is planned.

## Microservices

| Service | Port | Database | Responsibility |
|---------|------|----------|----------------|
| Shipment Service | 8081 | shipment_db | Shipment creation, management and lifecycle validation |
| Tracking Service | 8082 | tracking_db | Tracking events, shipment history and latest status |

Both databases are hosted within a local MySQL Docker container.

## Implemented Features

### Shipment Service

- Create and manage shipments
- Automatic unique tracking number generation using UUID
- Retrieve all shipments
- Search shipment by tracking number
- Update shipment status
- Shipment lifecycle transition validation
- Prevention of invalid status transitions
- Shipment cancellation support
- Automatic creation and update timestamps
- MySQL database persistence

### Tracking Service

- Create shipment tracking events
- Retrieve complete shipment tracking history
- Retrieve latest shipment tracking event
- Track shipment status and location
- Store tracking event descriptions
- Chronological tracking event history
- Automatic event and creation timestamps
- Composite database index on tracking number and event time
- Independent tracking database schema

### Common Features

- RESTful API architecture
- Layered application design
- Request and response DTOs
- Jakarta Bean Validation
- Centralized global exception handling
- Structured JSON error responses
- Environment-based database configuration
- Docker Compose database setup
- Interactive Swagger / OpenAPI documentation
- Spring Boot Actuator integration
- Maven dependency management

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 25 | Backend programming |
| Spring Boot 4.2.0 | Application framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| MySQL 8.4 | Relational database |
| Jakarta Validation | Request validation |
| Docker | Containerization |
| Docker Compose | Database environment |
| Swagger / OpenAPI 3.1 | Interactive API documentation |
| Spring Boot Actuator | Application monitoring |
| Maven | Build and dependency management |
| Postman | Manual API testing |
| Git and GitHub | Version control |

### Planned Technologies

- Apache Kafka
- Redis
- Spring Security
- JWT
- Spring AOP
- JUnit
- Mockito
- GitHub Actions

## Current Architecture

The system consists of two independently running microservices.
Each service follows a layered architecture and maintains
its own database schema.

```mermaid
flowchart TD
    A[Client / Postman / Swagger UI]

    A --> B[Shipment Service - Port 8081]
    A --> C[Tracking Service - Port 8082]

    B --> D[Shipment Controller]
    D --> E[Shipment Business Layer]
    E --> F[Shipment Repository]
    F --> G[(shipment_db)]

    C --> H[Tracking Controller]
    H --> I[Tracking Business Layer]
    I --> J[Tracking Repository]
    J --> K[(tracking_db)]
```

### Planned Event-Driven Architecture

Apache Kafka will enable asynchronous communication
between Shipment Service and Tracking Service.

```mermaid
flowchart LR
    A[Shipment Service] --> B[Kafka Producer]
    B --> C[Apache Kafka]
    C --> D[Kafka Consumer]
    D --> E[Tracking Service]
    E --> F[(tracking_db)]
```

This architecture is planned and has not yet been implemented.

## Project Structure

```text
locates-lite/
├── docs/
│   ├── swagger-ui.png
│   └── tracking-swagger-ui.png
│
├── shipment-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/locateslite/shipment/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── enums/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── ShipmentServiceApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── tracking-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/locateslite/tracking/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── enums/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── TrackingServiceApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## REST API Endpoints

### Shipment Service - Port 8081

| Method | Endpoint | Description | Success Code |
|--------|----------|-------------|--------------|
| POST | `/api/v1/shipments` | Create a new shipment | 201 |
| GET | `/api/v1/shipments` | Retrieve all shipments | 200 |
| GET | `/api/v1/shipments/{trackingNumber}` | Find shipment by tracking number | 200 |
| PATCH | `/api/v1/shipments/{trackingNumber}/status` | Update shipment status | 200 |

### Tracking Service - Port 8082

| Method | Endpoint | Description | Success Code |
|--------|----------|-------------|--------------|
| POST | `/api/v1/tracking/events` | Create a tracking event | 201 |
| GET | `/api/v1/tracking/{trackingNumber}/history` | Retrieve complete tracking history | 200 |
| GET | `/api/v1/tracking/{trackingNumber}/latest` | Retrieve latest tracking event | 200 |

## Swagger / OpenAPI Documentation

Both microservices provide interactive API documentation
using Swagger UI and OpenAPI 3.1.

Developers can explore endpoints, inspect request and response
schemas and execute API requests directly from the browser.

### Shipment Service

![Shipment Service Swagger UI](docs/swagger-ui.png)

### Tracking Service

![Tracking Service Swagger UI](docs/tracking-swagger-ui.png)

### Documentation Links

| Resource | Shipment Service | Tracking Service |
|----------|------------------|------------------|
| Swagger UI | [Open Swagger](http://localhost:8081/swagger-ui/index.html) | [Open Swagger](http://localhost:8082/swagger-ui/index.html) |
| OpenAPI JSON | [API Docs](http://localhost:8081/v3/api-docs) | [API Docs](http://localhost:8082/v3/api-docs) |
| Health Check | [Health](http://localhost:8081/actuator/health) | [Health](http://localhost:8082/actuator/health) |

These links are accessible when the corresponding services
are running locally.

## Shipment Lifecycle

Shipment Service validates status transitions to prevent
invalid business operations.

```mermaid
flowchart TD
    A[CREATED] --> B[PICKED_UP]
    B --> C[IN_TRANSIT]
    C --> D[OUT_FOR_DELIVERY]
    D --> E[DELIVERED]
    A --> F[CANCELLED]
```

### Lifecycle Rules

| Current Status | Allowed Next Status |
|----------------|---------------------|
| CREATED | PICKED_UP, CANCELLED |
| PICKED_UP | IN_TRANSIT |
| IN_TRANSIT | OUT_FOR_DELIVERY |
| OUT_FOR_DELIVERY | DELIVERED |
| DELIVERED | No further transitions |
| CANCELLED | No further transitions |

Invalid shipment status transitions return HTTP 409 Conflict.

## Tracking Event History

Tracking Service stores shipment events to provide
visibility throughout the delivery lifecycle.

Example shipment journey:

| Status | Location | Description |
|--------|----------|-------------|
| CREATED | Pune | Shipment created successfully |
| PICKED_UP | Pune | Package collected from sender |
| IN_TRANSIT | Lonavala | Shipment is on the way to Mumbai |
| OUT_FOR_DELIVERY | Mumbai | Shipment is out for delivery |
| DELIVERED | Mumbai | Shipment delivered successfully |

Tracking events are currently created manually through the
Tracking Service API.

Automatic event creation and duplicate-event prevention
are planned as part of Kafka integration.

## Database Design

### Shipment Database

- Database: `shipment_db`
- Stores shipment information and current shipment status
- Maintains unique shipment tracking numbers
- Stores creation and update timestamps

### Tracking Database

- Database: `tracking_db`
- Table: `tracking_events`

| Column | Data Type | Description |
|--------|-----------|-------------|
| id | BIGINT | Auto-increment primary key |
| tracking_number | VARCHAR(50) | Shipment tracking identifier |
| status | ENUM | Shipment status |
| location | VARCHAR(150) | Shipment location |
| description | VARCHAR(500) | Tracking event description |
| event_time | DATETIME(6) | Time of tracking event |
| created_at | DATETIME(6) | Record creation timestamp |

### Database Indexing

Tracking Service uses a composite index:

```text
idx_tracking_number_event_time
(tracking_number, event_time)
```

The index supports efficient retrieval of shipment tracking
history and latest tracking events.

## Example API Requests

### 1. Create Shipment

POST `/api/v1/shipments`

```json
{
  "senderName": "Rahul Sharma",
  "receiverName": "Amit Patil",
  "origin": "Pune",
  "destination": "Mumbai"
}
```

Expected response: `201 Created`

### 2. Update Shipment Status

PATCH `/api/v1/shipments/{trackingNumber}/status`

```json
{
  "status": "PICKED_UP"
}
```

Expected response: `200 OK`

Use the tracking number returned by the create shipment endpoint.

### 3. Create Tracking Event

POST `/api/v1/tracking/events`

```json
{
  "trackingNumber": "LOC-TEST-001",
  "status": "CREATED",
  "location": "Pune",
  "description": "Shipment created successfully"
}
```

Expected response: `201 Created`

### 4. Retrieve Tracking History

GET `/api/v1/tracking/LOC-TEST-001/history`

Expected response: `200 OK`

Returns the stored tracking events in chronological order.

### 5. Retrieve Latest Tracking Event

GET `/api/v1/tracking/LOC-TEST-001/latest`

Expected response: `200 OK`

Returns the most recent tracking event for the shipment.

The tracking number must have existing tracking events
for these examples to return shipment data.

## Exception Handling

Both microservices use centralized exception handling
to return structured JSON error responses.

| HTTP Status | Description |
|-------------|-------------|
| 200 OK | Successful retrieval or update |
| 201 Created | Resource created successfully |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Shipment or tracking event does not exist |
| 405 Method Not Allowed | Unsupported HTTP method |
| 409 Conflict | Invalid shipment status transition |

### Example: Tracking Event Not Found

```json
{
  "timestamp": "2026-12-20T15:42:08Z",
  "status": 404,
  "error": "Not Found",
  "message": "Tracking event not found for: LOC-NOT-FOUND"
}
```

### Example: Request Validation Failure

```json
{
  "timestamp": "2026-12-20T18:38:10Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "status": "Shipment status is required",
    "trackingNumber": "Tracking number is required"
  }
}
```

## Getting Started

### Prerequisites

- Java 25
- Docker Desktop
- Git
- Maven (optional when using Maven Wrapper)
- Postman (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/Nirmal2104/locates-lite.git
cd locates-lite
```

### 2. Configure Environment Variables

Copy `.env.example` to `.env`.

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Configure the database credentials in the `.env` file.

Never commit the `.env` file or expose database credentials.

### 3. Start MySQL

Ensure Docker Desktop is running.

```bash
docker compose up -d
docker ps
```

MySQL is accessible locally on port `3307`.

### 4. Prepare the Tracking Database

Ensure that the `tracking_db` database exists and that
the configured MySQL application user has access to it.

If it has not already been initialized, connect to MySQL
using the root account:

```powershell
docker exec -it locates-lite-mysql mysql -u root -p
```

Enter the configured MySQL root password.

Execute the following SQL commands:

```sql
CREATE DATABASE IF NOT EXISTS tracking_db;

GRANT ALL PRIVILEGES ON tracking_db.*
TO 'locates_user'@'%';

FLUSH PRIVILEGES;

EXIT;
```

Replace `locates_user` with your configured MySQL username
if it differs from the default project configuration.

Hibernate creates or updates the application tables
when the services start.

### 5. Run Shipment Service

Open a terminal from the project root:

```powershell
cd shipment-service
.\mvnw.cmd spring-boot:run
```

Shipment Service runs on:

http://localhost:8081

### 6. Run Tracking Service

Open a separate terminal from the project root:

```powershell
cd tracking-service
.\mvnw.cmd spring-boot:run
```

Tracking Service runs on:

http://localhost:8082

Keep both terminals running.

### 7. Verify Application Health

Shipment Service:

http://localhost:8081/actuator/health

Tracking Service:

http://localhost:8082/actuator/health

Expected response:

```json
{
  "status": "UP"
}
```

### 8. Explore the APIs

Shipment Service Swagger UI:

http://localhost:8081/swagger-ui/index.html

Tracking Service Swagger UI:

http://localhost:8082/swagger-ui/index.html

## Testing

Manual API testing has been performed using Postman.

### Shipment Service

- Shipment creation
- Retrieve all shipments
- Search shipment by tracking number
- Valid shipment lifecycle transitions
- Invalid status transition handling
- Request validation
- Shipment not found handling

### Tracking Service

- Create tracking events
- Retrieve complete tracking history
- Retrieve latest tracking event
- Tracking event not found handling
- Invalid request validation
- Database persistence verification
- Database index verification

### Automated Testing

Run the existing tests from the respective service directory:

```powershell
.\mvnw.cmd clean test
```

Comprehensive JUnit and Mockito test coverage is planned.

## Development Roadmap

### Phase 1 - Core Shipment Service

- [x] Spring Boot project setup
- [x] MySQL integration
- [x] Docker Compose database setup
- [x] Shipment Service
- [x] REST API development
- [x] Request validation
- [x] Global exception handling
- [x] Shipment lifecycle validation
- [x] Manual Postman API testing

### Phase 2 - API Documentation

- [x] Swagger / OpenAPI integration
- [x] Custom OpenAPI configuration
- [x] Shipment Service API documentation
- [x] Tracking Service API documentation

### Phase 3 - Tracking Microservice

- [x] Independent Spring Boot microservice
- [x] Tracking database integration
- [x] Tracking event entity and repository
- [x] DTO implementation
- [x] Service layer implementation
- [x] Tracking REST controller
- [x] Tracking history API
- [x] Latest tracking event API
- [x] Composite database indexing
- [x] Request validation
- [x] Global exception handling
- [x] Postman API testing
- [x] Actuator health monitoring
- [x] Swagger documentation

### Phase 4 - Event-Driven Microservices

- [x] Apache Kafka integration
- [x] Kafka topic configuration
- [x] Shipment event producer
- [x] Tracking event consumer
- [x] Automatic tracking history generation
- [x] Invalid status transition handling
- [x] Missing request body exception handling
- [x] End-to-end Kafka integration testing
- [x] Postman collection documentation

### Phase 5 - Security and Quality

- [ ] Spring Security
- [ ] JWT authentication and authorization
- [ ] Spring AOP logging
- [ ] Comprehensive JUnit tests
- [ ] Mockito unit tests
- [ ] Integration testing

### Phase 6 - DevOps

- [ ] Dockerization of microservices
- [ ] Complete multi-service Docker Compose setup
- [ ] GitHub Actions CI
- [ ] Final end-to-end testing

## Author

**Nirmal Neve**

Software Developer

GitHub: [Nirmal2104](https://github.com/Nirmal2104)

---

This project is under active development and demonstrates
backend engineering, REST API design, microservices architecture,
database integration, business validation and API documentation,
with planned event-driven communication and security features.
