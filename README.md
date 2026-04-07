# CareFlow AI

CareFlow AI is a production-style backend portfolio project built with Java 21 and Spring Boot 3.4 for managing healthcare care requests and waiting-list prioritization. It was designed to be defendable in junior backend interviews while still showing clean architecture, solid security, realistic domain modeling, database migrations, automated tests, containerization, and a pragmatic AI integration.

## Why This Project Matters

Healthcare intake and waiting-list workflows often break down in the same places:

- requests are registered inconsistently
- prioritization is subjective and hard to justify
- state changes are not properly audited
- systems expose fragile internal models
- adding intelligence usually means adding unnecessary complexity

CareFlow AI solves that with a single maintainable service that keeps the scope realistic and the implementation professional.

## Portfolio Value

This is not a generic CRUD demo. It demonstrates skills recruiters usually want to see in a junior backend/cloud profile:

- secure REST API design
- layered backend architecture
- DTO-based API contracts
- PostgreSQL schema migration with Flyway
- JWT authentication with BCrypt password hashing
- validation and centralized exception handling
- test coverage with Mockito and Testcontainers
- Dockerized local environment
- CI-ready GitHub Actions pipeline
- a simple, replaceable AI adapter that is easy to explain in interviews

## Core Features

- user authentication with JWT
- patient registration and soft deletion
- professional registration and lookup
- care request creation, assignment, filtering, and status management
- status transition validation with audit history
- AI-assisted triage analysis with fallback local implementation
- OpenAPI/Swagger documentation
- development seed data for quick demo flows

## Architecture

The project follows a modular-by-feature structure. Each module keeps a clear internal separation between HTTP, business logic, persistence, DTOs, and mapping.

```text
src/main/java/com/chicoelias/careflow
|-- common
|-- auth
|-- patient
|-- professional
|-- request
|-- triage
`-- audit
```

Within each feature module:

- `controller`: REST endpoints
- `service`: business rules and orchestration
- `repository`: JPA access
- `dto`: request/response contracts
- `mapper`: entity/DTO transformation
- `model`: entities and enums

Shared concerns live in `common`, including:

- JWT security configuration
- CORS configuration
- exception handling
- pagination wrapper
- application bootstrap helpers

## Tech Stack

- Java 21
- Spring Boot 3.4.4
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Validation
- PostgreSQL
- Flyway
- springdoc-openapi
- JUnit 5
- Mockito
- Testcontainers
- Docker
- Docker Compose
- GitHub Actions

## Domain Model

### User

Authenticated platform users with roles:

- `ADMIN`
- `STAFF`
- `PROFESSIONAL`

### Patient

Stores demographic and contact information. Uses soft delete to preserve traceability without physically removing business records.

### Professional

Represents healthcare professionals that can be assigned to requests.

### CareRequest

The central business entity. Each request belongs to a patient and supports:

- category
- status
- priority
- professional assignment
- AI-generated summary
- AI-suggested priority
- AI reasoning

### RequestHistory

Stores auditable status transitions with:

- previous status
- new status
- optional comment
- user who performed the change
- timestamp

## Business Rules Implemented

- every care request must belong to an existing patient
- status changes are audited
- invalid status transitions are rejected
- API responses never expose JPA entities directly
- request priority can be manually defined and AI-assisted
- input validation is enforced at the API boundary

## AI Integration

The triage layer is intentionally simple and replaceable.

- `TriageAiService` defines the integration contract
- `LocalMockTriageAiService` provides a deterministic default implementation
- triage output includes:
  - `aiSummary`
  - `aiSuggestedPriority`
  - `aiReason`

This design keeps the project functional without external APIs while still showing a clean extension point for a future Azure OpenAI or similar adapter.

## API Endpoints

### Authentication

- `POST /api/v1/auth/login`

### Patients

- `POST /api/v1/patients`
- `GET /api/v1/patients`
- `GET /api/v1/patients/{id}`
- `PUT /api/v1/patients/{id}`
- `DELETE /api/v1/patients/{id}`

### Professionals

- `POST /api/v1/professionals`
- `GET /api/v1/professionals`
- `GET /api/v1/professionals/{id}`

### Requests

- `POST /api/v1/requests`
- `GET /api/v1/requests`
- `GET /api/v1/requests/{id}`
- `PATCH /api/v1/requests/{id}/status`
- `PATCH /api/v1/requests/{id}/assign`
- `GET /api/v1/requests/search`

### Triage

- `POST /api/v1/triage/{requestId}/analyze`
- `POST /api/v1/triage/preview`

### Audit

- `GET /api/v1/requests/{id}/history`

## Security

- stateless JWT authentication
- BCrypt password hashing
- configurable CORS policy
- environment-based secrets
- protected endpoints by default
- centralized `401`, `403`, validation, and business error responses

## Local Development

### Prerequisites

- Java 21
- Maven 3.9+ or the included Maven Wrapper
- Docker Desktop

### Option 1: Run with Docker Compose

```bash
docker compose up --build
```

Available URLs:

- API: [http://localhost:8081](http://localhost:8081)
- Swagger UI: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

Note:

The host port is mapped to `8081` in Docker Compose to avoid collisions with already-used local services. The application still runs on port `8080` inside the container.

### Option 2: Run Locally Without Docker

Start PostgreSQL, export the variables from `.env.example`, and run:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/careflow` |
| `DB_USERNAME` | PostgreSQL username | `careflow` |
| `DB_PASSWORD` | PostgreSQL password | `careflow` |
| `JWT_SECRET` | Base64-encoded JWT secret | demo value for local use |
| `JWT_EXPIRATION_MILLIS` | token lifetime in milliseconds | `86400000` |
| `JWT_ISSUER` | JWT issuer claim | `careflow-ai` |
| `CORS_ALLOWED_ORIGINS` | comma-separated allowed origins | `http://localhost:3000,http://localhost:8080` |
| `TRIAGE_PROVIDER` | triage provider selector | `mock` |

## Demo Credentials

When the application runs with the `dev` profile, demo data is seeded automatically:

- `admin@careflow.local` / `Admin123!`
- `staff@careflow.local` / `Staff123!`
- `professional@careflow.local` / `Professional123!`

## Database and Migrations

- Flyway starts from `V1__initial_schema.sql`
- Hibernate uses `ddl-auto=validate`
- the schema is validated against mapped entities at runtime
- development seed data is loaded by profile

## Testing

Run all tests:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

The suite includes:

- unit tests for core services
- authentication/security coverage
- triage behavior coverage
- integration tests with PostgreSQL and Testcontainers

## Docker

The project includes:

- a multi-stage `Dockerfile`
- `docker-compose.yml` with app + PostgreSQL
- startup ordering with database health checks

## Continuous Integration

GitHub Actions pipeline includes:

- checkout
- Java 21 setup
- Maven dependency cache
- test execution
- package build

## Suggested Demo Flow

For a GitHub reviewer or interviewer, a strong walkthrough is:

1. log in with demo admin credentials
2. list seeded patients and requests
3. create a new patient
4. create a care request for that patient
5. preview triage
6. run persisted triage analysis
7. update the request status
8. inspect the request history endpoint

## Future Improvements

- refresh tokens and token revocation
- role-based authorization by endpoint/action
- richer audit coverage beyond status changes
- observability with Actuator and metrics
- external AI provider adapter implementation
- deployment manifests for cloud environments

## Why It Is Interview-Ready

CareFlow AI is intentionally scoped to be explainable under pressure. You can defend:

- why it is a monolith and not a microservice system
- why DTOs are separated from entities
- why Flyway is used instead of auto-DDL
- why status transitions are explicit
- why audit history matters in healthcare workflows
- why the AI integration is abstracted behind an interface
- why the local fallback is a better portfolio choice than hard-coding an external API dependency

## Publishing Checklist

- initialize Git if the folder is not already a repository
- verify `.env` is not committed
- verify `target/` and `.m2repo/` are not committed
- run `./mvnw test`
- run `docker compose up --build`
- create the GitHub repository
- push `main`
- add repository topics such as `java`, `spring-boot`, `postgresql`, `docker`, `jwt`, `testcontainers`, `backend`, and `portfolio`

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
