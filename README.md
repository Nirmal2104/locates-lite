
# Locates Lite - Logistics & Shipment Tracking System

A backend logistics and shipment tracking system built using Java,
Spring Boot, REST APIs, MySQL and Docker.

## Project Status

Under active development. The core Shipment Service is implemented
and tested using Postman.

## Implemented Features

- Shipment creation and management
- Automatic unique tracking number generation
- Retrieve all shipments
- Search shipment by tracking number
- Shipment status updates
- Request validation
- Global exception handling
- MySQL database persistence
- Automatic creation and update timestamps
- Environment-based database configuration

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- REST APIs
- MySQL
- Docker and Docker Compose
- Maven
- Postman
- Git and GitHub

## Architecture

Controller -> Service -> Repository -> MySQL Database

The application follows a layered architecture to maintain
separation of concerns and improve maintainability.

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/shipments | Create shipment |
| GET | /api/v1/shipments | Get all shipments |
| GET | /api/v1/shipments/{trackingNumber} | Find shipment |
| PATCH | /api/v1/shipments/{trackingNumber}/status | Update status |

## Shipment Lifecycle

CREATED -> PICKED_UP -> IN_TRANSIT -> OUT_FOR_DELIVERY -> DELIVERED

Cancellation is also supported in the shipment status model.

## Getting Started

### Prerequisites

- Java 25
- Docker Desktop
- Git
- Postman (optional)

### Clone the Repository

```bash
git clone https://github.com/Nirmal2104/locates-lite.git
cd locates-lite
```

### Configure Environment Variables

Copy `.env.example` to `.env` and configure your database passwords.

### Start MySQL

```bash
docker compose up -d
```

### Run Shipment Service (Windows)

```powershell
cd shipment-service
.\mvnw.cmd spring-boot:run
```

The application runs on http://localhost:8081

### Run Tests

```powershell
.\mvnw.cmd clean test
```

## Development Roadmap

- [x] Shipment Service
- [x] MySQL Integration
- [x] REST API Development
- [x] Request Validation
- [x] Global Exception Handling
- [ ] Complete Shipment Lifecycle Validation
- [ ] Tracking Microservice
- [ ] Apache Kafka Event Integration
- [ ] Redis Caching
- [ ] Spring Security and JWT Authentication
- [ ] Spring AOP Logging
- [ ] Swagger / OpenAPI Documentation
- [ ] Comprehensive JUnit and Mockito Tests
- [ ] Dockerization of Microservices
- [ ] GitHub Actions CI/CD

## Author

Nirmal Neve

GitHub: https://github.com/Nirmal2104
