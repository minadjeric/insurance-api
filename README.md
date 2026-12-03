# Insurance API

[![CI](https://github.com/minadjeric/insurance-api/actions/workflows/ci.yml/badge.svg)](https://github.com/minadjeric/insurance-api/actions/workflows/ci.yml)

A REST API for managing insurance clients and their policies, built with Java and Spring Boot.
It covers full CRUD operations with input validation, consistent error responses and integration tests.

## Tech stack

- Java 17
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- PostgreSQL 17 in Docker, started automatically via Docker Compose
- Flyway database migrations
- JUnit 5 + MockMvc integration tests against a real PostgreSQL (Testcontainers)
- H2 profile for running without Docker
- Maven (wrapper included)
- GitHub Actions CI

## Getting started

Requirements: JDK 17+ and Docker. Maven is not required - the project ships with the Maven wrapper.

```bash
# run the application (starts PostgreSQL from compose.yaml automatically)
./mvnw spring-boot:run

# run the tests (each run uses a throwaway PostgreSQL container)
./mvnw test
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

The API starts on `http://localhost:8080`. The database schema and sample data come from the Flyway
migrations in [db/migration](src/main/resources/db/migration). Data is kept in a Docker volume between restarts.

A small built-in UI at `http://localhost:8080/` lists clients and policies: click a client to filter their
policies, add or edit clients, and add or remove policies - no extra tooling, plain HTML/JS over the API.

### Running without Docker

Activate the `h2` profile to use an in-memory H2 database instead (data is reset on every restart):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# tests on H2 (macOS/Linux)
SPRING_PROFILES_ACTIVE=h2 ./mvnw test
```

```powershell
# tests on H2 (Windows PowerShell)
$env:SPRING_PROFILES_ACTIVE="h2"; .\mvnw.cmd test
```

With the `h2` profile the H2 console is available at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:insurancedb`, user `sa`, empty password).

## API endpoints

### Clients

| Method | Path                        | Description                     |
|--------|-----------------------------|---------------------------------|
| GET    | `/api/clients`              | List all clients                |
| GET    | `/api/clients/{id}`         | Get a client by id              |
| GET    | `/api/clients/{id}/policies`| List policies of a client       |
| POST   | `/api/clients`              | Create a client                 |
| PUT    | `/api/clients/{id}`         | Update a client                 |
| DELETE | `/api/clients/{id}`         | Delete a client (no policies)   |

### Policies

| Method | Path                 | Description          |
|--------|----------------------|----------------------|
| GET    | `/api/policies`      | List all policies    |
| GET    | `/api/policies/{id}` | Get a policy by id   |
| POST   | `/api/policies`      | Create a policy      |
| PUT    | `/api/policies/{id}` | Update a policy      |
| DELETE | `/api/policies/{id}` | Delete a policy      |

### Example requests

Create a client:

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Ana","lastName":"Petrovic","email":"ana@example.com","dateOfBirth":"1990-04-12"}'
```

Create a policy for that client:

```bash
curl -X POST http://localhost:8080/api/policies \
  -H "Content-Type: application/json" \
  -d '{"policyNumber":"POL-2026-0100","type":"AUTO","premium":450.00,"startDate":"2026-01-01","endDate":"2026-12-31","clientId":1}'
```

## Business rule: client tiers

Each client response carries `totalPremium` (the sum of all their policies' premiums) and a `tier`:
clients whose total premium exceeds **500** are `GOLD`, everyone else is `STANDARD`.
The rule lives in `ClientService` and is covered by an integration test
(`clientBecomesGoldWhenPremiumsExceedThreshold`).

## Error handling

The API returns structured JSON errors:

- `400 Bad Request` - validation failures, with a `fieldErrors` map per field
- `404 Not Found` - unknown client or policy id
- `409 Conflict` - duplicate unique values (email, policy number), or deleting a client that still has policies

## Tests

Integration tests exercise the full HTTP, controller, service, repository and database flow
with MockMvc and a rollback per test. They run against a real PostgreSQL started by
[Testcontainers](https://testcontainers.com/), with the same Flyway migrations as the application:

```bash
./mvnw test
```

Tests also run automatically on every push via GitHub Actions.
