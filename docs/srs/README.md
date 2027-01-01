# Software requirements

Version 0.2, 1 January 2027, describes release v1.0.0. Version 0.1 was the initial baseline. Changes are in the [change log](../change-log.md). Each work item adds its requirements in its own file next to this one.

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
| Person playing the client, and how to reach them | Ahmet Pehlivanlar, through Rafet |
| Independent reviewer of the requirements | Ahmet Pehlivanlar, on 1 January 2027 |

## Elicitation

1. **Document analysis.** Course brief, Topic 1. Done. Result: the candidate requirements below.
2. **Interview with the client.** Done on 1 January 2027, later than planned (week 1). Answers and decisions are in the [meeting record](../meetings/2027-01-01-client-meeting.md).

Questions asked:

1. May one booking start exactly when another ends?
2. Are 08:00–22:00 and at most 3 hours right, for laboratories too?
3. Until when may a student cancel? What happens if nobody shows up?
4. When a room closes, what should happen to its existing reservations?
5. Should a pending laboratory request block the slot for others?

## Requirements overview

Full records with rationale, criteria and tests are in the file of each work item.

| ID | Short form | Work item | Version | Status |
|---|---|---|---|---|
| UR-01 | See free time | SRL-08, SRL-12 | 1 | Verified by automated tests and a team check |
| UR-02 | Reserve a room | SRL-06, SRL-12 | 1 | Verified by automated tests and a team check |
| UR-03 | See and cancel own reservations | SRL-07, SRL-12 | 1 | Verified by automated tests and a team check |
| UR-04 | Administrator view, close rooms | SRL-09, SRL-14 | 1 | Verified in the walkthrough, CR-005 deferred |
| UR-05 | Sign-in | SRL-04 | 1 | Implemented |
| UR-06 | Decide laboratory requests | SRL-13, SRL-14 | 1 | Verified in the walkthrough, CR-007 deferred |
| SR-01, SR-02 | Interval and overlap rule | SRL-01, SRL-06 | 1 | Verified |
| SR-03 | Room catalogue | SRL-02 | 1 | Verified |
| SR-04, SR-05, SR-06 | Opening hours, duration, not in the past | SRL-03 | 1 | Verified |
| SR-07 | Roles and access | SRL-04 | 1 | Verified |
| SR-08 | Reservation lifecycle | SRL-05, SRL-13 | 2, CR-002 added Pending and Rejected | Verified |
| SR-09 | One winner for simultaneous requests | SRL-06 | 1 | Verified |
| SR-10 | Who can cancel, and until when | SRL-07, SRL-12 | 2, limited by SR-19 | Verified |
| SR-11 | Free periods of a room | SRL-08 | 1 | Verified |
| SR-12 | Administrator list, closed rooms | SRL-09, SRL-14 | 2, SRL-14 added the effect of closing | Verified |
| SR-13 | Student quota | SRL-11 | 1 | Verified |
| SR-14 | Laboratory approval | SRL-13 | 1 | Verified, CR-007 and CR-008 deferred |
| SR-15 | Every refusal has a stable code | Project setup | 1 | Verified |
| SR-16 | Start at most 14 days ahead | SRL-11 | 1 | Verified |
| SR-17 | Quarter-hour grid | SRL-13 | 1 | Verified |
| SR-18 | One place at a time | SRL-15 | 1 | Verified |
| SR-19 | No late cancellation by students | SRL-12 | 1 | Verified, CR-004 deferred |
| SR-20 | No closing during use | SRL-14 | 1 | Verified, CR-006 deferred |
| NFR-01 | Availability p95 at most 300 ms | SRL-15 | 1 | Verified, 39 ms |
| NFR-02 | 20 simultaneous requests, 1 reservation | SRL-06 | 1 | Verified |
| NFR-03 | At least 80 percent line coverage, all code except the start class | Build | 1 | Verified, 98.6 percent |
| NFR-04 | 4 of 5 new users succeed within 3 minutes | SRL-12 | 1 | Checked by the team without problems, time not measured |
| NFR-05 | Rollback within 5 minutes | SRL-10, SRL-15 | 1 | Verified, 12 seconds |
| OR-01 | Every change is reviewed by another member | Branch rule | 1 | Implemented |
| OR-02 | Every change is built and tested automatically | SRL-10 | 1 | Verified |

**Status.** Proposed: written down. Implemented: in the product. Verified: the test or measurement named in its record passes. UR-04 and UR-06 were checked in the client walkthrough. UR-01 to UR-03 were checked by the team on the student page.

**Approval.** On 1 January 2027 the client accepted SR-02, SR-12 to SR-14 and SR-16 to SR-19, and SR-04 and SR-05 for study rooms. For SR-20 the client wants an emergency option, which is deferred (CR-006). The other requirements were not reviewed.

**Version.** 1 is the first merged text. A higher number means the rule was changed later.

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
| Nobody plays the client in time. It happened: the first meeting was on 1 January, not in week 1 | Medium | High | Agree on a date for the next meeting at the end of each one | Tarık |
| Members cannot explain applied patches | High | High | Review questions, defense question per item, own TDD cycle | Everyone |
| A late item blocks the next week | Medium | Medium | Work-in-progress limits; finish before starting | Mert |
| The deployment works only on one computer | Medium | Medium | Independent setup attempt in week 2 | Ahmet |
