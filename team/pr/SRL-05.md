Closes #5

## What changes

The `Reservation` entity, its allowed status changes and the overlap query.

Requirements and acceptance criteria: `docs/srs/SRL-05-reservation-lifecycle.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Rafet

- Can any code change the status without going through `cancel`?
- Does the query agree with the rule in SRL-01 for adjacent bookings?
