# Software requirements

Version 0.1, initial baseline. Each work item adds its requirements in its own file next to this one.

## Introduction

**Problem.** Students need to know whether a study room or laboratory is free, and need a reservation others respect. Administrators need one place to see and manage reservations.

**Intended outcome.** A room is never promised to two people for the same time, and everyone can see why a request was refused.

**In scope.** Availability, reservation with conflict handling, cancellation, administrator view, laboratory approval.

**Out of scope.** Calendar integration, recurring reservations, notifications, university sign-on, editing rooms on screen.

**Could be deferred.** The student quota and the laboratory approval. The main workflow works without them.

## Client and stakeholders

The client is **simulated**: the administrator of a university library that also manages teaching laboratories. A person outside the development work must play this role.

| Role | Goal | Conflict | Decides about |
|---|---|---|---|
| Library administrator (client, operates the system) | Fair use, few empty rooms | Wants early cancellation | Scope, rules, acceptance |
| Student (user) | A room at a suitable time | Wants to cancel at any time | – |
| Laboratory technician (affected, does not use the system) | Labs used only when prepared | Wants approval before use | Consulted on laboratory rules |

| To be filled in by the team | |
|---|---|
| Person playing the client, and how to reach them | |
| Independent reviewer of the requirements | |

## Elicitation

1. **Document analysis.** Course brief, Topic 1. Done. Result: the candidate requirements below.
2. **Interview with the client.** To do in week 1. Record date, participants, answers and decisions in [evidence-index.md](../evidence-index.md).

Questions for the interview:

1. May one booking start exactly when another ends?
2. Are 08:00–22:00 and at most 3 hours right, for laboratories too?
3. Until when may a student cancel? What happens if nobody shows up?
4. When a room closes, what should happen to its existing reservations?
5. Should a pending laboratory request block the slot for others?

## Requirements overview

Full records with rationale, criteria and tests are in the file of each work item.

| ID | Short form | Work item | Status |
|---|---|---|---|
| UR-01, SR-11 | See free time | SRL-08 | Proposed |
| UR-02, SR-09, NFR-02 | Reserve a room, one winner | SRL-06 | Proposed |
| UR-03, SR-10 | See and cancel own reservations | SRL-07 | Proposed |
| UR-04, SR-12 | Administrator view, close rooms | SRL-09, SRL-14 | Proposed |
| UR-05, SR-07 | Sign-in and roles | SRL-04 | Proposed |
| UR-06, SR-14 | Laboratory approval | SRL-13 | Proposed, CR-002 |
| SR-01, SR-02 | Interval and overlap rule | SRL-01 | Proposed |
| SR-03 | Room catalogue | SRL-02 | Proposed |
| SR-04, SR-05, SR-06 | Opening hours, duration, not in the past | SRL-03 | Proposed |
| SR-08 | Reservation lifecycle | SRL-05 | Proposed |
| SR-13 | Student quota | SRL-11 | Proposed, CR-001 |
| NFR-01 | Availability p95 at most 300 ms | SRL-15 | Proposed |
| NFR-03 | At least 80 percent line coverage, all code except the start class | Build | Proposed |
| NFR-04 | 4 of 5 new users succeed within 3 minutes | SRL-12 | Proposed |
| NFR-05 | Rollback within 5 minutes | SRL-10, SRL-15 | Proposed |
| OR-01 | Every change is reviewed by another member | Branch rule | Proposed |
| OR-02 | Every change is built and tested automatically | SRL-10 | Proposed |

Status values: Proposed, Approved (by the client), Implemented, Verified.

## Use cases

```mermaid
flowchart LR
    S([Student])
    A([Administrator])
    subgraph system [Reservation system]
        U1(View availability)
        U2(Reserve a room)
        U3(Cancel a reservation)
        U4(View all reservations)
        U5(Close or reopen a room)
        U6(Decide laboratory requests)
    end
    S --- U1
    S --- U2
    S --- U3
    A --- U3
    A --- U4
    A --- U5
    A --- U6
```

Class and state diagrams: SRL-05, updated in SRL-13. Sequence diagrams: SRL-06 (two competing requests) and SRL-13 (approval).

## Architecture

```mermaid
flowchart LR
    B[Browser pages] -->|JSON over HTTP| C[Controllers]
    C --> S[Services: rules and transactions]
    S --> R[Repositories]
    R --> D[(H2 or PostgreSQL)]
```

| Decision | Reason | Trade-off |
|---|---|---|
| One application, packages by feature | Five people can work side by side | Cannot be scaled in parts, which nobody needs |
| Rules run in services and entities, never in the page | One place to test; the page cannot bypass a rule | The page learns about a broken rule only after sending |
| Lock the room row while booking | See SRL-06 | Bookings of one room wait for each other |

**Error interface (SR-15).** Every refusal is `application/problem+json` with a stable `code`, for example `SLOT_TAKEN`. Verified by `ApiExceptionHandlerTest`.

## Glossary

| Term | Meaning |
|---|---|
| Active reservation | Pending or confirmed. It occupies the room |
| Slot | Time from a start up to, but not including, an end |
| Quota | Number of active reservations a student may hold |

## Risks

| Risk | Likelihood | Impact | Mitigation | Owner |
|---|---|---|---|---|
| Two bookings for one slot | Medium | High | Lock and concurrency test (SRL-06) | Rafet |
| Nobody plays the client in time | Medium | High | Agree on a person and a weekly time in week 1 | Tarık |
| Members cannot explain applied patches | High | High | Review questions, defense question per item, own TDD cycle | Everyone |
| A late item blocks the next week | Medium | Medium | Work-in-progress limits; finish before starting | Mert |
| The deployment works only on one computer | Medium | Medium | Independent setup attempt in week 2 | Ahmet |
