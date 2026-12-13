Closes #3

## What changes

The booking policy: opening hours, at most 3 hours, not in the past.

Requirements and acceptance criteria: `docs/srs/SRL-03-opening-hours-and-duration.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Sencer

- Compare the decision table with `BookingPolicy.check`. Is the order the same?
- Which test covers a booking that runs past midnight?
