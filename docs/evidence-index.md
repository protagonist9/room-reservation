# Evidence index

Empty cells are work still to do. Fill them only with things that happened.

| Evidence | Where |
|---|---|
| Repository and work items | [Repository](https://github.com/protagonist9/room-reservation), [issues](https://github.com/protagonist9/room-reservation/issues?q=is%3Aissue) |
| Jira board and work items | [Board](https://rafettaskindev.atlassian.net/jira/software/projects/RES/boards/2), by invitation. [Jira export](jira/work-items.csv) |
| Requirements and diagrams | [docs/srs](srs/README.md) |
| Requirement changes | [change-log.md](change-log.md) |
| Client feedback and acceptance | [Meeting of 1 January 2027](meetings/2027-01-01-client-meeting.md) |
| TDD and fault injection | [testing.md](testing.md) |
| Flow measures and improvements | [kanban.md](kanban.md) |
| Proposal and progress report | [project-proposal.md](reports/project-proposal.md), [progress-report-weeks-1-3.md](reports/progress-report-weeks-1-3.md) |
| Deployment, release and rollback | [deployment.md](operations/deployment.md), [release-and-rollback.md](operations/release-and-rollback.md) |
| User guide | [user-guide.md](user-guide.md) |
| Third-party licences | [licences.md](licences.md) |
| CI history, including one failed run and its correction | [All runs](https://github.com/protagonist9/room-reservation/actions). Planned failure: [Red run for the booking horizon](https://github.com/protagonist9/room-reservation/actions/runs/52965396169), corrected in the [Green run](https://github.com/protagonist9/room-reservation/actions/runs/52965784696). The other four Red runs are in [testing.md](testing.md). There has been no unplanned failure |
| Final release tag and commit | [v1.0.0](https://github.com/protagonist9/room-reservation/releases/tag/v1.0.0), commit `ef7e64d` |

## Client and review meetings

| Date | Participants and roles | Findings | Decisions |
|---|---|---|---|
| [2027-01-01](meetings/2027-01-01-client-meeting.md) | Ahmet Pehlivanlar (client, role-player), Rafet (team) | Booking rules are right for study rooms. Closing a room gives no warning about existing reservations, rejections carry no reason, no-shows and expiry of requests are missing | Quota, laboratory approval, 14 days, quarter hours and one place at a time accepted. The 30-minute limit accepted with an addition, closing during use needs an emergency option. Product accepted with changes. Nine requests logged as CR-004 to CR-012, all deferred by the team |

## Independent setup attempt

Someone who did not write SRL-10 follows `docs/operations/deployment.md`.

| Date | By | Result | What we improved |
|---|---|---|---|
| 2027-01-01 | Rafet | Started `main` after v1.0.0 with the steps under "Run without Docker" and used the app. No problems. The team also reports that it runs on other members' computers | Nothing had to be changed |

## Defects

At least three. Label exercises as exercises.

| ID | Symptom | Found by | Requirement | Cause and type | Severity | Correction | Regression test |
|---|---|---|---|---|---|---|---|
| D-1 | After a refused request, the student page kept showing the free times of the previous room or day | Tarık, before the merge of SRL-12 | UR-01 | The error of the request was not handled. Logic | Medium | The list is cleared first and the server's message is shown (`49d295e`) | None automated, the pages are checked by hand |
| D-2 | After a failed filter request or a cleared date, the administrator page kept the old rows | Sencer, before the merge of SRL-14 | UR-04 | Same cause as D-1. Logic | Medium | Same correction (`fe0d4f7`) | None automated, the pages are checked by hand |
| D-3 | The rollback guide took the backup only during the rollback, so it already contained the data the older release cannot read | Ahmet, before the merge of SRL-15 | NFR-05 | Wrong order of steps. Operation | High | The backup is now taken before every upgrade (`91ae484`) | Commands tried on PostgreSQL. A restore was not part of the rehearsal |
| D-4 | After a rollback to v0.2.0, a pending laboratory request makes the student's reservation list fail with HTTP 500 | Analysis in SRL-15, reproduced with both releases on 1 January | NFR-05, SR-14 | The older release does not know the status Pending. Compatibility | High | Not corrected in code. The guide says to cancel pending requests first | Rollback rehearsal of 1 January |
| D-5 | `AdminControllerTest` used the real clock, so with SR-20 it could fail on certain days in March 2027 | Sencer, during SRL-14 | SR-20 | Test depends on the current time. Test design | Low | The test uses the fixed clock (`df073f2`) | `AdminControllerTest` |
| D-6 | Today's free time starts at the current minute, for example 18:28, although a reservation can only start on a quarter hour | Client, meeting of 1 January | SR-11, SR-17 | The quarter-hour rule was added later and the free time calculation was not adapted. Integration | Low | Deferred. A booking at such a time is refused with a clear message, so no wrong reservation is stored | None, known limitation |
| E-1 | **Exercise.** Without the room lock, 10 simultaneous requests were booked instead of 1 | Mert, fault injection on 19 December | SR-09, NFR-02 | Lock removed on purpose. Concurrency | – | Lock restored | `ConcurrentBookingTest` |

**What we changed because of them.** Tests for rules that depend on time use the fixed clock (D-5). Every upgrade starts with a backup (D-3). D-1 and D-2 had the same cause on two pages and were found by hand, so page errors are the weakest part of our automated checks.

## Contributions

Taken from the pull requests, commits and reviews on GitHub. Each member checks their own row and can explain it. How the prepared patches were used is described in [testing.md](testing.md).

| Member | Requirements | Implementation | Tests | Reviews | One change I can defend |
|---|---|---|---|---|---|
| Rafet | Overlap rule, booking, quota (SRL-01, SRL-06, SRL-11), booking horizon SR-16. Client meeting of 1 January | [#17](https://github.com/protagonist9/room-reservation/pull/17), [#22](https://github.com/protagonist9/room-reservation/pull/22), [#27](https://github.com/protagonist9/room-reservation/pull/27): time slots, booking with the room lock, quota | TDD cycle for SR-16, tests of SRL-01, SRL-06 and SRL-11 | Approved [#19](https://github.com/protagonist9/room-reservation/pull/19), [#21](https://github.com/protagonist9/room-reservation/pull/21), [#23](https://github.com/protagonist9/room-reservation/pull/23), [#24](https://github.com/protagonist9/room-reservation/pull/24), [#25](https://github.com/protagonist9/room-reservation/pull/25), [#26](https://github.com/protagonist9/room-reservation/pull/26), [#28](https://github.com/protagonist9/room-reservation/pull/28), [#29](https://github.com/protagonist9/room-reservation/pull/29), [#30](https://github.com/protagonist9/room-reservation/pull/30), [#31](https://github.com/protagonist9/room-reservation/pull/31), [#32](https://github.com/protagonist9/room-reservation/pull/32), [#33](https://github.com/protagonist9/room-reservation/pull/33) | Booking at most 14 days ahead: `82104e0` failed, `f494bca` passed |
| Tarık | Room catalogue, cancellation, student page (SRL-02, SRL-07, SRL-12), late cancellation SR-19 | [#18](https://github.com/protagonist9/room-reservation/pull/18), [#24](https://github.com/protagonist9/room-reservation/pull/24), [#30](https://github.com/protagonist9/room-reservation/pull/30): rooms, cancellation, student page. Project setup, pipeline and board workflow ([#16](https://github.com/protagonist9/room-reservation/pull/16)) | TDD cycle for SR-19, one old test replaced, tests of SRL-02, SRL-07 and SRL-12 | Approved [#17](https://github.com/protagonist9/room-reservation/pull/17) | No late cancellation by students: `7fd0ab8` failed, `96a672c` passed |
| Mert | Opening hours, availability, laboratory approval (SRL-03, SRL-08, SRL-13), quarter-hour grid SR-17 | [#19](https://github.com/protagonist9/room-reservation/pull/19), [#25](https://github.com/protagonist9/room-reservation/pull/25), [#28](https://github.com/protagonist9/room-reservation/pull/28): booking policy, free times, approval | TDD cycle for SR-17, fault injection on the booking lock, tests of SRL-03, SRL-08 and SRL-13 | Approved [#16](https://github.com/protagonist9/room-reservation/pull/16), [#22](https://github.com/protagonist9/room-reservation/pull/22), [#27](https://github.com/protagonist9/room-reservation/pull/27), [#29](https://github.com/protagonist9/room-reservation/pull/29) | Quarter-hour grid: `ed78501` failed, `6db80ee` passed |
| Sencer | Roles, administrator view and page (SRL-04, SRL-09, SRL-14), no closing during use SR-20 | [#20](https://github.com/protagonist9/room-reservation/pull/20), [#26](https://github.com/protagonist9/room-reservation/pull/26), [#31](https://github.com/protagonist9/room-reservation/pull/31): accounts, administrator view, administrator page | TDD cycle for SR-20, clock fixed in `AdminControllerTest` (D-5), tests of SRL-04, SRL-09 and SRL-14 | Approved [#18](https://github.com/protagonist9/room-reservation/pull/18) | No closing during use: `88822ee` failed, `fccd039` passed |
| Ahmet | Reservation lifecycle, delivery, performance (SRL-05, SRL-10, SRL-15), one place at a time SR-18 | [#21](https://github.com/protagonist9/room-reservation/pull/21), [#23](https://github.com/protagonist9/room-reservation/pull/23), [#29](https://github.com/protagonist9/room-reservation/pull/29): lifecycle, container, release pipeline, rollback guide. Releases v0.2.0 and v1.0.0 with the rollback rehearsal ([#33](https://github.com/protagonist9/room-reservation/pull/33)) | TDD cycle for SR-18, acceptance and performance tests, tests of SRL-05 | Approved [#20](https://github.com/protagonist9/room-reservation/pull/20) | One place at a time: `d1a15ac` failed, `6a292cd` passed |
