# SRL-15 Acceptance and performance

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| NFR-01 | With 1,000 stored reservations and 10 users sending 200 availability requests, 95 percent of the answers shall arrive within 300 ms. Measured over HTTP on the CI runner with the in-memory database. | System / non-functional (performance) | Team analysis | Should | SR-11 | `AcceptanceTest.availabilityStaysFastUnderLoad` |
| SR-18 | The system shall refuse a new reservation when the student already holds an active reservation in another room that overlaps it. Administrators are not limited. | System / functional, domain rule | Work item SRL-15, part 2 (issue #15) | Should | SR-02, SR-08, SR-09 | `OnePlaceAtATimeTest` |

The measured value is printed in the test log as `NFR-01 p95 = … ms`.

**Limitation.** The check uses H2 on one machine. It shows that the code is not slow. It does not predict production speed on PostgreSQL over a network.

## Acceptance scenarios

| Scenario | Requirements | Test |
|---|---|---|
| Reserve, conflict, cancel, reserve again | UR-01, UR-02, UR-03, SR-02, SR-08 | `aRoomIsReservedCancelledAndReservedBySomeoneElse` |
| Invalid request stores nothing | SR-04 | `anInvalidRequestIsExplainedAndStoresNothing` |
| Authority | UR-04, SR-07, SR-10 | `onlyTheAdministratorSeesAndCancelsOtherPeoplesReservations` |

The tests start a real server, sign in through the login form and send the same requests as the web pages.

## One place at a time

An overlap in the same room is still refused with `SLOT_TAKEN` (SR-02). The rule locks the student before it checks, because two requests for different rooms do not share a room lock.

Given a student who holds 10:00–11:00 in Room A:

1. 10:30–11:30 in Room B is refused with `ALREADY_BUSY` and nothing is stored.
2. 11:00–12:00 in Room B is accepted.
3. Another student can still reserve Room B from 10:30 to 11:30.
4. Of two simultaneous requests from one student for two rooms at the same time, exactly one is accepted.
