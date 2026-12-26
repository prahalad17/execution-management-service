# LifeTrack Execution Management Service

The Execution Management Service (EMS) gives a person a clear record of the gap between **what they intended to do** and
**what they say actually happened**. Its V1 purpose is to make day-to-day execution visible: capture an intention,
record an outcome, and keep both facts available for later review.

This service focuses on the execution layer of life. It can represent a small concrete intention such as taking a walk
or studying, as well as an intention to avoid a behavior. It does not decide a person's goals or why those goals matter.
It provides a standalone place to express and record execution without requiring a goal, habit, health, or project
system.

## Why this service exists

Knowing what matters does not guarantee that the related actions happen. Important actions can be postponed or
forgotten; an intended action may never take place; a behavior someone meant to avoid may continue. If intention and
reality are not recorded separately, it is difficult to see that gap clearly.

EMS is intended to provide that simple bridge:

```text
What I intend to do or avoid
             ↓
       Action Plan
             ↓
What I record as having happened
             ↓
       Action Entry
```

The service is domain-agnostic. A walk can matter to health, a goal, or a personal routine, but V1 only needs to
represent the execution itself. This keeps the service independently useful and leaves room for other systems to provide
context later.

## The V1 model

V1 has two distinct records:

| Record           | What it represents                                     | V1 types           |
|------------------|--------------------------------------------------------|--------------------|
| **Action Plan**  | An intention and its relevant execution time or window | `DO` or `AVOID`    |
| **Action Entry** | A reported action or outcome at a particular time      | `DID` or `AVOIDED` |

For example, a user can create an Action Plan to **avoid smoking today**. If they later record that they avoided
smoking, that becomes an Action Entry with type `AVOIDED`. For an intended walk, the plan might be `DO`, with a later
`DID` entry recording the walk.

An Action Plan and an Action Entry are related, but one does not turn into the other. A plan keeps the original
intention; an entry keeps the record of what happened. Entries may be linked to a plan, but they can also be recorded on
their own when something happened without being planned. One plan can be associated with multiple entries. Creating or
editing an entry does not automatically change the plan's status.

Plans begin as `ACTIVE`. A user can explicitly move an active plan to `COMPLETED`, `MISSED`, or `CANCELLED`. These
statuses describe the plan's lifecycle; `DID` and `AVOIDED` describe the kind of recorded entry. V1 does not
automatically decide whether an entry fulfills a plan or mark plans missed when their time window passes.

## What V1 includes

- Create, view, update, list, and delete Action Plans and Action Entries.
- Filter and paginate each user's records.
- Optionally associate an entry with a plan owned by the same user.
- Preserve separate intention and execution histories.
- Protect records by user ownership and prevent stale updates with a version check.

V1 is the execution core, not a full productivity or life-management platform. It does not include recurring scheduling,
goal or habit management, purpose modeling, behavioral analysis, automatic plan matching, or integrations with external
systems. Purpose and broader context remain possible future extensions; they are not implemented V1 concepts.

## API overview

Business endpoints are under `/api/v1`:

| Resource          | Main operations                                                           |
|-------------------|---------------------------------------------------------------------------|
| `/action-plans`   | Create and list plans; get, update, change status, or delete a plan by ID |
| `/action-entries` | Create and list entries; get, update, or delete an entry by ID            |

Lists support pagination and documented filters. Updates and status changes require the current `version`. The
authenticated user's UUID is used as the owner; callers do not provide an owner ID. See Swagger UI for request and
response details.

## Run locally

With Docker Compose, start the service and PostgreSQL:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The API listens on port `8080`. Swagger UI is
at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html), and the health endpoint
is [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health).

To run the application with Maven while keeping PostgreSQL in Compose:

```powershell
docker compose up -d postgres
$env:APP_PROFILE = "local"
.\mvnw.cmd spring-boot:run
```

Local configuration is for development. User-owned operations require an authenticated UUID subject. Configure
`OAUTH2_ISSUER_URI` and `OAUTH2_AUDIENCES` and provide a valid bearer token when using an identity provider. Production
requires PostgreSQL, JWT issuer and audience settings, and deployment-managed secrets. The database schema is managed by
Flyway migrations in `src/main/resources/db/migration`.

## Implementation at a glance

EMS is a Java 25 / Spring Boot service using PostgreSQL, Spring Data JPA, Flyway, and OAuth2 JWT resource-server
support. It owns its records and database. The REST API is the boundary for clients; V1 does not include a frontend or
cross-service database access.

## Application structure

The Java source is organized by application layer. Action Plan and Action Entry code for each layer is kept together:

```text
com.base
├── controller       REST endpoints
├── dto
│   ├── request      API and search request models
│   └── response     API response models
├── entity           JPA entities and domain enums
├── repository       Spring Data repositories
├── service          Service interfaces
│   └── impl         Service implementations
├── config           Spring configuration
├── exception        API and domain exception handling
├── security         Authentication and current-user support
└── util             Shared helpers
```

## Domain documentation

The domain specifications provide the fuller rationale and design decisions:

- [Phase 0: Conceptual specification](docs/domain/Execution_Management_System_V1_Phase_0_Conceptual_Specification.md) —
  why the system exists and its longer-term direction.
- [Phase 1: Detailed domain specification](docs/domain/Execution_Management_System_V1_Phase_1_Detailed_Domain_Specification.md) —
  V1 concepts, rules, and lifecycle.
- [Phase 2: Database design](docs/domain/Execution_Management_System_V1_Phase_2_Database_Design_Specification.md) —
  tables, constraints, relationships, and indexes.
- [Phase 3: Entity design](docs/domain/Execution_Management_System_V1_Phase_3_Entity_Design_Specification.md) — Java and
  JPA entity model.
