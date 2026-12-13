`POST /api/reservations`, conflict handling, and a room lock so that only one of several competing requests wins.

**Owner:** Rafet  **Reviewer:** Mert  **Week:** 2
**Branch:** `feature/SRL-06-booking`
**Depends on:** All week 1 items must be merged first.
**Requirements:** added by this item in `docs/srs/SRL-06-booking.md`

## Acceptance criteria

- [ ] An overlapping request is refused and the first booking is unchanged
- [ ] Adjacent bookings are accepted
- [ ] Of 20 simultaneous requests exactly one succeeds

## Done when

The Definition of Done in `docs/kanban.md` is met.
