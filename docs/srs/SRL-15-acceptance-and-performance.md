# SRL-15 Acceptance and performance

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| NFR-01 | With 1,000 stored reservations and 10 users sending 200 availability requests, 95 percent of the answers shall arrive within 300 ms. Measured over HTTP on the CI runner with the in-memory database. | System / non-functional (performance) | Team analysis | Should | SR-11 | `AcceptanceTest.availabilityStaysFastUnderLoad` |

The measured value is printed in the test log as `NFR-01 p95 = … ms`.

**Limitation.** The check uses H2 on one machine. It shows that the code is not slow. It does not predict production speed on PostgreSQL over a network.

## Acceptance scenarios

| Scenario | Requirements | Test |
|---|---|---|
| Reserve, conflict, cancel, reserve again | UR-01, UR-02, UR-03, SR-02, SR-08 | `aRoomIsReservedCancelledAndReservedBySomeoneElse` |
| Invalid request stores nothing | SR-04 | `anInvalidRequestIsExplainedAndStoresNothing` |
| Authority | UR-04, SR-07, SR-10 | `onlyTheAdministratorSeesAndCancelsOtherPeoplesReservations` |

The tests start a real server, sign in through the login form and send the same requests as the web pages.
