The page where administrators decide requests, see reservations and close rooms.

**Owner:** Sencer  **Reviewer:** Tarık  **Week:** 3
**Branch:** `feature/SRL-14-admin-page`
**Depends on:** SRL-13 must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-14-administrator-page.md`

## Acceptance criteria

- [ ] Pending requests can be approved or rejected
- [ ] Reservations can be filtered by day and room
- [ ] A closed room refuses new bookings

## Part 2: your own TDD cycle

**No closing during use.** A room cannot be closed while a reservation is running in it.

Closing during a reservation is refused with `ROOM_IN_USE`. Closing exactly at its end is accepted.

This part has no patch. Write the failing test first. Steps: `team/guides/sencer.md`.

## Done when

The Definition of Done in `docs/kanban.md` is met.
