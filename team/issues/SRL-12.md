The page where students see free time, reserve and cancel.

**Owner:** Tarık  **Reviewer:** Ahmet  **Week:** 3
**Branch:** `feature/SRL-12-student-page`
**Depends on:** All week 2 items must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-12-student-page.md`

## Acceptance criteria

- [ ] A student can reserve and cancel without API tools
- [ ] Refusals show the server's message
- [ ] Visitors are sent to the sign-in page

## Part 2: your own TDD cycle

**Late cancellation.** From 30 minutes before the start, only an administrator can cancel.

A student can cancel 31 minutes before the start, but not 30 minutes before (`TOO_LATE_TO_CANCEL`). An administrator still can.

This part has no patch. Write the failing test first. Steps: `team/guides/tarik.md`.

## Done when

The Definition of Done in `docs/kanban.md` is met.
