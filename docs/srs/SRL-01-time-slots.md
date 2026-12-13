# SRL-01 Time slots and overlap

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| SR-01 | The system shall treat a reservation as a half-open interval [start, end) and shall reject it when the end is not after the start. | System / functional | Course brief, Topic 1 (interval overlap) | Must | – | `TimeSlotTest` |
| SR-02 | The system shall reject a reservation that overlaps an active reservation of the same room. | System / functional, domain rule | Course brief, Topic 1 and section 3 example | Must | SR-01 | `TimeSlotTest`, `BookingServiceTest` (SRL-06) |

**Rationale.** With a half-open interval, 10:00–11:00 and 11:00–12:00 do not collide, so a room can be used back to back.

**Ambiguity.** "No overlapping bookings" does not say whether touching bookings are allowed. We read it as allowed. Confirm this with the client and record the answer in the change log.

## Acceptance criteria

Given a booking from 10:00 to 11:00:

1. 10:30–11:30 overlaps.
2. 11:00–12:00 and 09:00–10:00 do not overlap.
3. 10:00–10:00 and 11:00–10:00 are refused with `INVALID_INTERVAL`.
