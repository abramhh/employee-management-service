# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-15

First version of the Employee Management Service.

### Pull requests

| PR | Branch | Summary |
|---|---|---|
| [#1](https://github.com/abramhh/employee-management-service/pull/1) | `feature/employee-persistence` | Employee entity, repository, Flyway schema and database profiles |
| [#3](https://github.com/abramhh/employee-management-service/pull/3) | `feature/employee-crud` | REST API with validation, optimistic locking and uniform errors |
| [#4](https://github.com/abramhh/employee-management-service/pull/4) | `feature/api-docs` | OpenAPI documentation and Swagger UI |
| [#5](https://github.com/abramhh/employee-management-service/pull/5) | `feature/request-logging` | Request logging with correlation id and masked headers |
| [#6](https://github.com/abramhh/employee-management-service/pull/6) | `feature/security` | HTTP Basic security with roles, and README |
| [#7](https://github.com/abramhh/employee-management-service/pull/7) | `feature/logs` | Debug and startup logs |
| [#8](https://github.com/abramhh/employee-management-service/pull/8) | `feature/docker` | Docker image and application in Docker Compose |
| [#9](https://github.com/abramhh/employee-management-service/pull/9) | `feature/ci-pipeline` | GitHub Actions pipeline with tests and vulnerability scan |
| [#10](https://github.com/abramhh/employee-management-service/pull/10) | `feature/observability` | Actuator metrics, health probes and business metrics |
| [#11](https://github.com/abramhh/employee-management-service/pull/11) | `feature/docs` | README sections for Docker, CI and observability |
| [#12](https://github.com/abramhh/employee-management-service/pull/12) | `feature/changelog` | This changelog |

### Added

- Employee entity with first and middle name, paternal and maternal last names, age, gender, birth date, job title, registration date and active flag. ([#1](https://github.com/abramhh/employee-management-service/pull/1))
- Versioned database schema with Flyway; Hibernate only validates it. ([#1](https://github.com/abramhh/employee-management-service/pull/1))
- H2 in-memory database as the default profile and a `mysql` profile configured from environment variables, with MySQL in Docker Compose. ([#1](https://github.com/abramhh/employee-management-service/pull/1))
- Partial, case-insensitive search by first name. ([#1](https://github.com/abramhh/employee-management-service/pull/1))
- Age calculated from the birth date. ([#1](https://github.com/abramhh/employee-management-service/pull/1))
- REST endpoints to list, get, create (one or many in a single atomic request), partially update, delete and search employees. ([#3](https://github.com/abramhh/employee-management-service/pull/3))
- Request and response DTOs with Bean Validation, and a MapStruct mapper. ([#3](https://github.com/abramhh/employee-management-service/pull/3))
- Optimistic locking: updates require the current `version` and return 409 Conflict when it is stale. ([#3](https://github.com/abramhh/employee-management-service/pull/3))
- Global exception handler with a uniform `ErrorResponse` body, including field errors. ([#3](https://github.com/abramhh/employee-management-service/pull/3))
- `.env.example` with every required variable. ([#3](https://github.com/abramhh/employee-management-service/pull/3))
- OpenAPI documentation with examples, available in Swagger UI. ([#4](https://github.com/abramhh/employee-management-service/pull/4))
- Request logging filter: correlation id from the `X-Correlation-Id` header (or generated), added to every log line and returned in the response. ([#5](https://github.com/abramhh/employee-management-service/pull/5))
- Logging configured in YAML, with a rolling log file. ([#5](https://github.com/abramhh/employee-management-service/pull/5))
- Debug logs in the service and a startup log of the loaded users. ([#7](https://github.com/abramhh/employee-management-service/pull/7))
- README with setup, configuration, API, security and design decisions. ([#6](https://github.com/abramhh/employee-management-service/pull/6))
- Multi-stage Dockerfile with layered jar, non-root user, container-aware memory and health check. ([#8](https://github.com/abramhh/employee-management-service/pull/8))
- Application service in Docker Compose, started once MySQL is healthy. ([#8](https://github.com/abramhh/employee-management-service/pull/8))
- GitHub Actions pipeline: build and tests, dependency vulnerability scan with Trivy, and Docker image build. ([#9](https://github.com/abramhh/employee-management-service/pull/9))
- Actuator endpoints: detailed health for admins, liveness and readiness probes, build info, and metrics in JSON and Prometheus format. ([#10](https://github.com/abramhh/employee-management-service/pull/10))
- HTTP latency histograms and p95/p99 percentiles. ([#10](https://github.com/abramhh/employee-management-service/pull/10))
- Business metrics `employees.created` and `employees.deleted`. ([#10](https://github.com/abramhh/employee-management-service/pull/10))
- README sections for Docker, CI/CD and observability, and the pipeline status badge. ([#11](https://github.com/abramhh/employee-management-service/pull/11))

### Security

- HTTP Basic authentication with BCrypt-hashed in-memory users: `USER` can read and `ADMIN` can also write. Any path not explicitly allowed is denied. ([#6](https://github.com/abramhh/employee-management-service/pull/6))
- 401 and 403 responses use the same `ErrorResponse` body and do not reveal whether a user exists. ([#6](https://github.com/abramhh/employee-management-service/pull/6))
- Credentials only come from environment variables; required passwords have no default. ([#3](https://github.com/abramhh/employee-management-service/pull/3), [#6](https://github.com/abramhh/employee-management-service/pull/6))
- `Authorization`, cookie and API key headers are masked in the logs, and logged values are protected against log injection. ([#5](https://github.com/abramhh/employee-management-service/pull/5))
- Metrics endpoints require authentication; only the needed actuator endpoints are exposed. ([#10](https://github.com/abramhh/employee-management-service/pull/10))
- The CI pipeline has read-only access to the repository and scans dependencies for known vulnerabilities. ([#9](https://github.com/abramhh/employee-management-service/pull/9))

### Changed

- Maven wrapper pinned to 3.9.11. ([#1](https://github.com/abramhh/employee-management-service/pull/1))

[1.0.0]: https://github.com/abramhh/employee-management-service/releases/tag/v1.0.0
