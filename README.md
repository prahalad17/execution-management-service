# LifeTrack Execution Management Service

EMS V1 is an independently deployable Spring Boot service for user-owned Action Plans (intention) and Action Entries (recorded execution). It uses Java 25, PostgreSQL, Flyway, Keycloak JWT resource-server security, JPA auditing, and SpringDoc.

## Run locally

Copy `.env.example` to `.env`, then run `docker compose up --build`. The service listens on port 8080; Swagger UI is at `/swagger-ui.html` and health is at `/actuator/health`. Local credentials and anonymous mode are for development only. Production requires PostgreSQL settings plus `OAUTH2_ISSUER_URI` and `OAUTH2_AUDIENCES`; set the `prod` profile and inject secrets through the deployment secret provider.

For a Maven run, start PostgreSQL and use `./mvnw spring-boot:run` (PowerShell: `./mvnw.cmd spring-boot:run`). The V1 Flyway migration is `src/main/resources/db/migration/V1__create_execution_domain.sql`.

## API

All business endpoints use `/api/v1`. User ownership is derived from the authenticated JWT `sub`, which must be a UUID as specified by the domain model. Records are always queried by both ID and owner. IDs, owner fields, and audit fields are not accepted in request bodies. Updates require the response `version` to prevent stale writes.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/action-plans` | Create an ACTIVE plan |
| GET | `/api/v1/action-plans/{id}` | Read an owned plan |
| GET | `/api/v1/action-plans` | Paginated list; optional `status`, `intentionType`, `q`, `page`, `size`, `sort`, `direction` |
| PUT | `/api/v1/action-plans/{id}` | Update plan details with `version` |
| PATCH | `/api/v1/action-plans/{id}/status` | Move ACTIVE plan to COMPLETED, MISSED, or CANCELLED |
| DELETE | `/api/v1/action-plans/{id}` | Delete plan; linked entries remain unlinked |
| POST | `/api/v1/action-entries` | Create an entry with optional `actionPlanId` |
| GET | `/api/v1/action-entries/{id}` | Read an owned entry |
| GET | `/api/v1/action-entries` | Paginated list; optional `actionType`, `q`, `page`, `size`, `sort`, `direction` |
| PUT | `/api/v1/action-entries/{id}` | Update entry with `version` |
| DELETE | `/api/v1/action-entries/{id}` | Delete entry |

Successful creates return 201, reads and updates return 200, deletes return 204. Errors use the base RFC 9457-style `application/problem+json` contract. A missing or foreign-owned ID returns 404. No Action Entry creation or update changes its plan lifecycle automatically.

## Verification

Run `./mvnw --batch-mode verify`. PostgreSQL migration, ownership, relation, and auditing tests use Testcontainers and are skipped when Docker is unavailable. `docker compose up --build` validates the local image and database startup path when Docker is available. Production deployment still needs a configured Keycloak client with an EMS audience and a UUID subject, deployment-managed secrets, and environment-specific readiness/migration policy.
