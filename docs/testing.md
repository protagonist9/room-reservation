# Test strategy and TDD records

| Level | What it checks | Example |
|---|---|---|
| Unit | Rules and boundaries, with a fixed clock | `TimeSlotTest`, `BookingPolicyTest` |
| Integration | HTTP, security, database and migrations together | `BookingControllerTest`, `ReservationRepositoryTest` |
| Concurrency | Competing requests with real transactions | `ConcurrentBookingTest` |
| Acceptance | The main workflow against a running server | `AcceptanceTest` |

**Coverage.** `./mvnw verify` fails below 80 percent line coverage. Only the start class is excluded, because it contains no rule.

## How the code was tested first, and how it was not

The patches in `team/patches` contain tests and code that were prepared together with AI assistance. **They are not evidence of test-driven development.** Our TDD evidence is the table below: each member writes one rule alone, test first, and the Red and Green commits stay in the history because we merge without squashing.

| Member | Work item and rule | Red commit | Failure output (short) | Why it showed missing behavior | Green commit | Refactoring, or why none |
|---|---|---|---|---|---|---|
| Rafet | SRL-11, booking horizon | | | | | |
| Tarık | SRL-12, late cancellation | | | | | |
| Mert | SRL-13, quarter-hour grid | | | | | |
| Sencer | SRL-14, no closing during use | | | | | |
| Ahmet | SRL-15, one place at a time | | | | | |

## Fault injection

Break one important rule on purpose in a separate copy, show which test notices, then restore it. Suggestion: remove `@Lock` in `RoomRepository` and run `ConcurrentBookingTest`.

| Date | By | Fault | Test that failed | Output | Passing again after restore |
|---|---|---|---|---|---|
| 2026-12-19 | Claude Code, run at Mert's request | Removed `@Lock` from `findForUpdate` in `RoomRepository` | `ConcurrentBookingTest.onlyOneOfManySimultaneousRequestsWins` | `Expected size: 1 but was: 10`: all 10 requests were booked | Yes, 1 test, 0 failures |
