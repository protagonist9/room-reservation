# SRL-08 Availability

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-01 | A student shall be able to see when a room is free on a chosen day. | User / functional | Course brief, Topic 1 (availability) | Must | UR-05 | `AvailabilityControllerTest` |
| SR-11 | The system shall return the free periods of a room between opening and closing time, leaving out active reservations and time that has already passed. | System / functional | Derived from UR-01 | Must | SR-04, SR-08 | `FreeSlotsTest`, `AvailabilityControllerTest` |

**Privacy.** The answer contains only free periods. It never says who holds the other ones.

**Limitation.** Availability is a snapshot. Someone else may take the slot before the student submits, and then SR-09 decides.

## Scenario: find a time for a group

**Initial state.** Study Room A is reserved tomorrow from 10:00 to 11:00.
**Normal flow.** The student picks the room and tomorrow's date. The system shows 08:00–10:00 and 11:00–22:00.
**Exception.** For a past date, a full day or a closed room the list is empty.
**Final state.** Nothing is stored.

## Acceptance criteria

1. An empty day is one period, 08:00–22:00.
2. Two adjacent reservations leave no zero-length period between them.
3. For today, free time starts now, not at 08:00.
