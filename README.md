# Insurance API

[![CI](https://github.com/minadjeric/insurance-api/actions/workflows/ci.yml/badge.svg)](https://github.com/minadjeric/insurance-api/actions/workflows/ci.yml)

A REST API for managing insurance clients and their policies, built with Java and Spring Boot.
It covers full CRUD operations with input validation, consistent error responses and integration tests.

## Tech stack

- Java 17
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- H2 in-memory database (no setup needed - the app runs out of the box)
- JUnit 5 + MockMvc integration tests
- Maven (wrapper included)
- GitHub Actions CI

## Getting started

Requirements: JDK 17+. Maven is not required - the project ships with the Maven wrapper.

```bash
# run the application
./mvnw spring-boot:run

# run the tests
./mvnw test
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

The API starts on `http://localhost:8080` with sample data loaded from [data.sql](src/main/resources/data.sql).
A small built-in UI at `http://localhost:8080/` lists clients and policies: click a client to filter their
policies, add or edit clients, and add or remove policies - no extra tooling, plain HTML/JS over the API.
The H2 console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:insurancedb`, user `sa`, empty password).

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

Integration tests exercise the full HTTP → controller → service → repository → database flow
with MockMvc and a rollback per test:

```bash
./mvnw test
```

Tests also run automatically on every push via GitHub Actions.
