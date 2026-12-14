# Transport Orders API

REST API developed with **Java 17**, **Spring Boot 3.3.5**, **Spring Security (JWT)**, **Spring Data JPA**, **Swagger / OpenAPI 3**, **JUnit 5 + Mockito**, and **Docker**.
## Running with Docker

1. Start PostgreSQL and the API:
   ```bash
   docker compose up --build
## Architecture & Project Structure

```text
src/main/java/com/pase/transport
├── config/         # Security, OpenAPI, and web configuration
├── controller/     # REST endpoints (Auth, Orders, Drivers)
├── dto/            # Request/Response DTOs with validation constraints
├── exception/      # Global exception handling (@ControllerAdvice)
├── mapper/         # Entity-to-DTO mapping
├── model/          # JPA Entities (Order, Driver) and OrderStatus enum
├── repository/     # Spring Data JPA repositories
├── security/       # JWT authentication filter and token utilities
└── service/        # Core business logic and file storage
Use the returned JWT Bearer token in Swagger (`Authorize`) or in the `Authorization: Bearer <token>` header.
