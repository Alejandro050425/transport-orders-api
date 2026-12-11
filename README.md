# Transport Orders API

REST API developed with **Java 17**, **Spring Boot 3.3.5**, **Spring Security (JWT)**, **Spring Data JPA**, **Swagger / OpenAPI 3**, **JUnit 5 + Mockito**, and **Docker**.

## How to Run

### Option 1: Locally with Maven (H2 in-memory DB)
```bash
mvn clean test
mvn spring-boot:run
```

### Option 2: With Docker Compose (PostgreSQL 16 + API)
```bash
docker compose up --build
```

## Authentication & Swagger UI
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Login endpoint: `POST /api/auth/login`
- Default credentials:
  - **username:** `admin`
  - **password:** `admin123`

Use the returned JWT Bearer token in Swagger (`Authorize`) or in the `Authorization: Bearer <token>` header.
