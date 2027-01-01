# SRL-09 Administrator view

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-04 | An administrator shall be able to see all reservations of a day and take a room out of use. | User / functional | Course brief, Topic 1 (administrator view) | Must | UR-05 | `AdminControllerTest` |
| SR-12 | The system shall list the reservations that start on a given day, filtered by room and status if requested, and shall refuse new reservations for a closed room. | System / functional | Derived from UR-04 | Must | SR-03, SR-07 | `AdminControllerTest`; refusal in `BookingService` (`ROOM_CLOSED`) |

**Conflict, settled with the client on 1 January 2027.** Closing a room could cancel its reservations automatically, or keep them so staff can contact people first. The baseline keeps them, because cancelling affects students who were not asked. The client agreed. They also want to see the affected reservations before closing, which is deferred (CR-005).

## Acceptance criteria

1. The list contains the reservations that start on the chosen day, in time order, including cancelled ones.
2. Room and status filters can be combined.
3. A student gets HTTP 403 and nothing changes.
4. Closing an unknown room gives HTTP 404.
5. Closing a room while a reservation is running is refused with `ROOM_IN_USE` (SR-20, added in [SRL-14](SRL-14-administrator-page.md)).
