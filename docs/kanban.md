# Kanban

**Why Kanban.** We are five people, the work items are small and similar, and we want to see waiting work quickly. Kanban allows three to five people in this course.

## Workflow

A work item is one GitHub issue that leads to one pull request. Work begins when it enters In Progress and ends when its pull request is merged.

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

**Cycle time** runs from entering In Progress to the merge, in days. **Age** is the time since entering In Progress for unfinished items. **Throughput** is merged items per week. The board shows when an item moved, so copy the dates from there.

| Item | In Progress | Review | Testing | Merged | Cycle time |
|---|---|---|---|---|---|
| | | | | | |

| Week | Throughput | Average cycle time | Highest number in progress | Oldest item |
|---|---|---|---|---|
| | | | | |

## Limit breaches, bottlenecks and improvements

At least one bottleneck and two improvements with numbers from before and after are required.

| Date | What we saw | Action | Before | After |
|---|---|---|---|---|
| | | | | |
