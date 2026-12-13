# SRL-03 Opening hours and maximum duration

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| SR-04 | The system shall accept a reservation only if it starts at or after 08:00 and ends at or before 22:00 on the same day. | System / functional, domain rule | Course brief, Topic 1 (opening hours) | Must | SR-01 | `BookingPolicyTest` |
| SR-05 | The system shall reject a reservation longer than 3 hours. | System / functional, domain rule | Course brief, Topic 1 (maximum duration) | Must | SR-01 | `BookingPolicyTest` |
| SR-06 | The system shall reject a reservation whose start has already passed. | System / functional | Team analysis | Must | – | `BookingPolicyTest` |

**Assumption.** 08:00, 22:00 and 3 hours are our proposal. They are settings (`booking.opens-at`, `booking.closes-at`, `booking.max-duration`), so the client can change them without a code change.

## Decision table

Checks run left to right and the first failure is reported.

| Start not in the past | Inside opening hours, same day | At most 3 h | Outcome |
|---|---|---|---|
| No | any | any | `START_IN_PAST` |
| Yes | No | any | `OUTSIDE_OPENING_HOURS` |
| Yes | Yes | No | `DURATION_TOO_LONG` |
| Yes | Yes | Yes | Accepted by this policy; the overlap check follows |
