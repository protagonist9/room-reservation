# SRL-12 Student page

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-01, UR-02, UR-03 | See SRL-06, SRL-07 and SRL-08. This page makes them usable without API tools. | User / functional | Course brief, Topic 1 | Must | – | `StudentPageTest` and the usability check |
| NFR-04 | At least 4 of 5 students who have never seen the system shall reserve a given room and time, and then cancel it, within 3 minutes and without help. | System / non-functional (usability) | Team analysis | Should | UR-02, UR-03 | Usability check below |
| SR-19 | The system shall refuse a student's cancellation from 30 minutes before the start. An administrator can still cancel until the start. | System / functional, domain rule | Work item SRL-12, part 2 (issue #12) | Should | SR-10 | `CancellationTest` |

## Late cancellation

| | Before | After |
|---|---|---|
| Rule | The owner can cancel until the start | A student can cancel while more than 30 minutes remain, an administrator until the start |
| Code | `CancellationService` checks only authority | `CancellationService` also checks the time for students; `Reservation` is unchanged |
| Test | `cancellationEndsExactlyAtTheStart` | **Replaced** by `anAdministratorCanCancelUntilExactlyTheStart`, because it expected a student to cancel one minute before the start, which is no longer allowed |

Decision table, replaces the one in SRL-07. The first matching row applies.

| Who | Time | Still active | Outcome |
|---|---|---|---|
| Another student | any | any | 403 `NOT_YOUR_RESERVATION` |
| Owner, a student | 30 minutes before the start or later | any | 409 `TOO_LATE_TO_CANCEL` |
| Owner or administrator | any | No | 409 `NOT_ACTIVE` |
| Administrator | at the start or later | Yes | 409 `ALREADY_STARTED` |
| Owner or administrator | earlier | Yes | Cancelled; the room is free again |

Acceptance criteria:

1. A student can cancel 31 minutes before the start.
2. 30 minutes before the start the same request is refused with `TOO_LATE_TO_CANCEL` and the reservation stays confirmed.
3. An administrator can still cancel that reservation.

## Usability check

> Task: Reserve a room for tomorrow. Then cancel it.

| Date | Participants | Result |
|---|---|---|
| 2027-01-01 | Team members | Reported as done without problems. No times were written down |
| 2027-01-01 | Client (role-player) | Used the student page during the [client meeting](../meetings/2027-01-01-client-meeting.md). The messages were clear. Today's free time started at 18:28 instead of 18:30 (D-6) |

**Limitation.** NFR-04 is our own target. Its time limit was not measured, and nobody who had never seen the system was timed.

## Decision: plain HTML and JavaScript

There are two small pages, so a front-end framework would add a second build and a second test setup without helping the booking rules. Rules stay on the server. The page only shows the server's message.

**Limitation.** Page behavior is checked by hand. The server rules behind it are tested automatically.
