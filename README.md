
# Locates Lite - Logistics & Shipment Tracking System

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.1-green)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Project Overview

Locates Lite is a backend logistics and shipment tracking system
designed to manage shipments throughout their delivery lifecycle.

The project uses Java, Spring Boot, REST APIs, MySQL and Docker,
with a planned event-driven microservices architecture.

## Project Status

Under active development.

The core Shipment Service, database integration, shipment lifecycle
validation and Swagger/OpenAPI documentation are implemented.

REST APIs have been manually tested using Postman, and the shipment
listing endpoint has also been verified using Swagger UI.

## Implemented Features

- Shipment creation and management
- Automatic unique tracking number generation using UUID
- Retrieve all shipments
- Search shipment by tracking number
- Shipment status management
- Shipment lifecycle transition validation
- Prevention of invalid status transitions
- Shipment cancellation support
- Request validation using Jakarta Validation
- Centralized global exception handling
- Structured JSON error responses
- MySQL database persistence
- Automatic creation and update timestamps
- Environment-based database configuration
- Docker Compose database setup
- Interactive Swagger/OpenAPI documentation
- Spring Boot Actuator integration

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

## Current Architecture

The Shipment Service follows a layered architecture to maintain
separation of concerns and improve maintainability.

```mermaid
flowchart TD
    A[Client / Postman / Swagger UI] --> B[Shipment Controller]
    B --> C[Shipment Service]
    C --> D[Shipment Repository]
    D --> E[(MySQL Database)]
    B -. Exception Handling .-> F[Global Exception Handler]
```

## Project Structure

```text
locates-lite/
├── docs/
│   └── swagger-ui.png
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
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Swagger / OpenAPI Documentation

Locates Lite provides interactive API documentation using Swagger UI
and OpenAPI 3.1.

Developers can explore endpoints, inspect request and response schemas,
and execute API requests directly from the browser.

![Locates Lite Swagger UI](docs/swagger-ui.png)

### Documentation Links

Available when the Shipment Service is running locally:

- Swagger UI: http://localhost:8081/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs
- Application Health: http://localhost:8081/actuator/health

## REST API Endpoints

| Method | Endpoint | Description | Success Code |
|--------|----------|-------------|--------------|
| POST | `/api/v1/shipments` | Create a new shipment | 201 |
| GET | `/api/v1/shipments` | Retrieve all shipments | 200 |
| GET | `/api/v1/shipments/{trackingNumber}` | Find shipment by tracking number | 200 |
| PATCH | `/api/v1/shipments/{trackingNumber}/status` | Update shipment status | 200 |

## Shipment Lifecycle

Shipment status transitions are validated to prevent invalid
business operations.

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

Invalid status transitions return HTTP 409 Conflict.

## Example API Requests

### Create Shipment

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

### Update Shipment Status

PATCH `/api/v1/shipments/{trackingNumber}/status`

```json
{
  "status": "PICKED_UP"
}
```

Expected response: `200 OK`

Use the tracking number returned by the create shipment endpoint.

## Exception Handling

The application uses centralized exception handling to return
structured error responses.

| HTTP Status | Description |
|-------------|-------------|
| 200 OK | Successful retrieval or update |
| 201 Created | Shipment created successfully |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Shipment does not exist |
| 409 Conflict | Invalid shipment status transition |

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

### 4. Run Shipment Service

Windows PowerShell:

```powershell
cd shipment-service
.\mvnw.cmd spring-boot:run
```

Alternatively, if Maven is installed:

```powershell
mvn spring-boot:run
```

The Shipment Service runs on:

http://localhost:8081

### 5. Explore the APIs

Open Swagger UI:

http://localhost:8081/swagger-ui/index.html

## Testing

Manual API testing covers shipment creation, retrieval,
status updates and invalid lifecycle transitions.

Run the existing automated tests using:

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
- [x] API descriptions and response documentation
- [x] Swagger shipment listing API verification

### Phase 3 - Microservices and Event Streaming

- [ ] Tracking Microservice
- [ ] Apache Kafka event integration
- [ ] Event-driven shipment tracking
- [ ] Redis caching

### Phase 4 - Security and Quality

- [ ] Spring Security
- [ ] JWT authentication and authorization
- [ ] Spring AOP logging
- [ ] Comprehensive JUnit tests
- [ ] Mockito unit tests

### Phase 5 - DevOps

- [ ] Dockerization of microservices
- [ ] Complete multi-service Docker Compose setup
- [ ] GitHub Actions CI/CD

## Author

**Nirmal Neve**

Software Developer

GitHub: [Nirmal2104](https://github.com/Nirmal2104)

---

This project is under active development and demonstrates
backend engineering, REST API design, database integration,
business validation and planned microservices architecture.
