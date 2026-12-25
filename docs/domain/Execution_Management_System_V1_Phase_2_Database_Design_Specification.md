# Execution Management System

## Phase 2 --- Database Design Specification

**Document Status:** Final V1 Database Design\
**Scope:** Execution Management System core\
**Database:** PostgreSQL\
**V1 Tables:** `action_plan`, `action_entry`\
**Related Documents:** Phase 0 --- Conceptual Specification; Phase 1 ---
Detailed Domain Specification

------------------------------------------------------------------------

# 1. Purpose

This document defines the V1 persistence model for the Execution
Management System.

Phase 0 establishes the conceptual foundation of the system, and Phase 1
establishes the detailed V1 domain model.

Phase 2 translates those finalized domain decisions into a concrete
relational database design.

This document covers only database concerns:

-   database selection;
-   V1 tables;
-   columns and data types;
-   primary and foreign keys;
-   constraints;
-   indexes;
-   ownership representation;
-   temporal representation;
-   relationship behavior;
-   deletion behavior;
-   PostgreSQL DDL.

API design, JPA entities, service logic, UI design, and integration
contracts are outside the scope of this phase.

------------------------------------------------------------------------

# 2. Relationship to Previous Phases

The finalized V1 domain model is intentionally small:

``` text
Action Plan  →  intention
Action Entry →  recorded reality
```

An Action Entry may be associated with an Action Plan, but an Action
Entry can also exist independently.

The V1 implementation supports:

``` text
Action Plan intention types
    DO
    AVOID
```

and:

``` text
Action Entry action types
    DID
    AVOIDED
```

Action Plan lifecycle states are:

``` text
ACTIVE
COMPLETED
MISSED
CANCELLED
```

Purpose remains a future concept and is not persisted in V1.

Phase 2 must preserve these domain decisions rather than introduce new
domain abstractions.

------------------------------------------------------------------------

# 3. Database Decision

## 3.1 Selected Database

**PostgreSQL**

The V1 model is relational and requires:

-   primary keys;
-   foreign keys;
-   referential integrity;
-   transactions;
-   constraints;
-   indexes;
-   temporal data.

PostgreSQL provides these capabilities directly and provides a strong
foundation for the broader ecosystem of management systems planned
around the Execution Management System.

No advanced PostgreSQL-specific feature is required merely for V1. The
design intentionally uses a simple relational model.

------------------------------------------------------------------------

# 4. V1 Persistence Boundary

The Execution Management database contains only two domain tables:

``` text
action_plan
action_entry
```

The following are intentionally outside this database design:

-   User Management tables;
-   Purpose;
-   Goal Management;
-   Habit Management;
-   Fitness Management;
-   Health Management;
-   Project Management;
-   recurrence/scheduling entities;
-   external-domain entities.

------------------------------------------------------------------------

# 5. User Ownership Model

User identity is managed centrally by the User Management system.

The Execution Management database does **not** replicate the User table.

Both V1 domain tables store:

``` text
user_id
```

as the identifier of the owning user.

There is no local `users` table.

There is no database-level foreign key to the User Management database
because the user identity is owned outside this database boundary.

The Execution Management system is responsible for storing and using the
user identifier; the User Management system remains responsible for the
user entity itself.

------------------------------------------------------------------------

# 6. Action Plan Table

## 6.1 Purpose

`action_plan` stores an intended execution.

It represents:

``` text
Who?
What?
What kind of intention?
When?
Current lifecycle state?
```

## 6.2 Columns

  ------------------------------------------------------------------------------------------
  Column                 PostgreSQL Type Nullability    Default               Description
  ---------------------- --------------- -------------- --------------------- --------------
  `id`                   `UUID`          NOT NULL       Generated             Primary
                                                                              identifier

  `user_id`              `UUID`          NOT NULL       ---                   Owner's
                                                                              centralized
                                                                              user
                                                                              identifier

  `description`          `TEXT`          NOT NULL       ---                   What is
                                                                              intended

  `intention_type`       `VARCHAR(20)`   NOT NULL       ---                   `DO` or
                                                                              `AVOID`

  `execution_start_at`   `TIMESTAMPTZ`   NOT NULL       ---                   Start of
                                                                              intended
                                                                              execution
                                                                              context

  `execution_end_at`     `TIMESTAMPTZ`   NULL           `NULL`                End of
                                                                              intended
                                                                              execution
                                                                              context when
                                                                              applicable

  `status`               `VARCHAR(20)`   NOT NULL       `ACTIVE`              Current Action
                                                                              Plan lifecycle
                                                                              state

  `remarks`              `TEXT`          NULL           `NULL`                Common/base
                                                                              metadata

  `created_at`           `TIMESTAMPTZ`   NOT NULL       `CURRENT_TIMESTAMP`   Creation
                                                                              timestamp

  `updated_at`           `TIMESTAMPTZ`   NOT NULL       `CURRENT_TIMESTAMP`   Last update
                                                                              timestamp
  ------------------------------------------------------------------------------------------

## 6.3 Intention Type

Valid values:

``` text
DO
AVOID
```

`DO` represents an intended action.

`AVOID` represents an intended avoidance.

## 6.4 Status

Valid values:

``` text
ACTIVE
COMPLETED
MISSED
CANCELLED
```

The status represents the lifecycle state of the Action Plan.

It is intentionally separate from Action Entry's action type.

## 6.5 Temporal Model

The Action Plan uses an execution window:

``` text
execution_start_at
execution_end_at
```

The end boundary is nullable because not every V1 plan necessarily
requires an explicit end boundary.

Examples:

``` text
2026-12-01 18:00 → 2026-12-01 20:00
```

or a broader execution context:

``` text
2026-12-01 → 2026-12-31
```

The database preserves the temporal boundaries without introducing
recurrence or scheduling entities.

Constraint:

``` text
execution_end_at IS NULL
OR execution_end_at >= execution_start_at
```

------------------------------------------------------------------------

# 7. Action Entry Table

## 7.1 Purpose

`action_entry` stores recorded execution reality.

It represents:

``` text
Who?
What actually happened?
What type of action/outcome was recorded?
When?
Which Action Plan, if any, does it relate to?
```

## 7.2 Columns

  -------------------------------------------------------------------------------------------
  Column             PostgreSQL Type Nullability    Default               Description
  ------------------ --------------- -------------- --------------------- -------------------
  `id`               `UUID`          NOT NULL       Generated             Primary identifier

  `user_id`          `UUID`          NOT NULL       ---                   Owner's centralized
                                                                          user identifier

  `action_plan_id`   `UUID`          NULL           `NULL`                Optional associated
                                                                          Action Plan

  `description`      `TEXT`          NOT NULL       ---                   What was actually
                                                                          recorded

  `action_type`      `VARCHAR(20)`   NOT NULL       ---                   `DID` or `AVOIDED`

  `occurred_at`      `TIMESTAMPTZ`   NOT NULL       ---                   When the recorded
                                                                          execution/outcome
                                                                          occurred

  `remarks`          `TEXT`          NULL           `NULL`                Common/base
                                                                          metadata

  `created_at`       `TIMESTAMPTZ`   NOT NULL       `CURRENT_TIMESTAMP`   Creation timestamp

  `updated_at`       `TIMESTAMPTZ`   NOT NULL       `CURRENT_TIMESTAMP`   Last update
                                                                          timestamp
  -------------------------------------------------------------------------------------------

## 7.3 Action Type

Valid values:

``` text
DID
AVOIDED
```

`DID` represents a recorded performed action.

`AVOIDED` represents a recorded avoided behavior.

Action Entry does not have a separate lifecycle status in V1.

## 7.4 Temporal Model

V1 uses a single:

``` text
occurred_at
```

The domain requires a meaningful timestamp for the recorded entry. V1
does not persist a separate duration or execution interval.

More advanced execution measurement can be introduced later if a
concrete domain requirement emerges.

------------------------------------------------------------------------

# 8. Action Plan --- Action Entry Relationship

The relationship is:

``` text
Action Plan 1 ───── 0..N Action Entries
```

An Action Entry may reference one Action Plan:

``` text
action_entry.action_plan_id
        ↓
action_plan.id
```

The relationship is optional.

Therefore both of these are valid:

``` text
Action Plan
    ↓
Action Entry
```

and:

``` text
Action Entry
    ↓
(no Action Plan)
```

This preserves the V1 requirement that Action Entry is an independent
first-class record.

------------------------------------------------------------------------

# 9. Referential Integrity

The only V1 domain foreign key is:

``` text
action_entry.action_plan_id
    →
action_plan.id
```

Recommended behavior:

``` text
ON DELETE SET NULL
```

If an Action Plan is removed, the historical Action Entry should not be
deleted with it.

The Action Entry remains as an independent historical record, while its
optional plan association is removed.

No cascading delete is used from Action Plan to Action Entry.

------------------------------------------------------------------------

# 10. Ownership Integrity

Both tables contain:

``` text
user_id
```

The database does not enforce a foreign key against the centralized User
Management database.

At the Execution Management database boundary:

``` text
action_plan.user_id
action_entry.user_id
```

are mandatory.

The ownership model therefore remains explicit on both records.

Cross-user relationships should not be created by application logic. An
Action Entry associated with an Action Plan should belong to the same
user context.

This invariant should be enforced at the application/service layer
unless a future database architecture places the user identity in the
same database.

------------------------------------------------------------------------

# 11. Constraint Strategy

V1 uses simple database constraints.

## Action Plan

``` text
PRIMARY KEY (id)

NOT NULL:
    user_id
    description
    intention_type
    execution_start_at
    status

CHECK:
    intention_type IN ('DO', 'AVOID')

CHECK:
    status IN (
        'ACTIVE',
        'COMPLETED',
        'MISSED',
        'CANCELLED'
    )

CHECK:
    execution_end_at IS NULL
    OR execution_end_at >= execution_start_at
```

## Action Entry

``` text
PRIMARY KEY (id)

NOT NULL:
    user_id
    description
    action_type
    occurred_at

CHECK:
    action_type IN ('DID', 'AVOIDED')
```

------------------------------------------------------------------------

# 12. Enum Persistence Strategy

V1 will use:

``` text
VARCHAR + CHECK constraint
```

rather than PostgreSQL native enum types.

Reasons:

-   simple schema;
-   easy migration;
-   explicit database validation;
-   avoids unnecessary database-level type coupling;
-   straightforward mapping from application enums later.

The controlled values remain part of the domain contract.

------------------------------------------------------------------------

# 13. Identifier Strategy

V1 uses:

``` text
UUID
```

for primary identifiers.

This applies to:

``` text
action_plan.id
action_entry.id
```

and the centralized user reference:

``` text
user_id
```

is also represented as `UUID`, assuming the common User Management
system uses UUID identities.

UUIDs provide globally unique identifiers that are suitable for a
distributed multi-system architecture.

------------------------------------------------------------------------

# 14. Timestamp Strategy

V1 uses:

``` text
TIMESTAMPTZ
```

for temporal fields.

This applies to:

``` text
execution_start_at
execution_end_at
occurred_at
created_at
updated_at
```

The database therefore stores timezone-aware timestamps.

The application should consistently handle timestamps as instants rather
than relying on server-local timezone behavior.

------------------------------------------------------------------------

# 15. Index Strategy

Only indexes supporting the expected V1 access patterns are introduced.

## `action_plan`

``` text
INDEX (user_id)

INDEX (user_id, status)

INDEX (user_id, execution_start_at)
```

These support common queries such as:

-   plans belonging to a user;
-   active plans for a user;
-   plans ordered/filtered around an execution period.

## `action_entry`

``` text
INDEX (user_id, occurred_at)

INDEX (action_plan_id)
```

These support:

-   a user's execution history;
-   entries associated with a specific Action Plan.

No speculative indexes are introduced in V1.

------------------------------------------------------------------------

# 16. Common/Base Fields

The domain tables include the project's common persistence fields:

``` text
created_at
updated_at
remarks
```

Any additional standardized BaseEntity fields should be applied
consistently according to the project's common persistence convention.

They are not treated as additional Execution Management domain concepts.

------------------------------------------------------------------------

# 17. Intentionally Excluded From V1

The following are deliberately not part of the V1 database:

``` text
users
purpose
goal
habit
project
fitness
health
learning
recurrence
schedule
frequency
priority
duration
quantity
execution_result
```

They should not be added unless a concrete domain requirement requires
them.

------------------------------------------------------------------------

# 18. Final V1 ER Model

``` text
                    ┌─────────────────────────┐
                    │       action_plan       │
                    ├─────────────────────────┤
                    │ PK id                   │
                    │    user_id              │
                    │    description          │
                    │    intention_type       │
                    │    execution_start_at   │
                    │    execution_end_at     │
                    │    status               │
                    │    remarks              │
                    │    created_at           │
                    │    updated_at            │
                    └────────────┬────────────┘
                                 │
                                 │ 1
                                 │
                                 │ 0..N
                                 ▼
                    ┌─────────────────────────┐
                    │      action_entry       │
                    ├─────────────────────────┤
                    │ PK id                   │
                    │    user_id              │
                    │ FK action_plan_id       │
                    │    description          │
                    │    action_type          │
                    │    occurred_at          │
                    │    remarks              │
                    │    created_at            │
                    │    updated_at            │
                    └─────────────────────────┘
```

------------------------------------------------------------------------

# 19. PostgreSQL DDL

``` sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE action_plan (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    description TEXT NOT NULL,

    intention_type VARCHAR(20) NOT NULL,

    execution_start_at TIMESTAMPTZ NOT NULL,
    execution_end_at TIMESTAMPTZ,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    remarks TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_action_plan_intention_type
        CHECK (intention_type IN ('DO', 'AVOID')),

    CONSTRAINT chk_action_plan_status
        CHECK (
            status IN (
                'ACTIVE',
                'COMPLETED',
                'MISSED',
                'CANCELLED'
            )
        ),

    CONSTRAINT chk_action_plan_execution_window
        CHECK (
            execution_end_at IS NULL
            OR execution_end_at >= execution_start_at
        )
);

CREATE INDEX idx_action_plan_user
    ON action_plan (user_id);

CREATE INDEX idx_action_plan_user_status
    ON action_plan (user_id, status);

CREATE INDEX idx_action_plan_user_execution_start
    ON action_plan (user_id, execution_start_at);


CREATE TABLE action_entry (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    action_plan_id UUID,

    description TEXT NOT NULL,

    action_type VARCHAR(20) NOT NULL,

    occurred_at TIMESTAMPTZ NOT NULL,

    remarks TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_action_entry_type
        CHECK (action_type IN ('DID', 'AVOIDED')),

    CONSTRAINT fk_action_entry_action_plan
        FOREIGN KEY (action_plan_id)
        REFERENCES action_plan (id)
        ON DELETE SET NULL
);

CREATE INDEX idx_action_entry_user_occurred
    ON action_entry (user_id, occurred_at);

CREATE INDEX idx_action_entry_action_plan
    ON action_entry (action_plan_id);
```

------------------------------------------------------------------------

# 20. V1 Database Invariants

The database must preserve the following invariants:

1.  Every Action Plan belongs to a user.
2.  Every Action Entry belongs to a user.
3.  An Action Plan has an intention type of `DO` or `AVOID`.
4.  An Action Plan has one lifecycle status from the defined V1 set.
5.  An Action Plan has an execution start boundary.
6.  If an Action Plan has an execution end boundary, it cannot precede
    the start.
7.  Every Action Entry has a meaningful occurrence timestamp.
8.  An Action Entry may exist without an Action Plan.
9.  An Action Entry may reference at most one Action Plan.
10. Deleting an Action Plan does not delete its historical Action
    Entries.
11. User identity is not duplicated inside the Execution Management
    database.
12. Purpose and other future-domain concepts are not persisted in V1.

------------------------------------------------------------------------

# 21. Phase 2 Scope Boundary

Phase 2 is considered complete when the database schema above is
accepted.

The following phases are intentionally outside this document:

``` text
Database Design
      ↓
Application/JPA Entity Design
      ↓
API Design
      ↓
Service / Business Logic
      ↓
Frontend
      ↓
External Integration
```

The database design must remain the persistence foundation for the V1
execution core without prematurely implementing future concepts.

------------------------------------------------------------------------

# 22. Final Phase 2 Statement

The V1 Execution Management database is intentionally small.

It consists of:

``` text
action_plan
action_entry
```

The database preserves the fundamental distinction:

``` text
ACTION PLAN
    = intention

ACTION ENTRY
    = recorded reality
```

The schema provides the minimum persistence structure required to
represent these concepts, maintain their optional relationship, preserve
ownership references, support temporal execution context, and maintain
historical execution records.

The design intentionally avoids speculative tables and fields while
leaving room for future expansion.

**Phase 2 --- Database Design: Final V1 Baseline**
