Three end-to-end scenarios over real HTTP, the NFR-01 measurement and the rollback procedure.

**Owner:** Ahmet  **Reviewer:** Mert  **Week:** 3
**Branch:** `feature/SRL-15-acceptance`
**Depends on:** All week 2 items must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-15-acceptance-and-performance.md`

## Acceptance criteria

- [ ] The main workflow passes against a running server
- [ ] 95 percent of availability answers arrive within 300 ms
- [ ] The rollback steps can be followed by someone else

## Part 2: your own TDD cycle

**One place at a time.** A student cannot hold two overlapping reservations in different rooms.

10:00-11:00 in Room A and 10:30-11:30 in Room B is refused with `ALREADY_BUSY`. 11:00-12:00 in Room B is accepted.

This part has no patch. Write the failing test first. Steps: `team/guides/ahmet.md`.

## Done when

The Definition of Done in `docs/kanban.md` is met.
