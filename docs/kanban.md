# Kanban

**Why Kanban.** We are five people, the work items are small and similar, and we want to see waiting work quickly. Kanban allows three to five people in this course.

## Workflow

A work item is one GitHub issue that leads to one pull request. Work begins when it enters In Progress and ends when its pull request is merged. Our measures start later, when the pull request is opened, see [Flow measures](#flow-measures).

| Column | Limit | An item may enter when | It leaves when |
|---|---|---|---|
| Backlog | – | The issue exists with acceptance criteria | Its dependencies are merged |
| Todo | 5 | All dependencies are merged and it has an owner | The owner starts |
| In Progress | 3 | The owner has no other item here | The pull request is open and CI is green |
| Review | 3 | The pull request is complete and a reviewer is named | The reviewer approved |
| Testing | 2 | The pull request is approved and CI is green | Every acceptance criterion was checked and it is merged |
| Done | – | The Definition of Done is met | – |

**What Testing means.** The reviewer starts the app from the branch and goes through the acceptance criteria in the issue, ticking each one. If one fails, the item goes back to In Progress with a comment. Automated tests are not written here. They are written in In Progress, test first.

## Policies

1. **Pull, do not push.** Take work only when a column has room.
2. **Reviews first.** If In Progress is full, review something or help someone finish.
3. **Blocked work** stays in its column, gets the `blocked` label and a comment saying what it waits for. It still counts toward the limit.
4. **A limit is broken:** say so in the team chat, write it in the table below and agree on what to finish first.
5. **Reviews** are answered within one day.
6. **Weekly meeting,** 20 minutes: look at the oldest item first, then the measures, then choose one improvement.

Five people with a limit of three means two people review or pair at any time. That is intended.

## Definition of Done

- [ ] Acceptance criteria are met
- [ ] Relevant tests pass and CI is green
- [ ] Another member reviewed it with comments
- [ ] Documentation and requirement status are updated
- [ ] No open critical defect prevents the intended use
- [ ] The owner can explain the change without notes

## Flow measures

We measure with the pull requests, because their times are exact and everyone can check them.

- **Cycle time** begins when the pull request is opened and ends when it is merged, in minutes.
- **Work in progress** is the number of work items with an open pull request.
- **Age** is the time since the pull request was opened, for items that are not merged yet. Nothing is open now. The highest age an item reached is its cycle time.
- **Throughput** is the number of merged items per week.

**Limitation.** Work done before the pull request was opened is not included, so the real cycle times are longer, above all in week 1. In week 3 the pull request was opened before the test-first work, so that part is included.

Times are Turkish time.

| Item | Opened | Merged | Cycle time (minutes) |
|---|---|---|---|
| [SRL-01](https://github.com/protagonist9/room-reservation/pull/17) | 13 Dec 18:34 | 13 Dec 19:08 | 35 |
| [SRL-02](https://github.com/protagonist9/room-reservation/pull/18) | 13 Dec 18:44 | 13 Dec 23:45 | 301 |
| [SRL-03](https://github.com/protagonist9/room-reservation/pull/19) | 13 Dec 18:54 | 13 Dec 23:39 | 285 |
| [SRL-04](https://github.com/protagonist9/room-reservation/pull/20) | 13 Dec 19:01 | 13 Dec 19:14 | 13 |
| [SRL-05](https://github.com/protagonist9/room-reservation/pull/21) | 13 Dec 19:05 | 13 Dec 23:38 | 272 |
| [SRL-06](https://github.com/protagonist9/room-reservation/pull/22) | 19 Dec 18:48 | 19 Dec 19:14 | 26 |
| [SRL-07](https://github.com/protagonist9/room-reservation/pull/24) | 19 Dec 19:35 | 19 Dec 19:46 | 10 |
| [SRL-08](https://github.com/protagonist9/room-reservation/pull/25) | 19 Dec 19:49 | 19 Dec 20:11 | 22 |
| [SRL-09](https://github.com/protagonist9/room-reservation/pull/26) | 19 Dec 20:14 | 19 Dec 20:18 | 3 |
| [SRL-10](https://github.com/protagonist9/room-reservation/pull/23) | 19 Dec 19:25 | 19 Dec 19:30 | 5 |
| [SRL-11](https://github.com/protagonist9/room-reservation/pull/27) | 31 Dec 15:30 | 31 Dec 16:02 | 32 |
| [SRL-12](https://github.com/protagonist9/room-reservation/pull/30) | 31 Dec 16:37 | 31 Dec 16:44 | 7 |
| [SRL-13](https://github.com/protagonist9/room-reservation/pull/28) | 31 Dec 16:08 | 31 Dec 16:17 | 10 |
| [SRL-14](https://github.com/protagonist9/room-reservation/pull/31) | 31 Dec 16:48 | 31 Dec 17:06 | 18 |
| [SRL-15](https://github.com/protagonist9/room-reservation/pull/29) | 31 Dec 16:22 | 31 Dec 16:32 | 10 |

Weeks are calendar weeks counted from the first commit on 13 December 2026. The items of plan week 2 were merged on 19 December, the last day of project week 1.

| Week | Throughput | Average cycle time | Median | Highest age | Highest work in progress |
|---|---|---|---|---|---|
| 1 (13–19 Dec) | 10 | 97 min | 24 min | 301 min | 5 |
| 2 (20–26 Dec) | 0 | – | – | – | 0 |
| 3 (27 Dec–2 Jan) | 5 | 15 min | 10 min | 32 min | 1 |

## Limit breaches, bottlenecks and improvements

At least one bottleneck and two improvements with numbers from before and after are required.

| Date | What we saw | Action | Before | After |
|---|---|---|---|---|
| 13 Dec | **Limit breach and bottleneck.** SRL-01 to SRL-05 were opened within 31 minutes and all waited for review. Five open items broke the Review limit of three | From 19 December on, an item is merged before the next pull request is opened | 5 items open at once, 3.0 hours open on average (13 Dec) | 1 item open at once, 0.2 hours on average (19 and 31 Dec) |
| 31 Dec | The pipeline runs only on pull requests, so a failing test pushed before the pull request left no record | The pull request is opened before the test-first work starts | 0 recorded Red runs | 5 recorded Red runs, one per member |

The sample is small: five items before and ten after.
