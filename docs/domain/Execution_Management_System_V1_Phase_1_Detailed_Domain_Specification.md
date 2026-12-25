# Execution Management System

## Phase 1 --- Detailed Domain Specification

**Document Status:** V1 Domain Baseline --- Finalized for Initial
Implementation\
**Phase:** Phase 1 --- Detailed Domain Specification\
**Predecessor:** Phase 0 --- Conceptual Specification\
**Next Phase:** Phase 2 --- Database Design\
**Scope:** Execution Management System V1\
**Implementation Status:** Domain-level decisions finalized; database,
entity, API, and infrastructure design are intentionally deferred to
Phase 2.

------------------------------------------------------------------------

# 1. Purpose of This Document

This document translates the conceptual decisions established in Phase 0
into a practical, V1-oriented domain specification.

It is intended to be used together with the Phase 0 Conceptual
Specification as the domain baseline for:

-   database design;
-   application architecture;
-   entity modeling;
-   API design;
-   implementation;
-   future integration planning;
-   communication with humans or AI systems.

This document deliberately does **not** attempt to define the final form
of the Execution Management System.

The V1 objective is to establish the smallest coherent implementation
that can be used independently while preserving the architectural
direction required for future expansion.

The key V1 implementation boundary is:

``` text
ACTION PLAN
     ↓
ACTION ENTRY
```

A future concept, **Purpose**, is documented because it is considered
strategically important to the identity and extensibility of the system,
but it is **not implemented as a V1 domain capability**.

------------------------------------------------------------------------

# 2. Relationship to Phase 0

Phase 0 established the conceptual foundation of the Execution
Management System.

The Phase 0 model emphasizes:

-   standalone usefulness;
-   domain agnosticism;
-   intention versus recorded reality;
-   Action Plan as the representation of intended execution;
-   Action Entry as the representation of recorded execution;
-   future integration through standardized boundaries;
-   preservation of execution evidence;
-   extensibility without prematurely implementing every future domain.

The Phase 1 specification does not replace those principles.

Instead, it narrows them into a V1 implementation model.

The most important V1 interpretation is:

> **Action Plan represents intention. Action Entry represents recorded
> reality.**

They are independent first-class records.

An Action Entry does not represent an Action Plan changing state into an
entry.

Instead:

``` text
INTENTION
   │
   ▼
ACTION PLAN
   │
   │ optional relationship
   ▼
ACTION ENTRY
   │
   ▼
RECORDED EXECUTION / HISTORY
```

The conceptual distinction between plan and reality must remain intact
throughout implementation.

------------------------------------------------------------------------

# 3. V1 Domain Boundary

The V1 Execution Management System contains two implemented core
domains:

1.  **Action Plan**
2.  **Action Entry**

A third concept is acknowledged:

3.  **Purpose --- Future Domain Concept**

The boundary is therefore:

``` text
┌──────────────────────────────────────┐
│      EXECUTION MANAGEMENT SYSTEM     │
│                                      │
│  V1 IMPLEMENTED                      │
│  ├── Action Plan                     │
│  └── Action Entry                    │
│                                      │
│  FUTURE / DEFERRED                   │
│  └── Purpose                         │
└──────────────────────────────────────┘
```

The system should remain useful without any future system.

Potential future systems may include:

-   Goal Management;
-   Health Management;
-   Fitness Management;
-   Habit Management;
-   Learning Management;
-   Project Management;
-   Finance Management;
-   Business Management;
-   Networking Management;
-   other future domain systems.

These systems are **not V1 dependencies**.

------------------------------------------------------------------------

# 4. V1 Design Principles

## 4.1 Standalone First

The Execution Management System must be independently usable.

A user should be able to:

1.  create an Action Plan;
2.  see it in the relevant execution context;
3.  perform or otherwise fulfill the intended action;
4.  record the execution as an Action Entry.

No external system is required.

------------------------------------------------------------------------

## 4.2 Intention and Reality Must Remain Separate

An Action Plan represents what is intended.

An Action Entry represents what is recorded as having happened.

They must not be collapsed into a single object.

This distinction creates the foundation for future:

-   history;
-   analysis;
-   review;
-   pattern detection;
-   plan adjustment;
-   automation;
-   AI-assisted reasoning.

The system should preserve facts before applying interpretation.

------------------------------------------------------------------------

## 4.3 Domain Agnosticism

The Execution Management System owns execution-level concepts.

It should not become dependent on the internal models of:

-   goals;
-   habits;
-   projects;
-   health programs;
-   learning programs;
-   financial models;
-   or other domain systems.

For example, a future Health System may determine that a workout is
required.

The Execution System only needs to represent the execution requirement:

> Workout today.

It does not need to understand the Health System's complete internal
model.

------------------------------------------------------------------------

## 4.4 Minimal V1, Extensible Later

V1 should implement only what is necessary to make the core execution
model useful.

Future extensibility should be preserved through clean conceptual
boundaries rather than speculative implementation.

The design principle is:

> **Design the boundary for future growth, but implement only the
> capability required now.**

------------------------------------------------------------------------

## 4.5 Evidence Before Interpretation

The system should primarily record execution facts.

It should not prematurely infer broad judgments from those facts.

For example:

``` text
Planned:
Avoid smoking today

Recorded:
Avoided
```

The Action Entry records the execution-side fact.

Future systems may interpret that information according to their own
domain logic.

------------------------------------------------------------------------

# 5. Domain 1 --- Action Plan

## 5.1 Definition

> **An Action Plan represents an intention to perform, avoid, maintain,
> fulfill, or otherwise execute something within a relevant execution
> context.**

For V1, the Action Plan is intentionally small.

Its fundamental questions are:

-   **What is intended?**
-   **When is it intended?**
-   **What kind of intention is it?**
-   **What is the current state of that intention?**

------------------------------------------------------------------------

## 5.2 Action Plan as Intention

The Action Plan belongs to the planning/intention side of the system.

Examples:

``` text
Study Java today
Workout at 6 PM
Buy groceries tomorrow
Avoid smoking today
Avoid alcohol today
```

The Action Plan does not claim that the action actually happened.

It expresses an intention.

------------------------------------------------------------------------

## 5.3 Action Plan Is Broader Than a Conventional Task

The Action Plan abstraction is deliberately not restricted to
conventional "to-do" work.

It may represent:

### Doing

``` text
Study Java
Workout
Buy groceries
Call a client
```

### Avoiding

``` text
Avoid smoking today
Avoid unnecessary spending today
Avoid social media after 10 PM
```

### Other future execution forms

The abstraction may later support additional execution semantics.

The existence of different fulfillment mechanisms does not require
separate top-level planning entities.

------------------------------------------------------------------------

# 6. Action Plan V1 Structure

The V1 conceptual structure is:

``` text
Action Plan
├── Identity
├── Owner
├── What
├── When
├── Intention Type
└── Status
```

The exact technical representation of these properties belongs to Phase
2 and subsequent implementation design.

------------------------------------------------------------------------

## 6.1 Identity

Every Action Plan must be independently identifiable.

Identity is an implementation concern that will be finalized during
database design.

------------------------------------------------------------------------

## 6.2 Owner

An Action Plan belongs to a user/owner.

V1 assumes an individual-user execution model.

The exact ownership representation belongs to the database and
application design phase.

------------------------------------------------------------------------

## 6.3 What

The Action Plan must describe what is intended.

V1 should support a simple human-readable action/intention description.

Examples:

``` text
Study Java
Workout
Buy groceries
Avoid smoking
```

The V1 model does not require a complex task decomposition model.

------------------------------------------------------------------------

## 6.4 When

An Action Plan must have an execution-oriented temporal dimension.

The system needs to know when the intention is relevant for execution.

Examples:

``` text
Today
Tomorrow
2026-09-15 at 18:00
A defined execution window
```

The exact representation of date, time, and execution window is
intentionally deferred to the database/domain implementation phase.

The important V1 requirement is:

> **An Action Plan must be representable in relation to when it is
> intended to be executed or fulfilled.**

------------------------------------------------------------------------

## 6.5 Intention Type

V1 has two intention types:

``` text
DO
AVOID
```

### DO

The user intends to perform something.

Example:

``` text
Action Plan:
Study Java

Intent:
DO
```

### AVOID

The user intends to avoid something.

Example:

``` text
Action Plan:
Avoid smoking today

Intent:
AVOID
```

This distinction gives the execution layer enough information to
interpret basic fulfillment without creating separate plan entities.

------------------------------------------------------------------------

## 6.6 Status

V1 Action Plan status represents the state of the **intention**, not the
Action Entry.

The V1 status set is:

``` text
ACTIVE
COMPLETED
MISSED
CANCELLED
```

### ACTIVE

The intention remains relevant and has not yet been completed, missed,
or cancelled.

### COMPLETED

The intention has been fulfilled according to the V1 execution rules.

This applies to both DO and AVOID plans.

Example:

``` text
Action Plan:
Workout today
Intent:
DO
Status:
COMPLETED
```

And:

``` text
Action Plan:
Avoid smoking today
Intent:
AVOID
Status:
COMPLETED
```

The word "completed" refers to fulfillment of the intention, not
necessarily performance of a physical task.

### MISSED

The intention's applicable execution window has passed without
qualifying fulfillment.

A plan may become MISSED through:

-   explicit user action; or
-   future automated evaluation/cron processing.

The exact automation mechanism is an implementation concern.

The important domain rule is:

> **An Action Plan may become MISSED when its execution opportunity has
> ended and the required fulfillment was not recorded.**

### CANCELLED

The intention was deliberately cancelled and is no longer expected to be
fulfilled.

Cancellation is different from missing the plan.

------------------------------------------------------------------------

# 7. Action Plan and Fulfillment

The V1 model intentionally separates:

1.  the intention;
2.  the recorded execution;
3.  interpretation of whether the intention was fulfilled.

The basic conceptual relationship is:

``` text
Action Plan
    │
    │ optional association
    ▼
Action Entry
```

The Action Plan does not "convert into" an Action Entry.

Instead, an Action Entry is created independently and may reference the
Action Plan.

------------------------------------------------------------------------

## 7.1 DO Fulfillment

Example:

``` text
Action Plan:
Study Java
Intent:
DO
```

The user studies Java and records:

``` text
Action Entry:
Study Java
Type:
DID
```

The Action Entry may reference the Action Plan.

The Action Plan can then be evaluated as fulfilled and become COMPLETED.

------------------------------------------------------------------------

## 7.2 AVOID Fulfillment

Example:

``` text
Action Plan:
Avoid smoking today
Intent:
AVOID
```

The relevant execution record can be:

``` text
Action Entry:
Smoking
Type:
AVOIDED
```

The Action Entry may reference the Action Plan.

The Action Plan can then be evaluated as fulfilled and become COMPLETED.

The important design point is that V1 does not require a separate
"success" field inside Action Entry.

The interpretation comes from the combination of:

``` text
Action Plan Intent
+
Action Entry Type
```

------------------------------------------------------------------------

# 8. Domain 2 --- Action Entry

## 8.1 Definition

> **An Action Entry is a first-class record of an action or relevant
> execution outcome that actually occurred or was recorded.**

The Action Entry belongs to the historical/recorded side of the system.

It is the system's record of reality as reported or otherwise recorded.

------------------------------------------------------------------------

## 8.2 Action Entry Is Independent

An Action Entry can exist without an Action Plan.

This is a fundamental V1 requirement.

Examples:

``` text
Action Entry:
Went for a walk
Type:
DID
Plan:
None
```

or:

``` text
Action Entry:
Smoking
Type:
AVOIDED
Plan:
None
```

A user should not be forced to create an Action Plan merely to record
something that actually happened.

------------------------------------------------------------------------

## 8.3 Action Entry V1 Structure

The V1 conceptual structure is:

``` text
Action Entry
├── Identity
├── Owner
├── What
├── When
├── Action Type
└── Optional Action Plan Reference
```

------------------------------------------------------------------------

## 8.4 What

The Action Entry records what was performed, avoided, or otherwise
recorded.

It should remain understandable as a standalone historical record.

Examples:

``` text
Study Java
Workout
Bought groceries
Smoking
```

------------------------------------------------------------------------

## 8.5 When

An Action Entry must record when the execution occurred or was recorded,
according to the V1 temporal model.

The exact distinction between event time and recording time can be
refined later if required.

For V1, the domain requires a meaningful timestamp associated with the
entry.

------------------------------------------------------------------------

## 8.6 Action Type

V1 has two Action Entry types:

``` text
DID
AVOIDED
```

These are **action types**, not lifecycle statuses.

### DID

Records that the relevant action was performed.

Example:

``` text
Action Entry:
Study Java
Type:
DID
```

### AVOIDED

Records that the relevant behavior/action was successfully avoided.

Example:

``` text
Action Entry:
Smoking
Type:
AVOIDED
```

The Action Entry does not need separate fields such as:

``` text
success
failure
positive
negative
```

Those are interpretations rather than the raw execution fact.

------------------------------------------------------------------------

# 9. Action Plan vs Action Entry

The distinction is fundamental.

  -----------------------------------------------------------------------
  Dimension               Action Plan             Action Entry
  ----------------------- ----------------------- -----------------------
  Meaning                 Intention               Recorded reality

  Temporal role           Future/intended side    Historical/recorded
                                                  side

  Independent existence   Yes                     Yes

  What                    Intended action         Recorded action/outcome

  When                    Intended execution      Recorded execution time
                          time/window             

  V1 type                 DO / AVOID              DID / AVOIDED

  Status                  ACTIVE / COMPLETED /    No equivalent plan
                          MISSED / CANCELLED      lifecycle status

  Plan reference          Not applicable          Optional

  Purpose                 Future capability, not  Future capability, not
                          V1                      V1
  -----------------------------------------------------------------------

The central rule is:

> **An Action Plan and Action Entry are related but are not the same
> thing.**

------------------------------------------------------------------------

# 10. Action Entry Association with Action Plan

The relationship is optional.

Conceptually:

``` text
Action Plan 1 ──────── 0..* Action Entries


Action Entry ──────── 0..1 Action Plan
```

This expresses two requirements:

-   an Action Plan may have multiple recorded entries over time if the
    domain later requires it;
-   an Action Entry may exist without a plan.

V1 should not assume that every Action Entry belongs to a plan.

This preserves the standalone logging capability.

------------------------------------------------------------------------

# 11. No Conversion Lifecycle

The following model is explicitly rejected:

``` text
Action Plan
    ↓
converted into
    ↓
Action Entry
```

The preferred model is:

``` text
Action Plan
    │
    │ optional reference
    ▼
Action Entry
```

The Action Plan remains an intention.

The Action Entry remains a historical record.

This preserves the ability to compare:

``` text
INTENDED
vs.
RECORDED
```

without losing either side.

------------------------------------------------------------------------

# 12. Standalone Action Entry Use Case

A user may remember an action that was not planned.

Example:

``` text
User:
I walked 3 km unexpectedly.

Action Entry:
Walked 3 km
DID
timestamp
no Action Plan
```

This is valid.

The system should not treat unplanned execution as inferior to planned
execution.

Unplanned execution may later become valuable evidence for analysis.

------------------------------------------------------------------------

# 13. Action Plan Completion and MISSED Semantics

V1 recognizes that Action Plan status needs to represent intention
state.

The intended basic lifecycle is:

``` text
ACTIVE
  │
  ├── fulfilled ──→ COMPLETED
  │
  ├── window expires without fulfillment ──→ MISSED
  │
  └── cancelled ──→ CANCELLED
```

The exact transition mechanism is implementation-dependent.

A future scheduled process may identify plans whose execution windows
have ended.

The domain requirement is:

> **A plan that reaches the end of its applicable execution window
> without qualifying fulfillment may be marked MISSED.**

For V1, the system does not need an elaborate evaluation engine.

------------------------------------------------------------------------

# 14. Avoidance Semantics

Avoidance is represented through the same core concepts.

Example:

``` text
Action Plan
What: Avoid smoking today
Intent: AVOID
Status: ACTIVE
```

If the user successfully avoids the behavior:

``` text
Action Entry
What: Smoking
Type: AVOIDED
Plan: reference to the Action Plan
```

The plan can then be considered fulfilled.

The Execution Management System does not need to own a complete
behavioral or habit-management model.

A future Habit or Health system may provide the larger context.

The Execution System records the execution-facing requirement and the
recorded result.

------------------------------------------------------------------------

# 15. Purpose --- Future Domain Concept

## 15.1 Purpose of the Concept

Purpose is intentionally retained in the architecture because it is
expected to become an important differentiating capability of the
broader Execution System.

However:

> **Purpose is not a V1 implementation requirement.**

No finalized Purpose domain model is being established at this stage.

------------------------------------------------------------------------

## 15.2 Why Purpose Exists Conceptually

A future execution record may be relevant to multiple broader objectives
or domains.

For example:

``` text
Action Plan:
Do 30 push-ups
```

It could eventually serve:

``` text
Health System
→ Maintain physical health

Goal System
→ Reach 50 push-ups

Fitness System
→ Improve strength
```

The execution itself remains one Action Plan.

Multiple future purposes may converge on that same execution.

------------------------------------------------------------------------

## 15.3 Purpose as a Future Integration Concept

Future domain systems may interact with the Execution System.

Conceptually:

``` text
Health System ─────┐
Goal System ───────┤
Finance System ────┤
Learning System ───┤
Other Systems ─────┤
User ──────────────┘
          │
          ▼
       Purpose
          │
          ├── Action Plan
          └── Action Entry
```

The important architectural direction is that the Execution System
should eventually be able to accept contextual meaning from new systems
without changing its core execution model every time a new domain is
introduced.

------------------------------------------------------------------------

## 15.4 Purpose Is Not Implemented in V1

V1 deliberately does not implement:

-   a finalized Purpose entity;
-   Purpose relationships;
-   Purpose prioritization;
-   Purpose hierarchy;
-   Purpose scoring;
-   automatic purpose matching;
-   external-system purpose contracts;
-   purpose-based dashboard ranking;
-   AI-based purpose inference.

These belong to a future phase.

The decision to defer them is deliberate.

> **Purpose is documented now so that its architectural importance is
> not lost, not because its final implementation has been designed.**

------------------------------------------------------------------------

# 16. Future External-System Integration

The conceptual future architecture is:

``` text
External Domain System
        │
        │ execution requirement
        ▼
Action Plan Creation Boundary
        │
        ▼
Action Plan
        │
        ├── future Purpose associations
        │
        ▼
Action Entry
```

A future system should not directly manipulate internal Action Plan
implementation details.

Instead, the Execution Management System should expose a stable boundary
through which another system can express:

> "This is an execution requirement that should exist."

The exact contract is intentionally deferred until the first real
integration is designed.

------------------------------------------------------------------------

# 17. Future Plan Convergence

A future challenge is that multiple systems may identify the same
real-world execution requirement.

Example:

``` text
Health System:
Create "Do push-ups"

Goal System:
Create "Do push-ups"
```

The desired future behavior may be:

``` text
                 ┌── Health Purpose
                 │
One Action Plan ─┼── Goal Purpose
                 │
                 └── Other Purpose
```

rather than:

``` text
Action Plan A: Do push-ups
Action Plan B: Do push-ups
```

However, the mechanism for determining whether two requests represent
the same relevant Action Plan is **not part of V1**.

Potential future approaches may include:

-   deterministic matching;
-   rule-based matching;
-   user-assisted resolution;
-   AI-assisted resolution.

No specific approach is finalized here.

------------------------------------------------------------------------

# 18. Future Dashboard Direction

The V1 dashboard should primarily answer:

> **What do I need to execute now or during the relevant period?**

The dashboard should be based on Action Plans.

Action Entries provide the historical record of execution.

Purpose may eventually allow richer views such as:

-   actions grouped by purpose;
-   actions prioritized by purpose;
-   understanding what today's actions serve;
-   seeing how multiple domains contribute to execution;
-   identifying neglected purposes;
-   analyzing execution against broader objectives.

These are future capabilities, not V1 requirements.

------------------------------------------------------------------------

# 19. Explicitly Deferred Concerns

The following are intentionally outside the finalized V1 domain
specification.

## 19.1 Purpose

Deferred:

-   final Purpose entity;
-   Purpose schema;
-   Purpose cardinality;
-   Purpose source/provider model;
-   Purpose API;
-   Purpose prioritization;
-   Purpose matching.

## 19.2 Advanced Scheduling

Deferred:

-   full recurrence engine;
-   complex recurrence rules;
-   calendar synchronization;
-   cross-domain scheduling;
-   advanced time allocation.

V1 only needs sufficient temporal information to represent when an
Action Plan is relevant.

## 19.3 Advanced Execution Semantics

Deferred:

-   partial completion;
-   quantities;
-   durations;
-   measurements;
-   rich outcome models;
-   multi-step execution;
-   dependencies;
-   subtasks.

These may be introduced when actual requirements justify them.

## 19.4 External Integration

Deferred:

-   event-driven integration;
-   synchronous vs asynchronous contracts;
-   authentication/authorization model for external systems;
-   idempotency strategy;
-   duplicate plan resolution;
-   versioned integration contracts.

These should be designed when the first external system is actually
introduced.

## 19.5 AI and Analytics

Deferred:

-   AI plan generation;
-   AI plan matching;
-   behavioral inference;
-   predictive execution analysis;
-   automatic prioritization;
-   purpose inference.

------------------------------------------------------------------------

# 20. V1 Domain Invariants

The following invariants should be preserved during database and
implementation design.

### Action Plan

1.  An Action Plan represents intention.
2.  An Action Plan belongs to an owner.
3.  An Action Plan describes what is intended.
4.  An Action Plan has a temporal execution context.
5.  V1 supports DO and AVOID intentions.
6.  V1 supports ACTIVE, COMPLETED, MISSED, and CANCELLED plan states.
7.  MISSED represents an intention whose applicable execution window
    ended without qualifying fulfillment.
8.  COMPLETED represents fulfillment of the intention.
9.  An Action Plan does not convert into an Action Entry.
10. An Action Plan can exist without an Action Entry.

### Action Entry

11. An Action Entry represents recorded execution/reality.
12. An Action Entry is independently identifiable.
13. An Action Entry belongs to an owner.
14. An Action Entry records what happened/was recorded.
15. An Action Entry has a meaningful timestamp.
16. V1 supports DID and AVOIDED action types.
17. Action Entry type is not a lifecycle status.
18. An Action Entry may exist without an Action Plan.
19. An Action Entry may optionally reference an Action Plan.
20. An Action Entry should not require success/failure interpretation
    fields.

### Cross-domain

21. Action Plan and Action Entry remain separate concepts.
22. The core model remains domain-agnostic.
23. V1 must not depend on external domain systems.
24. Purpose is not required for V1 execution.
25. Purpose remains a future extension point.
26. Future external systems should not require changes to the
    fundamental meaning of Action Plan or Action Entry merely because
    they are introduced.
27. Implementation should favor simplicity until a concrete requirement
    justifies expansion.

------------------------------------------------------------------------

# 21. V1 Domain Model Summary

The V1 model can be represented simply as:

``` text
                 ┌──────────────────────┐
                 │     ACTION PLAN      │
                 │                      │
                 │ What                 │
                 │ When                 │
                 │ DO / AVOID           │
                 │ ACTIVE / COMPLETED   │
                 │ MISSED / CANCELLED   │
                 └──────────┬───────────┘
                            │
                     optional reference
                            │
                            ▼
                 ┌──────────────────────┐
                 │     ACTION ENTRY     │
                 │                      │
                 │ What                 │
                 │ When                 │
                 │ DID / AVOIDED        │
                 └──────────────────────┘
```

Independently:

``` text
Action Entry
    └── may exist without Action Plan
```

And in the future:

``` text
                    PURPOSE
                       │
              ┌────────┴────────┐
              ▼                 ▼
        ACTION PLAN        ACTION ENTRY
```

Purpose is intentionally outside the V1 implementation.

------------------------------------------------------------------------

# 22. V1 Scope Decision

The V1 implementation should be considered successful if a user can
perform the following basic loop:

``` text
1. Create an Action Plan
        ↓
2. See what is intended for execution
        ↓
3. Execute / fulfill it
        ↓
4. Record an Action Entry
        ↓
5. Preserve the relationship when applicable
        ↓
6. Preserve the historical record
```

It should also support:

``` text
Create Action Entry directly
        ↓
No Action Plan required
```

This is the minimum viable expression of the core execution philosophy.

------------------------------------------------------------------------

# 23. What V1 Intentionally Does Not Claim

V1 does not claim to be:

-   the final Execution System architecture;
-   a complete productivity platform;
-   a complete life-management platform;
-   a complete goal/habit/project system;
-   a fully integrated multi-domain orchestration engine;
-   a purpose-driven prioritization engine;
-   a complete automation platform.

V1 is the **first executable implementation of the execution core**.

Its purpose is to establish a useful foundation that can be tested in
real life.

------------------------------------------------------------------------

# 24. Transition to Phase 2 --- Database Design

Phase 1 is considered complete when the domain decisions above are
accepted.

Phase 2 should begin from this document and the Phase 0 Conceptual
Specification.

Phase 2 should focus on translating the domain model into a persistence
design.

The next phase should answer questions such as:

-   relational vs other database approach;
-   table structure;
-   primary keys;
-   foreign keys;
-   column types;
-   enum persistence;
-   timestamps;
-   indexes;
-   constraints;
-   ownership representation;
-   Action Plan ↔ Action Entry relationship;
-   status persistence;
-   temporal representation;
-   audit fields if required;
-   deletion/retention behavior;
-   migration strategy.

Phase 2 should **not reopen the conceptual definition of Action Plan and
Action Entry unless database design reveals a genuine domain
inconsistency**.

Likewise, Purpose should remain deferred unless a concrete V1
persistence requirement emerges.

------------------------------------------------------------------------

# 25. Final Phase 1 Statement

The V1 Detailed Domain Specification establishes the Execution
Management System around two implemented first-class concepts:

> **Action Plan --- intention.**

> **Action Entry --- recorded reality.**

An Action Plan expresses what the user intends to execute and when.

An Action Entry records what was actually executed, avoided, or
otherwise recorded.

The two are independent.

An Action Entry may reference an Action Plan, but does not require one.

The V1 model supports two fundamental intention modes:

``` text
DO
AVOID
```

and two corresponding recorded action types:

``` text
DID
AVOIDED
```

The Action Plan has its own lifecycle:

``` text
ACTIVE
COMPLETED
MISSED
CANCELLED
```

The model deliberately avoids unnecessary abstraction and
domain-specific dependencies.

Purpose is retained as an important **future domain concept**,
particularly for enabling multiple systems and users to associate
broader meaning with a common execution. It is intentionally not
implemented or finalized in V1.

This establishes a practical V1 foundation while preserving the
architectural direction of the broader Execution System.

The next phase is therefore:

``` text
PHASE 0
Conceptual Specification
        ↓
PHASE 1
Detailed Domain Specification
        ↓
PHASE 2
Database Design
        ↓
PHASE 3+
Implementation / APIs / UI / Integration
```

**Phase 1 status: FINALIZED FOR V1.**
