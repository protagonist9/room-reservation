# SRL-14 Administrator page

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-04, UR-06 | See SRL-09 and SRL-13. This page makes them usable without API tools. | User / functional | Course brief, Topic 1 | Must | – | `ClosedRoomTest` and the client walkthrough |
| SR-12 | Second half: a closed room refuses new reservations and shows no free time. Existing reservations stay. | System / functional | Derived from UR-04 | Must | SR-09, SR-11 | `ClosedRoomTest` |

**Blocked by SRL-13.** The waiting list needs its API. Merge SRL-13 first.

## Scenario: a laboratory goes out of service

**Initial state.** Student 1 has reserved a room for tomorrow.
**Normal flow.** The administrator closes the room. Nobody can make a new reservation there, and the availability list is empty.
**Exception.** A student who still has the old page open and submits gets "This room is closed for reservations."
**Concurrent activity.** A booking sent at the same moment may still succeed if it got the room first. The administrator sees it in the list.
**Final state.** Student 1's reservation is still there. The administrator decides whether to cancel it.

## Client walkthrough

Let the client, or the person playing the client, do these steps. Write down the date, who took part and what they said.

1. Find tomorrow's reservations for one room.
2. Approve one laboratory request and reject another.
3. Close a room and reopen it.

| Date | Participant and role | Finding | Decision |
|---|---|---|---|
| | | | |
