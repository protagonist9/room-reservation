# SRL-05 Reservation lifecycle

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| SR-08 | The system shall allow only the status changes shown below, and a cancelled reservation shall no longer occupy its room. | System / functional | Course brief, Topic 1 (cancelled reservations) | Must | SR-01 | `ReservationTest`, `ReservationRepositoryTest` |

**Rationale.** Cancelled reservations are kept, not deleted, so administrators can see who cancelled and when.

## State diagram, baseline version

This is the first version. Since CR-002, laboratory requests can also be Pending and Rejected. The current diagram is in [SRL-13](SRL-13-laboratory-approval.md). Since CR-003, students can cancel only until 30 minutes before the start, see [SRL-12](SRL-12-student-page.md).

```mermaid
stateDiagram-v2
    [*] --> Confirmed: reserve
    Confirmed --> Cancelled: cancel, before the start
    Cancelled --> [*]
    Confirmed --> [*]: end time passes
```

## Core domain

```mermaid
classDiagram
    class Room {
        name
        category
        capacity
        active
    }
    class Reservation {
        startsAt
        endsAt
        status
        cancel(by, now)
    }
    class AppUser {
        username
        role
    }
    class TimeSlot {
        start
        end
        overlaps(other)
    }
    Room "1" --> "0..*" Reservation : is reserved by
    AppUser "1" --> "0..*" Reservation : owns
    Reservation ..> TimeSlot : interval rules
```

## Acceptance criteria

1. Cancelling stores who cancelled and when.
2. A second cancellation is refused with `NOT_ACTIVE` and changes nothing.
3. Cancelling at or after the start is refused with `ALREADY_STARTED`.
4. A cancelled reservation does not appear in an overlap search.
