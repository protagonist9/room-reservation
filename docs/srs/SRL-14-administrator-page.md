# SRL-14 Administrator page

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-04, UR-06 | See SRL-09 and SRL-13. This page makes them usable without API tools. | User / functional | Course brief, Topic 1 | Must | – | `ClosedRoomTest` and the client walkthrough |
| SR-12 | Second half: a closed room refuses new reservations and shows no free time. Existing reservations stay. | System / functional | Derived from UR-04 | Must | SR-09, SR-11 | `ClosedRoomTest` |
| SR-20 | The system shall refuse to close a room while an active reservation is running in it. A reservation runs from its start up to, but not including, its end. | System / functional, domain rule | Work item SRL-14, part 2 (issue #14) | Should | SR-02, SR-12 | `ClosedRoomTest` |

**Blocked by SRL-13.** The waiting list needs its API. Merge SRL-13 first.

## Scenario: a laboratory goes out of service

**Initial state.** Student 1 has reserved a room for tomorrow.
**Normal flow.** The administrator closes the room. Nobody can make a new reservation there, and the availability list is empty.
**Exception.** A student who still has the old page open and submits gets "This room is closed for reservations."
**Concurrent activity.** A booking sent at the same moment may still succeed if it got the room first. The administrator sees it in the list.
**Final state.** Student 1's reservation is still there. The administrator decides whether to cancel it.

## No closing during use

| Reservation in the room | Closing now |
|---|---|
| Starts later | Accepted, the reservation stays |
| Starts exactly now, or is running | 409 `ROOM_IN_USE`, the room stays open |
| Ends exactly now, or ended earlier | Accepted |
| Rejected or cancelled | Accepted, it does not occupy the room |

Acceptance criteria:

1. Closing during a reservation is refused with `ROOM_IN_USE` and the room stays open.
2. Closing exactly at the end of a reservation is accepted.

**Known limitation, CR-008 is deferred.** A pending laboratory request counts as active, as everywhere else in the system. If its start has passed without a decision, the administrator rejects it first and can then close the room.

## Client walkthrough

Let the client, or the person playing the client, do these steps. Write down the date, who took part and what they said.

1. Find tomorrow's reservations for one room.
2. Approve one laboratory request and reject another.
3. Close a room and reopen it.

| Date | Participant and role | Finding | Decision |
|---|---|---|---|
| 2027-01-01 | Ahmet Pehlivanlar, client | Step 1 done, easy. Wants a "Tomorrow" button | Logged as CR-012 |
| 2027-01-01 | Ahmet Pehlivanlar, client | Step 2 done, one click each. Too little information about the request, no reason for a rejection | Logged as CR-012 and CR-007 |
| 2027-01-01 | Ahmet Pehlivanlar, client | Step 3 done, but closing gives no confirmation and no warning about a reservation for the next day | Logged as CR-005, the client's first priority |

Details are in the [meeting record](../meetings/2027-01-01-client-meeting.md).
