# SRL-06 Reserving a room

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-02 | A student shall be able to reserve a free room for a chosen time. | User / functional | Course brief, Topic 1 | Must | UR-05 | `BookingControllerTest` |
| SR-09 | When several requests for overlapping times of one room arrive together, the system shall accept exactly one and refuse the others with `SLOT_TAKEN`. | System / functional, domain rule | Course brief, Topic 1 (simultaneous requests) | Must | SR-02 | `ConcurrentBookingTest` |
| NFR-02 | With 20 simultaneous requests for the same room and time, exactly 1 reservation shall exist afterwards. | System / non-functional (integrity) | Derived from SR-09 | Must | SR-09 | `ConcurrentBookingTest` |

## Form-based specification: reserve a room

| Field | Content |
|---|---|
| Function | Reserve a room |
| Inputs | Room, start, end. The user comes from the sign-in, never from the request body |
| Precondition | The user is signed in |
| Action | 1. Check interval, opening hours, duration. 2. Lock the room. 3. Check the room is open. 4. Run the additional booking rules. 5. Check for overlap. 6. Store the reservation |
| Output | The new reservation, HTTP 201 |
| Postcondition | One more active reservation, or nothing changed if any check failed |
| Errors | `INVALID_INTERVAL`, `START_IN_PAST`, `OUTSIDE_OPENING_HOURS`, `DURATION_TOO_LONG`, `NOT_ON_GRID`, `TOO_FAR_AHEAD` (400), `ROOM_NOT_FOUND` (404), `ROOM_CLOSED`, `SLOT_TAKEN`, `QUOTA_REACHED`, `ALREADY_BUSY` (409) |

The additional booking rules in step 4 were added later: quota and 14 days ([SRL-11](SRL-11-student-quota.md)), quarter-hour grid ([SRL-13](SRL-13-laboratory-approval.md)) and one place at a time ([SRL-15](SRL-15-acceptance-and-performance.md)).

## Scenario: two students want the same room

**Initial state.** Study Room A is free tomorrow from 10:00 to 11:00. Two students send the request at the same moment.

```mermaid
sequenceDiagram
    actor S1 as Student 1
    actor S2 as Student 2
    participant B as BookingService
    participant DB as Database
    S1->>B: book(Room A, 10:00-11:00)
    S2->>B: book(Room A, 10:00-11:00)
    B->>DB: lock Room A for Student 1
    B->>DB: lock Room A for Student 2 (waits)
    B->>DB: no overlap, insert, commit
    DB-->>S1: confirmed
    Note over DB: the lock is released
    B->>DB: overlap found for Student 2
    B-->>S2: 409 SLOT_TAKEN
```

**Final state.** One reservation, owned by whichever request got the lock first.

## Decision: lock the room row

| Option | For | Against |
|---|---|---|
| Lock the room row (chosen) | Short, works on H2 and PostgreSQL, covers rules that need a count | Bookings of one room wait for each other |
| Database exclusion constraint | Strongest guarantee | PostgreSQL only, so our tests could not use H2 |
| Check without a lock | Simplest | Two requests can both see a free room |

## Acceptance criteria

1. A free study room is reserved and confirmed. A laboratory is reserved and waits for approval (CR-002).
2. With a booking from 10:00 to 11:00, a request for 10:30–11:30 is refused, the first booking is unchanged and nothing new is stored.
3. A request for 11:00–12:00 is accepted.
4. After cancellation the same time can be reserved again.
