Requirement change: a student may hold at most 3 active reservations.

**Owner:** Rafet  **Reviewer:** Sencer  **Week:** 3
**Branch:** `feature/SRL-11-quota`
**Depends on:** All week 2 items must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-11-student-quota.md`

## Acceptance criteria

- [ ] The fourth active reservation is refused with `QUOTA_REACHED`
- [ ] Cancelling gives the quota back
- [ ] Simultaneous requests cannot exceed the quota

## Part 2: your own TDD cycle

**Booking horizon.** A reservation can start at most 14 days from now.

Exactly 14 days ahead is accepted. One minute more is refused with `TOO_FAR_AHEAD`.

This part has no patch. Write the failing test first. Steps: `team/guides/rafet.md`.

## Done when

The Definition of Done in `docs/kanban.md` is met.
