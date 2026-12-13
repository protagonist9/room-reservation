Requirement change: laboratory bookings wait for an administrator's decision.

**Owner:** Mert  **Reviewer:** Rafet  **Week:** 3
**Branch:** `feature/SRL-13-lab-approval`
**Depends on:** All week 2 items must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-13-laboratory-approval.md`

## Acceptance criteria

- [ ] A laboratory booking is pending and holds its slot
- [ ] Approval confirms, rejection frees the slot
- [ ] A decision is final
- [ ] Study rooms are still confirmed at once

## Part 2: your own TDD cycle

**Quarter-hour grid.** Reservations start and end at :00, :15, :30 or :45.

10:15 is accepted. 10:10 is refused with `NOT_ON_GRID`, for the start and for the end.

This part has no patch. Write the failing test first. Steps: `team/guides/mert.md`.

## Done when

The Definition of Done in `docs/kanban.md` is met.
