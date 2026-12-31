# SRL-11 Student booking quota (CR-001)

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| SR-13 | The system shall refuse a new reservation when the student already holds 3 active reservations that have not ended. Administrators have no quota. | System / functional, domain rule | CR-001, from the change challenge in the course brief | Should | SR-08, SR-09 | `StudentQuotaTest` |

## What changes

| | Before | After |
|---|---|---|
| Rule | A student can reserve any number of free slots | At most 3 active reservations |
| Code | `BookingService` runs no additional rules | `StudentQuotaRule`; `BookingService` itself is unchanged |
| Tests | No limit was tested | `StudentQuotaTest` added; no earlier test had to change |

**Impact.** Counting per student needs its own lock. The room lock does not stop one student from booking two different rooms at the same moment. The order is always room first, then user, so two bookings cannot block each other forever.

## Acceptance criteria

1. The third active reservation is accepted, the fourth is refused with `QUOTA_REACHED` and nothing is stored.
2. Cancelling one reservation allows another.
3. Finished reservations do not count.
4. Three simultaneous requests from a student who holds two reservations produce exactly one more.

The limit is a setting: `booking.student-quota`.
