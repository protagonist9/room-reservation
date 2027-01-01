# Test strategy and TDD records

| Level | What it checks | Example |
|---|---|---|
| Unit | Rules and boundaries, with a fixed clock | `TimeSlotTest`, `BookingPolicyTest` |
| Integration | HTTP, security, database and migrations together | `BookingControllerTest`, `ReservationRepositoryTest` |
| Concurrency | Competing requests with real transactions | `ConcurrentBookingTest` |
| Acceptance | The main workflow against a running server | `AcceptanceTest` |

**Coverage.** `./mvnw verify` fails below 80 percent line coverage. Only the start class is excluded, because it contains no rule.

## How the code was tested first, and how it was not

The patches in `team/patches` contain tests and code that were prepared together with AI assistance. **They are not evidence of test-driven development.** Our TDD evidence is the table below: each member owns one rule, written test first, and the Red and Green commits stay in the history because we merge without squashing.

| Member | Work item and rule | Red commit | Failure output (short) | Why it showed missing behavior | Green commit | Refactoring, or why none |
|---|---|---|---|---|---|---|
| Rafet | SRL-11, booking horizon | `82104e0` | `BookingHorizonTest.oneMinuteMoreIsRefused`: `Expecting code to raise a throwable.` | The code compiled and the application started, but a booking 14 days and one minute ahead was accepted because no rule limited the start | `f494bca` | None: the rule is one comparison in its own class, and merging it with another rule would mix two reasons to change |
| Tarık | SRL-12, late cancellation | `7fd0ab8` | `CancellationTest.onlyAnAdministratorCanCancelFromThirtyMinutesBeforeTheStart`: `Status expected:<409> but was:<200>` | The code compiled and the application started, but a student could cancel exactly 30 minutes before the start because `CancellationService` checked only who cancels, not how late it is | `96a672c` | None: the rule is one condition next to the authority check, and moving it to `Reservation` would make the entity know about roles |
| Mert | SRL-13, quarter-hour grid | `ed78501` | `QuarterHourGridTest.timesOffTheGridAreRefused`: `Expecting code to raise a throwable.` | The code compiled and the application started, but a booking from 10:10 to 11:00 was accepted because no rule checked the minutes | `6db80ee` | None: the rule is one small class, and one helper already checks both the start and the end |
| Sencer | SRL-14, no closing during use | `88822ee` | `ClosedRoomTest.aRoomCannotBeClosedWhileAReservationIsRunning`: `Expecting code to raise a throwable.` | The code compiled and the application started, but a room was closed in the middle of a reservation because `AdminService.closeRoom` never looked at the reservations | `fccd039` | `df073f2`: closing now depends on the time, so `AdminControllerTest` uses the fixed clock too and no longer depends on the day it runs. The rule itself is one condition and stays as it is |
| Ahmet | SRL-15, one place at a time | `d1a15ac` | `OnePlaceAtATimeTest.anOverlapInAnotherRoomIsRefused`: `Expecting code to raise a throwable.` | The code compiled and the application started, but a booking from 10:30 to 11:30 in Room B was accepted for a student who held 10:00 to 11:00 in Room A, because no rule looked at other rooms | `6a292cd` | None: the rule is one small class that reuses `TimeSlot.overlaps` and existing repository methods |

## Fault injection

Break one important rule on purpose in a separate copy, show which test notices, then restore it. Suggestion: remove `@Lock` in `RoomRepository` and run `ConcurrentBookingTest`.

| Date | By | Fault | Test that failed | Output | Passing again after restore |
|---|---|---|---|---|---|
| 2026-12-19 | Mert | Removed `@Lock` from `findForUpdate` in `RoomRepository` | `ConcurrentBookingTest.onlyOneOfManySimultaneousRequestsWins` | `Expected size: 1 but was: 10`: all 10 requests were booked | Yes, 1 test, 0 failures |
