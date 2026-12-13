Closes #6

## What changes

`POST /api/reservations`, conflict handling, and a room lock so that only one of several competing requests wins.

Requirements and acceptance criteria: `docs/srs/SRL-06-booking.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Mert

- Delete the `@Lock` line in `RoomRepository` and run `ConcurrentBookingTest`. What happens? Restore it afterwards.
- Can a user book in someone else's name by adding `username` to the request?
