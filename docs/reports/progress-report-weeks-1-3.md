# Integrated progress report, weeks 1–3

**Study Room and Laboratory Reservation** · Team: Rafet, Tarık, Mert, Sencer, Ahmet · Method: Kanban
Status on 1 January 2027, revision `b64598c` of `main`. Weeks 1 to 3 in the tables are the weeks of our work plan. By the calendar, counted from the first commit on 13 December 2026, the items of plan week 2 were merged on the last day of project week 1.

## Summary

The planned product is complete: all 15 work items are merged. Students can see free time, reserve and cancel. Administrators can see all reservations, decide laboratory requests and close rooms. All 104 automated tests pass, and the latest pipeline run on `main` is green.

The product is ahead of the six-week schedule. Evidence that needs people outside the team is behind: no client meeting, no usability session and no decision on the requirement changes is recorded. There is also no release yet. Weeks 4 to 6 are for closing these gaps.

## What was done

| Plan week | Merged | Items | Tests on `main` |
|---|---|---|---|
| 1 | 13 December | SRL-01 time slots, SRL-02 rooms, SRL-03 opening hours, SRL-04 accounts, SRL-05 lifecycle | 37 |
| 2 | 19 December | SRL-06 booking, SRL-07 cancellation, SRL-08 availability, SRL-09 administrator view, SRL-10 delivery | 67 |
| 3 | 31 December | SRL-11 quota, SRL-12 student page, SRL-13 laboratory approval, SRL-14 administrator page, SRL-15 acceptance tests | 104 |

**Week 1** set up the repository, board, pipeline and first requirements, and built the basic rules. **Week 2** joined them into a usable workflow and added the first test deployment: since SRL-10 the pipeline starts the application with PostgreSQL in containers and runs a smoke test. **Week 3** added the web pages, two requirement changes, acceptance tests and the first test-first cycles.

## Feasibility

| Aspect | At the start | Now |
|---|---|---|
| Technology | Expected to fit | Confirmed. The same migrations run on H2 and PostgreSQL |
| Infrastructure | GitHub and Docker | Confirmed by the pipeline. Not yet confirmed on a second person's computer |
| Time | Six weeks | Confirmed for the product, which needed three |
| People outside the team | Client role-player, five participants | **Open.** This is now the main risk |

## Requirements

The [SRS](../srs/README.md) holds 6 user requirements, 20 system requirements and 5 non-functional requirements, plus 2 organizational ones. Each has a source, priority and verification method.

**Conflicts found.** Students want to cancel at any time, while the administrator wants rooms back early. Closing a room could cancel its reservations or keep them. We chose a baseline for both and marked them to settle with the client.

**Changes**

| Change | Effect on implemented rules | Decision |
|---|---|---|
| CR-001, student quota (SR-13) | New rule, no earlier test changed | Open |
| CR-002, laboratory approval (SR-14) | Laboratories were confirmed at once, now they wait. One test replaced, one migration added | Open |
| Late cancellation (SR-19) | Students could cancel until the start, now until 30 minutes before. One test replaced | Not in the change log yet |

**Deviation.** Our own policy says that a change is implemented only after the client or the instructor decides. These changes were merged without that decision. If one is refused, it has to be removed.

**Still to do.** Requirements have no version yet, their status still says Proposed, and the overview does not list SR-16 to SR-20. No client interview or independent requirements review is recorded.

## Design

The application is one deployable unit with packages by feature. Diagrams and decisions are in the SRS.

| Decision | Reason | Trade-off |
|---|---|---|
| Lock the room row while booking | Works on H2 and PostgreSQL, also covers rules that count | Bookings of one room wait for each other |
| Rules only on the server | One place to test, pages cannot bypass a rule | A user sees a broken rule only after sending |
| Extra booking rules as separate classes | Four rules were added in week 3 without changing the booking service for them | The order of the rules is not fixed |

**How the design changed.** The state diagram gained Pending and Rejected with CR-002. The cancellation decision table was replaced when late cancellation was added.

## Testing

| Measure | Result |
|---|---|
| Automated tests | 104, no failures |
| Line coverage | 98.6 percent, all code except the start class |
| Levels | Unit, integration, concurrency, acceptance over HTTP |

**Test-first cycles.** There are five, one for each member's rule. Each has a Red commit that failed in the pipeline and a Green commit that passed.

| Rule | Owner | Red | Green | Failed run |
|---|---|---|---|---|
| Booking horizon | Rafet | `82104e0` | `f494bca` | [52965396169](https://github.com/protagonist9/room-reservation/actions/runs/52965396169) |
| Quarter-hour grid | Mert | `ed78501` | `6db80ee` | [52970466552](https://github.com/protagonist9/room-reservation/actions/runs/52970466552) |
| One place at a time | Ahmet | `d1a15ac` | `6a292cd` | [52972467349](https://github.com/protagonist9/room-reservation/actions/runs/52972467349) |
| Late cancellation | Tarık | `7fd0ab8` | `96a672c` | [52974662096](https://github.com/protagonist9/room-reservation/actions/runs/52974662096) |
| No closing during use | Sencer | `88822ee` | `fccd039` | [52976127943](https://github.com/protagonist9/room-reservation/actions/runs/52976127943) |

**Limitation.** The other features came from prepared patches that contain code and tests together. They are tested, but they are not evidence of test-first work. Details are in [testing.md](../testing.md).

**Fault injection.** On 19 December the room lock was removed on purpose. `ConcurrentBookingTest` noticed it: 10 reservations were stored instead of 1. With the lock restored the test passed again.

## Measurable checks

| ID | Target | Result |
|---|---|---|
| NFR-01 | 95 percent of availability answers within 300 ms | Met: 39 ms on the pipeline, in the SRL-15 pull request |
| NFR-02 | 20 simultaneous requests, exactly 1 reservation | Met |
| NFR-03 | At least 80 percent line coverage | Met: 98.6 percent |
| NFR-04 | 4 of 5 new users succeed within 3 minutes | Not measured |
| NFR-05 | Rollback within 5 minutes | Not measured, needs two releases |

## Continuous integration

The pipeline ran 58 times until 31 December: 53 runs passed and 5 failed. All 19 runs on `main` passed. The five failures are the planned Red commits above, so they are exercises and not accidents. No unplanned pipeline failure has happened so far.

A failed test stops the packaging and deployment steps. `main` accepts a change only with a passing build and one approval.

## Process

Times run from opening a pull request to merging it. Board times are not included yet.

| Plan week | Merged items | Average open time | Most pull requests open at once |
|---|---|---|---|
| 1 | 5 | 3.0 hours | 6 |
| 2 | 5 | 0.2 hours | 1 |
| 3 | 5 | 0.3 hours | 1 |

**Bottleneck.** In week 1 all five items were opened within about half an hour and waited for review together. With one handbook change, six pull requests were open, twice our review limit of three.

**Improvement 1.** From week 2 on, each item was merged before the next pull request was opened. The average open time fell from 3.0 to 0.2 hours. The items of weeks 1 and 2 are similar in size, but the sample is small.

**Improvement 2.** From week 3 on, pull requests were opened before the test-first work started. The pipeline therefore records the failing test. Recorded Red runs: none before, five after.

**Weak point.** Reviews are uneven. Only 7 of the 15 items were approved by the planned reviewer, one member approved 10 of them, and most comments are one short sentence. The next reviews have to name what was checked.

## Risks

| Risk | Now | Action |
|---|---|---|
| Nobody plays the client | **High.** It has happened | Name a person and hold the interview first |
| A requirement change is refused | Medium | Ask for a decision on all three together |
| Members cannot explain their code | High | Each member prepares one change for the defense |
| The setup works only on one computer | Medium | A member other than Ahmet follows the guide |
| Two bookings for one slot | Low | Covered by the lock, a test and the fault injection |

## Remaining work

| Week | Work |
|---|---|
| 4 | Client interview and requirements review, decision on the changes, first release, requirement versions and statuses |
| 5 | Timed rollback rehearsal, independent setup attempt, usability session with five people, defect log with at least three entries |
| 6 | Client acceptance, contribution records, licence list, final report, demonstration and individual defense |

No new features are planned. Time that is left goes into corrections from the client and the usability session.
