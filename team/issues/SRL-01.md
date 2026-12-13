A `TimeSlot` value that refuses empty or reversed intervals and decides whether two bookings overlap.

**Owner:** Rafet  **Reviewer:** Tarık  **Week:** 1
**Branch:** `feature/SRL-01-time-slots`
**Depends on:** None.
**Requirements:** added by this item in `docs/srs/SRL-01-time-slots.md`

## Acceptance criteria

- [ ] 10:30-11:30 overlaps 10:00-11:00
- [ ] 11:00-12:00 does not overlap 10:00-11:00
- [ ] An end at or before the start is refused with `INVALID_INTERVAL`

## Done when

The Definition of Done in `docs/kanban.md` is met.
