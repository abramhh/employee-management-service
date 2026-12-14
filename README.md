# Employee Management Service

REST microservice to create, query, update, search and delete employees, built with Java 17 and Spring Boot 2.7.

It includes request validation, a uniform error contract, optimistic locking for concurrent updates, versioned database migrations, HTTP Basic security with roles, request logging with correlation ids, and OpenAPI documentation.

## Contents

- [Tech stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Quick start (H2, no dependencies)](#quick-start-h2-no-dependencies)
- [Running with MySQL](#running-with-mysql)
- [Configuration](#configuration)
- [Security](#security)
- [API](#api)
- [Error responses](#error-responses)
- [Testing](#testing)
- [Logging](#logging)
- [Project structure](#project-structure)
- [Design decisions](#design-decisions)
- [Branching strategy](#branching-strategy)

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 2.7.18 (Web, Validation, Data JPA, Security, Actuator) |
| Persistence | Hibernate, H2 (default profile and tests), MySQL 8 (`mysql` profile) |
| Migrations | Flyway |
| Mapping | MapStruct |
| Documentation | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, AssertJ, Spring Boot Test, Spring Security Test |
| Build | Maven (wrapper included) |
| Containers | Docker Compose (MySQL) |

## Prerequisites

- **JDK 17.** The build does not work with newer JDKs (Spring Boot 2.7 and Lombok do not support them). Check with `./mvnw -v`.
- **Docker**, only to run with MySQL.

Maven does not need to be installed: use the wrapper (`./mvnw`, or `mvnw.cmd` on Windows).

## Quick start (H2, no dependencies)

The default profile uses an in-memory H2 database, so no external service is needed.

```bash
# 1. Credentials of the API users (see "Configuration")
cp .env.example .env          # then edit the passwords
set -a; source .env; set +a   # export the variables to the current shell

# 2. Run
./mvnw spring-boot:run
```

| Resource | URL |
|---|---|
| API | http://localhost:8080/api/v1/employees |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI document | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |
| H2 console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:employeedb`, user `sa`, empty password) |

Data is lost when the application stops.

## Running with MySQL

```bash
# 1. Variables (only the first time)
cp .env.example .env          # set your own passwords

# 2. Start MySQL and wait until it is healthy
docker compose up -d
docker compose ps

# 3. Run the application with the "mysql" profile
set -a; source .env; set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Flyway creates the schema on startup (`src/main/resources/db/migration`). To start over with an empty database: `docker compose down -v`.

> MySQL only reads the credentials when its volume is created. If you change them in `.env`, run `docker compose down -v` before starting it again.

## Configuration

All secrets come from environment variables; none is stored in the repository. `.env.example` lists every variable and `.env` (git-ignored) holds the real values.

| Variable | Used by | Default |
|---|---|---|
| `APP_USER_USERNAME` | Read-only API user | `user` |
| `APP_USER_PASSWORD` | Read-only API user | **required** |
| `APP_ADMIN_USERNAME` | Admin API user | `admin` |
| `APP_ADMIN_PASSWORD` | Admin API user | **required** |
| `DB_HOST` | `mysql` profile | `localhost` |
| `DB_PORT` | `mysql` profile | `3306` |
| `DB_NAME` | `mysql` profile and Docker Compose | `employeedb` |
| `DB_USER` | `mysql` profile and Docker Compose | `employee_user` |
| `DB_PASSWORD` | `mysql` profile and Docker Compose | **required** |
| `DB_ROOT_PASSWORD` | Docker Compose (MySQL root) | **required** |

Required values have no default on purpose: the application (or Docker Compose) refuses to start with a clear message instead of using a well-known password.

**Profiles**

| Profile | Database | Notes |
|---|---|---|
| default | H2 in memory | H2 console enabled, SQL logged |
| `mysql` | MySQL | Connection from environment variables, H2 console disabled |

## Security

The API uses **HTTP Basic** authentication with two in-memory users, whose passwords are hashed with BCrypt at startup.

| Endpoint | `USER` | `ADMIN` | Anonymous |
|---|---|---|---|
| `GET /api/v1/employees/**` | ✅ | ✅ | 401 |
| `POST`, `PUT`, `DELETE /api/v1/employees/**` | 403 | ✅ | 401 |
| Swagger UI, `/v3/api-docs` | ✅ | ✅ | ✅ |
| `GET /actuator/health` | ✅ | ✅ | ✅ |
| Any other path | 403 | 403 | 401 |

- The API is stateless (no HTTP session), so CSRF protection is disabled: credentials travel in the `Authorization` header of every request and are never sent automatically by a browser cookie.
- Everything not explicitly allowed is denied (`denyAll`).
- 401 and 403 responses use the same `ErrorResponse` body as the rest of the API, and their messages do not reveal whether a user exists.
- The `Authorization` header is masked in the logs.

```bash
curl -u "$APP_USER_USERNAME:$APP_USER_PASSWORD" http://localhost:8080/api/v1/employees
```

## API

Base path: `/api/v1/employees`. The full contract, with examples, is available in Swagger UI.

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| `GET` | `/` | List all employees | 200 | 401 |
| `GET` | `/{id}` | Get an employee | 200 | 400, 401, 404 |
| `POST` | `/` | Create one or more employees | 201 | 400, 401, 403 |
| `PUT` | `/{id}` | Partially update an employee | 200 | 400, 401, 403, 404, 409 |
| `DELETE` | `/{id}` | Delete an employee | 204 | 400, 401, 403, 404 |
| `GET` | `/search?name={name}` | Partial, case-insensitive search by first name | 200 | 400, 401 |

**Data format**

- Dates use `dd-MM-yyyy` (e.g. `20-05-1990`); the registration timestamp uses `dd-MM-yyyy HH:mm:ss` in UTC.
- `id`, `age`, `registrationDate` and `version` are generated by the server and ignored if sent. Age is calculated from the birth date.
- `gender`: `MALE` or `FEMALE`.

**Create** (one or several employees in the same request, from 1 to 100; atomic: either all are saved or none):

```bash
curl -u "$APP_ADMIN_USERNAME:$APP_ADMIN_PASSWORD" -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '[{
        "firstName": "John",
        "paternalLastName": "Doe",
        "maternalLastName": "Smith",
        "gender": "MALE",
        "birthDate": "20-05-1990",
        "jobTitle": "Backend Developer"
      }]'
```

**Update** (only the fields sent are changed; `version` is required):

```bash
curl -u "$APP_ADMIN_USERNAME:$APP_ADMIN_PASSWORD" -X PUT http://localhost:8080/api/v1/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"jobTitle": "Tech Lead", "version": 0}'
```

`version` implements **optimistic locking**: send the version you read. If the employee was modified in the meantime, the update is rejected with **409 Conflict** and must be retried after reading it again.

## Error responses

Every error returns the same body:

```json
{
  "timestamp": "14-12-2026 10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/employees",
  "fieldErrors": [
    { "field": "employees[0].firstName", "message": "First name is required" }
  ]
}
```

| Status | When |
|---|---|
| 400 | Invalid fields, wrong date format, unknown enum value, malformed JSON, invalid or missing parameters |
| 401 | Missing or invalid credentials |
| 403 | The user's role does not allow the operation |
| 404 | The employee does not exist |
| 409 | Stale version (concurrent update) or data integrity violation |
| 500 | Unexpected error; internal details are logged but never returned |

## Testing

```bash
./mvnw clean verify
```

| Suite | Type | What it covers |
|---|---|---|
| `EmployeeControllerTest` | `@WebMvcTest` | HTTP contract: status codes, JSON (compared against fixtures), validation and error responses |
| `EmployeeRepositoryTest` | `@DataJpaTest` | Mapping, Flyway schema, search, constraints, version increment |
| `EmployeeServiceImplTest` | Mockito | Business flow, not-found and version-conflict handling |
| `RequestLoggingFilterTest` | Unit | Correlation id, header masking, MDC cleanup |
| `AgeCalculatorTest` | Unit | Age boundaries, leap years |

JSON fixtures used by the controller tests are in `src/test/resources/json`.

A Postman collection with automated checks is available in `postman/`. Import it, set the `baseUrl` variable and run it with the Collection Runner.

## Logging

Configured in `application.yaml`:

- Console and rolling file (`logs/employee-management-service.log`, 10 MB per file, 7 days, 100 MB total).
- Every request gets a **correlation id**, taken from the `X-Correlation-Id` header when it is valid or generated otherwise. It appears in every log line of the request and is returned in the response header.
- Requests are logged with their headers; `Authorization`, cookies and API keys are masked.
- Responses are logged with their status and duration.

## Project structure

```
com.babel.employee
├── config        Security, OpenAPI and configuration properties
├── constants     API paths, messages, validation and persistence limits
├── controller    EmployeeApi (HTTP contract and docs) and EmployeeController
├── dto           Request and response records
├── entity        JPA entity and enums
├── exception     Custom exceptions and global exception handler
├── filter        Request logging filter
├── mapper        MapStruct mapper
├── repository    Spring Data JPA repository
├── service       Service interface and implementation
└── util          Stateless helpers
```

## Design decisions

- **Layered architecture** (controller, service, repository) rather than hexagonal: the domain is a CRUD with few business rules. The service depends on interfaces and the API contract is isolated in `EmployeeApi`, so it could evolve towards ports and adapters if the rules grow.
- **DTOs instead of exposing the entity**: prevents mass assignment of server-managed fields and decouples the API from the database schema.
- **Age is persisted but always derived** from the birth date on insert and update, so both values stay consistent.
- **Partial update via PUT**, as the requirement asks. A JSON client cannot clear an optional field by sending `null`; JSON Merge Patch would be the formal alternative.
- **Hard delete**, as required. In a real HR system a soft delete (using the existing `active` flag) would be preferable for auditing.
- **Flyway owns the schema** and Hibernate only validates it (`ddl-auto: validate`).
- **Spring Boot 2.7** is used because the requirement asks for it. It is no longer supported; a production service should move to Spring Boot 3 (Jakarta EE namespace, Java 17 baseline).

## Branching strategy

Git Flow: `main` holds releases, `develop` integrates features, and each change is developed in a `feature/*` branch merged through a pull request.
