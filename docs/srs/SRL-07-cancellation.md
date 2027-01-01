# SRL-07 My reservations and cancellation

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-03 | A student shall be able to see and cancel their own reservations. | User / functional | Course brief, Topic 1 (cancellation) | Must | UR-05 | `CancellationTest` |
| SR-10 | The system shall let only the owner or an administrator cancel a reservation, and only before it starts. | System / functional, domain rule | Course brief, Topic 1 (cancellation authority) | Must | SR-07, SR-08 | `CancellationTest` |

**Conflict, settled with the client on 1 January 2027.** Students want to cancel at any time. The administrator wants rooms back early enough for others to use. The baseline allowed cancellation until the start. Now students can cancel until 30 minutes before the start and administrators until the start (CR-003). The current decision table is in [SRL-12](SRL-12-student-page.md), the one below is the baseline.

## Decision table, baseline version

| Owner or administrator | Still active | Before the start | Outcome |
|---|---|---|---|
| No | any | any | 403 `NOT_YOUR_RESERVATION` |
| Yes | No | any | 409 `NOT_ACTIVE` |
| Yes | Yes | No | 409 `ALREADY_STARTED` |
| Yes | Yes | Yes | Cancelled; the room is free again |

## Form-based specification: cancel a reservation

| Field | Content |
|---|---|
| Function | Cancel a reservation |
| Inputs | Reservation number. The user and role come from the sign-in |
| Precondition | The user is signed in |
| Action | Find the reservation, check authority, check status and time, then mark it cancelled |
| Output | The updated reservation |
| Postcondition | Status is Cancelled, with who and when recorded |
| Errors | See the decision table, plus 404 `RESERVATION_NOT_FOUND` |

## Scenario: a plan falls through

**Initial state.** Student 1 holds a reservation for tomorrow.
**Normal flow.** They open "My reservations" and cancel. The reservation shows as cancelled.
**Exception.** Student 2 tries to cancel it by number. The system refuses and the reservation stays confirmed.
**Final state.** The room can be reserved again for that time.
