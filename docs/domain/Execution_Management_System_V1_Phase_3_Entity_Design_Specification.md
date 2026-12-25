# Execution Management System

## Phase 3 --- Entity Design Specification

**Document Status:** Finalized for V1\
**Phase:** Phase 3 --- Entity Design\
**Predecessors:** Phase 0 --- Conceptual Specification; Phase 1 ---
Detailed Domain Specification; Phase 2 --- Database Design
Specification\
**Next Phase:** Phase 4 --- Repository / API / Service Design\
**Scope:** Execution Management System V1

------------------------------------------------------------------------

# 1. Purpose

This document defines the production-level application/entity model for
V1 of the Execution Management System.

It translates the decisions established in:

1.  Phase 0 --- Conceptual Specification
2.  Phase 1 --- Detailed Domain Specification
3.  Phase 2 --- Database Design Specification

into a Java/Spring Boot persistence model.

This phase is intentionally concerned with **entity design**, not API
contracts or service workflows.

The goal is not merely to create classes that map to database tables.
The goal is to create entities that:

-   represent the finalized V1 domain correctly;
-   map cleanly to the PostgreSQL schema;
-   prevent obviously invalid state through controlled construction;
-   preserve domain invariants;
-   avoid unrestricted mutation;
-   remain simple enough for V1;
-   provide a stable foundation for the next application layer.

------------------------------------------------------------------------

# 2. Design Baseline

The V1 execution core remains:

``` text
ACTION PLAN
     |
     | optional association
     v
ACTION ENTRY
```

The fundamental distinction remains:

> **Action Plan = intention**

> **Action Entry = recorded reality**

They are independent first-class records.

An Action Plan can exist without an Action Entry.

An Action Entry can exist without an Action Plan.

The Action Entry may optionally reference an Action Plan.

This preserves the conceptual separation established in Phase 1.

------------------------------------------------------------------------

# 3. Entity Boundary

V1 contains exactly two domain entities:

``` text
entity/
├── BaseEntity
├── ActionPlan
└── ActionEntry
```

Supporting enums:

``` text
enums/
├── ActionPlanIntentionType
├── ActionPlanStatus
└── ActionEntryActionType
```

No additional domain entities are introduced in V1.

In particular, V1 does not introduce:

-   User
-   Purpose
-   Goal
-   Habit
-   Project
-   Schedule
-   Recurrence
-   Priority
-   Frequency
-   Duration
-   Quantity
-   ExecutionResult

These remain outside the V1 entity boundary.

------------------------------------------------------------------------

# 4. Persistence Technology

The entity design assumes:

-   Java
-   Spring Boot
-   Spring Data JPA
-   Hibernate
-   PostgreSQL

Database mappings established in Phase 2 remain authoritative.

  Database          Java
  ----------------- -------------
  UUID              `UUID`
  TEXT              `String`
  VARCHAR + CHECK   Java `enum`
  TIMESTAMPTZ       `Instant`

Enums are persisted using:

``` java
@Enumerated(EnumType.STRING)
```

PostgreSQL `TIMESTAMPTZ` values are represented using Java `Instant`.

The application treats these timestamps as instants rather than
server-local times.

------------------------------------------------------------------------

# 5. Common Base Entity

## 5.1 Purpose

`BaseEntity` contains persistence fields that are common to both domain
entities.

V1 common fields:

-   `remarks`
-   `createdAt`
-   `updatedAt`

These are persistence/audit concerns rather than separate domain
concepts.

## 5.2 Base Entity Design

Recommended structure:

``` java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Column(name = "remarks")
    private String remarks;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BaseEntity() {
        // JPA only
    }

    protected BaseEntity(String remarks) {
        this.remarks = remarks;
    }

    public String getRemarks() {
        return remarks;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void updateRemarks(String remarks) {
        this.remarks = remarks;
    }
}
```

The exact auditing configuration will be completed in application
configuration.

## 5.3 `userId` Is Not in BaseEntity

`userId` must remain on each domain entity.

Reason:

-   ownership is meaningful domain state;
-   both Action Plan and Action Entry independently belong to a user;
-   user ownership is not merely a generic audit field.

Therefore:

``` text
BaseEntity
├── remarks
├── createdAt
└── updatedAt

ActionPlan
└── userId

ActionEntry
└── userId
```

------------------------------------------------------------------------

# 6. ActionPlan Entity

## 6.1 Definition

`ActionPlan` represents an intended execution requirement.

It is the V1 representation of intention.

## 6.2 Fields

``` text
ActionPlan
├── id
├── userId
├── description
├── intentionType
├── executionStartAt
├── executionEndAt
├── status
├── remarks
├── createdAt
└── updatedAt
```

## 6.3 Java Mapping

``` java
@Entity
@Table(name = "action_plan")
public class ActionPlan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "intention_type", nullable = false, length = 20)
    private ActionPlanIntentionType intentionType;

    @Column(name = "execution_start_at", nullable = false)
    private Instant executionStartAt;

    @Column(name = "execution_end_at")
    private Instant executionEndAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActionPlanStatus status;

    protected ActionPlan() {
        // JPA only
    }
}
```

------------------------------------------------------------------------

# 7. ActionPlan Invariants

The entity must protect its intrinsic invariants.

## 7.1 User is Required

``` text
userId != null
```

Every Action Plan belongs to a user.

## 7.2 Description is Required

The Action Plan must contain meaningful human-readable content.

Therefore:

``` text
description != null
description is not blank
```

An empty Action Plan is invalid.

## 7.3 Intention Type Is Required

``` text
intentionType != null
```

V1 supports:

``` text
DO
AVOID
```

## 7.4 Execution Start Is Required

``` text
executionStartAt != null
```

An Action Plan must have an execution-oriented temporal boundary.

## 7.5 End Must Not Precede Start

``` text
executionEndAt == null
OR
executionEndAt >= executionStartAt
```

This invariant exists both in the database and entity/application
validation.

## 7.6 Initial Status

Every newly created Action Plan starts as:

``` text
ACTIVE
```

The caller should not supply the initial status.

This prevents creation of arbitrary lifecycle state.

------------------------------------------------------------------------

# 8. ActionPlan Construction

The entity should not expose an unrestricted public no-argument
constructor.

JPA requires a no-argument constructor, but it should be:

``` java
protected ActionPlan() {
    // JPA only
}
```

Normal application code should create the entity through a controlled
creation method.

Recommended:

``` java
public static ActionPlan create(
        UUID userId,
        String description,
        ActionPlanIntentionType intentionType,
        Instant executionStartAt,
        Instant executionEndAt,
        String remarks
)
```

Internally this calls a private constructor.

Example:

``` java
private ActionPlan(
        UUID userId,
        String description,
        ActionPlanIntentionType intentionType,
        Instant executionStartAt,
        Instant executionEndAt,
        String remarks
) {
    validateCreation(
        userId,
        description,
        intentionType,
        executionStartAt,
        executionEndAt
    );

    this.userId = userId;
    this.description = description;
    this.intentionType = intentionType;
    this.executionStartAt = executionStartAt;
    this.executionEndAt = executionEndAt;
    this.status = ActionPlanStatus.ACTIVE;

    updateRemarks(remarks);
}
```

This gives the application an explicit creation boundary.

------------------------------------------------------------------------

# 9. ActionPlan Validation

The creation validation should reject:

``` text
null userId
null/blank description
null intentionType
null executionStartAt
executionEndAt before executionStartAt
```

Example:

``` java
private static void validateCreation(
        UUID userId,
        String description,
        ActionPlanIntentionType intentionType,
        Instant executionStartAt,
        Instant executionEndAt
) {
    if (userId == null) {
        throw new IllegalArgumentException("userId is required");
    }

    if (description == null || description.isBlank()) {
        throw new IllegalArgumentException("description is required");
    }

    if (intentionType == null) {
        throw new IllegalArgumentException("intentionType is required");
    }

    if (executionStartAt == null) {
        throw new IllegalArgumentException("executionStartAt is required");
    }

    if (executionEndAt != null &&
            executionEndAt.isBefore(executionStartAt)) {
        throw new IllegalArgumentException(
            "executionEndAt cannot be before executionStartAt"
        );
    }
}
```

------------------------------------------------------------------------

# 10. ActionPlan Mutation

Core fields should not have unrestricted public setters.

Avoid:

``` java
setUserId(...)
setStatus(...)
setCreatedAt(...)
setUpdatedAt(...)
```

The entity should expose meaningful operations only when a business
operation has been finalized.

Potential lifecycle methods include:

``` text
complete()
markMissed()
cancel()
```

However, the exact status transition matrix belongs to the
service/business layer design in the next phase.

Phase 3 therefore establishes the entity boundary without prematurely
inventing lifecycle rules.

------------------------------------------------------------------------

# 11. ActionPlanStatus

``` java
public enum ActionPlanStatus {

    ACTIVE,
    COMPLETED,
    MISSED,
    CANCELLED
}
```

These values are persisted as strings.

They represent the lifecycle of the intention.

They do not describe Action Entry.

------------------------------------------------------------------------

# 12. ActionPlanIntentionType

``` java
public enum ActionPlanIntentionType {

    DO,
    AVOID
}
```

These values represent what the user intends.

------------------------------------------------------------------------

# 13. ActionEntry Entity

## 13.1 Definition

`ActionEntry` represents recorded execution/reality.

It is a first-class historical record.

It does not represent the Action Plan changing state.

## 13.2 Fields

``` text
ActionEntry
├── id
├── userId
├── actionPlan
├── description
├── actionType
├── occurredAt
├── remarks
├── createdAt
└── updatedAt
```

## 13.3 Java Mapping

``` java
@Entity
@Table(name = "action_entry")
public class ActionEntry extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_plan_id")
    private ActionPlan actionPlan;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 20)
    private ActionEntryActionType actionType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected ActionEntry() {
        // JPA only
    }
}
```

------------------------------------------------------------------------

# 14. ActionEntry Relationship Design

The relationship is:

``` text
ActionPlan 1 ───────── 0..N ActionEntry
```

but the JPA navigation is intentionally:

``` text
ActionEntry → ActionPlan
```

The Action Entry contains:

``` java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "action_plan_id")
private ActionPlan actionPlan;
```

The relationship is optional.

Therefore:

``` text
actionPlan == null
```

is valid.

## 14.1 Why No Reverse Collection?

V1 does not include:

``` java
@OneToMany
private List<ActionEntry> actionEntries;
```

inside `ActionPlan`.

The database relationship is already represented by:

``` text
action_entry.action_plan_id
        ↓
action_plan.id
```

Entries for a plan can be retrieved using a repository query such as:

``` java
List<ActionEntry> findByActionPlanId(UUID actionPlanId);
```

This keeps the V1 entity model simpler and avoids unnecessary
bidirectional relationship management.

The conceptual hierarchy is preserved by the database foreign key;
bidirectional object navigation is not required to express it.

------------------------------------------------------------------------

# 15. ActionEntry Independence

An Action Entry must be constructible without an Action Plan.

Valid:

``` text
Action Entry
    description = "Went for a walk"
    actionType = DID
    actionPlan = null
```

This is a fundamental V1 requirement.

The user must not be forced to create an Action Plan merely to record
something that happened.

------------------------------------------------------------------------

# 16. ActionEntry Invariants

## 16.1 User is Required

``` text
userId != null
```

## 16.2 Description Is Required

``` text
description != null
description is not blank
```

## 16.3 Action Type Is Required

``` text
actionType != null
```

V1 supports:

``` text
DID
AVOIDED
```

## 16.4 Occurrence Time Is Required

``` text
occurredAt != null
```

The Action Entry must contain a meaningful execution/occurrence
timestamp.

## 16.5 Action Plan Is Optional

``` text
actionPlan == null
```

is valid.

If an Action Plan is supplied, it must be a valid persisted/domain
Action Plan.

------------------------------------------------------------------------

# 17. ActionEntry Construction

Normal application creation should use a controlled factory.

Recommended:

``` java
public static ActionEntry create(
        UUID userId,
        ActionPlan actionPlan,
        String description,
        ActionEntryActionType actionType,
        Instant occurredAt,
        String remarks
)
```

The Action Plan parameter may be null.

Example implementation structure:

``` java
private ActionEntry(
        UUID userId,
        ActionPlan actionPlan,
        String description,
        ActionEntryActionType actionType,
        Instant occurredAt,
        String remarks
) {
    validateCreation(
        userId,
        description,
        actionType,
        occurredAt
    );

    this.userId = userId;
    this.actionPlan = actionPlan;
    this.description = description;
    this.actionType = actionType;
    this.occurredAt = occurredAt;

    updateRemarks(remarks);
}
```

------------------------------------------------------------------------

# 18. ActionEntry Validation

Creation should reject:

``` text
null userId
null/blank description
null actionType
null occurredAt
```

It should NOT reject:

``` text
null actionPlan
```

because an Action Entry is intentionally independent.

------------------------------------------------------------------------

# 19. Cross-Entity Ownership

A subtle but important rule exists when an Action Entry references an
Action Plan.

Both entities contain:

``` text
userId
```

Therefore:

``` text
ActionEntry.userId
        ==
ActionPlan.userId
```

must hold when the relationship is established.

However, this is a **cross-entity/application business invariant**, not
an intrinsic structural invariant of `ActionEntry`.

Therefore it should be enforced in the service layer.

The entity should not be responsible for resolving external user
identity or enforcing repository-level ownership relationships.

Example service responsibility:

``` text
Current User
     ↓
ActionEntry.userId

Referenced ActionPlan.userId
     ↓
must match
```

A cross-user Action Entry → Action Plan association must never be
allowed.

------------------------------------------------------------------------

# 20. ActionEntryActionType

``` java
public enum ActionEntryActionType {

    DID,
    AVOIDED
}
```

These are action types, not lifecycle states.

No separate:

``` text
success
failure
positive
negative
executionResult
```

field is introduced.

Interpretation comes from:

``` text
Action Plan Intention
        +
Action Entry Action Type
```

This follows the V1 domain definition.

------------------------------------------------------------------------

# 21. Setters and Mutability

The entities should avoid public setters for core fields.

In particular, do not expose unrestricted mutation of:

``` text
id
userId
createdAt
updatedAt
status
actionPlan
```

The reason is not to make the entities artificially immutable.

The reason is to prevent arbitrary state transitions from bypassing
domain/application rules.

Meaningful mutation methods may be introduced where the next phase
establishes a valid business operation.

For example:

``` java
complete()
cancel()
markMissed()
```

should only be introduced once their transition rules are finalized.

------------------------------------------------------------------------

# 22. Builder Decision

V1 will prefer controlled factory methods over Lombok's unrestricted
`@Builder`.

Preferred:

``` java
ActionPlan.create(...)
```

and:

``` java
ActionEntry.create(...)
```

rather than:

``` java
ActionPlan.builder()
    .userId(...)
    .description(...)
    .status(...)
    .build();
```

Reasons:

1.  Creation intent is explicit.
2.  Required fields are obvious.
3.  Initial lifecycle state can be controlled internally.
4.  Invalid combinations are harder to construct.
5.  No caller should supply system-managed fields such as status/audit
    timestamps.
6.  V1 does not need additional builder abstraction.

A builder can be introduced later if object construction becomes
genuinely complex.

------------------------------------------------------------------------

# 23. JPA No-Argument Constructor

Both entities require a no-argument constructor for JPA.

It should be:

``` java
protected ActionPlan() {
}
```

and:

``` java
protected ActionEntry() {
}
```

These constructors are persistence mechanisms, not normal application
creation paths.

They should not be public merely for convenience.

------------------------------------------------------------------------

# 24. Domain Validation vs API Validation

Validation is deliberately separated into layers.

## Entity Layer

Protect intrinsic invariants:

``` text
userId required
description required
type required
timestamp required
start/end consistency
```

## API Layer

Protect request contracts using Bean Validation where appropriate:

``` text
@NotNull
@NotBlank
@Valid
```

## Service Layer

Protect business rules:

``` text
cross-user association
status transitions
plan fulfillment
missed determination
authorization
relationship validation
```

No single layer should be responsible for every kind of validation.

------------------------------------------------------------------------

# 25. Deletion Behavior

The database relationship is:

``` text
ActionEntry.action_plan_id
    →
ActionPlan.id
```

with:

``` text
ON DELETE SET NULL
```

Therefore deleting an Action Plan does not delete historical Action
Entries.

Instead:

``` text
ActionPlan deleted
        ↓
ActionEntry remains
        ↓
actionPlan = null
```

This is important because Action Entry represents historical reality and
should not disappear merely because its associated intention was
removed.

The entity model must therefore tolerate an Action Entry whose Action
Plan is absent.

------------------------------------------------------------------------

# 26. Entity Equality

V1 should not introduce custom business equality based on mutable fields
such as:

``` text
description
status
remarks
timestamps
```

Entities are identity-based persistence objects.

The UUID identity should be the basis for persistence identity.

A final `equals/hashCode` strategy should be implemented carefully
according to the project's JPA/Hibernate conventions rather than
generated blindly by Lombok.

Do not use all entity fields in `equals/hashCode`.

------------------------------------------------------------------------

# 27. Lombok Policy

Lombok may be used selectively, but it must not undermine entity
invariants.

Avoid blindly applying:

``` java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
```

to JPA entities.

In particular:

-   no unrestricted setters;
-   no public all-arguments constructor;
-   no public JPA constructor;
-   no builder that exposes system-managed fields.

Explicit constructors and methods are preferred where they communicate
domain intent.

------------------------------------------------------------------------

# 28. Package Structure

Recommended V1 package structure:

``` text
com.yourapp.execution
│
├── entity
│   ├── BaseEntity.java
│   ├── ActionPlan.java
│   └── ActionEntry.java
│
├── enums
│   ├── ActionPlanIntentionType.java
│   ├── ActionPlanStatus.java
│   └── ActionEntryActionType.java
│
└── repository
    ├── ActionPlanRepository.java
    └── ActionEntryRepository.java
```

Repository design will be formally addressed in the next phase.

------------------------------------------------------------------------

# 29. Complete Entity-Level Model

``` text
                         ┌─────────────────────────┐
                         │       BaseEntity        │
                         ├─────────────────────────┤
                         │ remarks                 │
                         │ createdAt               │
                         │ updatedAt               │
                         └────────────┬────────────┘
                                      │
                    ┌─────────────────┴─────────────────┐
                    │                                   │
                    ▼                                   ▼
          ┌─────────────────────┐             ┌─────────────────────┐
          │     ActionPlan      │             │    ActionEntry      │
          ├─────────────────────┤             ├─────────────────────┤
          │ id                  │             │ id                  │
          │ userId              │             │ userId              │
          │ description         │             │ actionPlan ─────────┼──┐
          │ intentionType       │             │ description         │  │
          │ executionStartAt    │             │ actionType          │  │
          │ executionEndAt      │             │ occurredAt          │  │
          │ status              │             └─────────────────────┘  │
          └─────────────────────┘                                      │
                     ▲                                                  │
                     └──────────────────────────────────────────────────┘
```

Relationship:

``` text
ActionPlan 1 ─────── 0..N ActionEntry
                         |
                         └── optional reference
```

------------------------------------------------------------------------

# 30. Production-Level Creation Flow

## Action Plan

``` text
API / Service
     ↓
ActionPlan.create(...)
     ↓
Validate intrinsic invariants
     ↓
status = ACTIVE
     ↓
Valid ActionPlan
     ↓
Repository
```

## Action Entry With Plan

``` text
API / Service
     ↓
Validate user ownership
     ↓
ActionEntry.create(..., actionPlan, ...)
     ↓
Validate intrinsic invariants
     ↓
Valid ActionEntry
     ↓
Repository
```

## Action Entry Without Plan

``` text
API / Service
     ↓
ActionEntry.create(..., null, ...)
     ↓
Validate intrinsic invariants
     ↓
Valid standalone ActionEntry
     ↓
Repository
```

------------------------------------------------------------------------

# 31. What Phase 3 Does Not Define

The following are intentionally deferred to Phase 4:

-   REST endpoints
-   request DTOs
-   response DTOs
-   repository methods
-   service methods
-   transaction boundaries
-   authorization flow
-   status transition matrix
-   fulfillment evaluation
-   missed-plan automation
-   API error model
-   external Action Plan creation contract
-   pagination/filtering/search APIs
-   controller design

These are application/service concerns rather than entity-definition
concerns.

------------------------------------------------------------------------

# 32. Phase 3 Implementation Checklist

The Java implementation must satisfy the following.

### Entities

-   [ ] `BaseEntity`
-   [ ] `ActionPlan`
-   [ ] `ActionEntry`

### Enums

-   [ ] `ActionPlanIntentionType`
-   [ ] `ActionPlanStatus`
-   [ ] `ActionEntryActionType`

### JPA

-   [ ] Correct table names
-   [ ] UUID IDs
-   [ ] `EnumType.STRING`
-   [ ] `Instant` timestamps
-   [ ] Nullable Action Plan reference
-   [ ] Lazy `ManyToOne`
-   [ ] No unnecessary bidirectional collection

### Construction

-   [ ] Protected JPA no-arg constructor
-   [ ] Private domain constructor
-   [ ] Controlled `create(...)` factory
-   [ ] No unrestricted all-args constructor
-   [ ] No unrestricted setters

### Invariants

-   [ ] Required user ID
-   [ ] Non-blank description
-   [ ] Required enum
-   [ ] Required execution/occurrence timestamp
-   [ ] Plan end \>= plan start
-   [ ] New plan starts ACTIVE
-   [ ] Action Entry may exist without plan

### Ownership

-   [ ] User ID remains on both entities
-   [ ] Cross-user plan/entry association handled in service layer

### Audit

-   [ ] `createdAt`
-   [ ] `updatedAt`
-   [ ] `remarks`
-   [ ] JPA auditing configuration

------------------------------------------------------------------------

# 33. Final Phase 3 Decision

The V1 entity model is finalized as:

``` text
                    ACTION PLAN
                         │
                         │ 1 → 0..N
                         ▼
                    ACTION ENTRY
```

Persistence ownership:

``` text
action_entry.action_plan_id
            │
            ▼
action_plan.id
```

JPA navigation:

``` text
ActionEntry
    └── ActionPlan?   // LAZY
```

The reverse `List<ActionEntry>` relationship is intentionally omitted.

The entities are production-oriented through:

-   controlled creation;
-   intrinsic invariant protection;
-   restricted mutation;
-   correct JPA construction;
-   explicit persistence mappings;
-   proper temporal types;
-   optional relationship semantics;
-   separation of entity validation from service/business rules.

No additional V1 abstraction is justified at this stage.

------------------------------------------------------------------------

# 34. Phase Transition

Phase 0 established the conceptual execution philosophy.

Phase 1 established the V1 domain model.

Phase 2 translated that model into PostgreSQL persistence design.

Phase 3 now translates the persistence model into production-oriented
Java entities.

The resulting sequence is:

``` text
PHASE 0
Conceptual Specification
        ↓
PHASE 1
Detailed Domain Specification
        ↓
PHASE 2
Database Design Specification
        ↓
PHASE 3
Entity Design Specification
        ↓
PHASE 4
Repository / API / Service Design
```

**Phase 3 status: FINALIZED FOR V1.**

The next phase can proceed without reopening the conceptual, domain,
database, or entity decisions unless implementation exposes a genuine
inconsistency.
