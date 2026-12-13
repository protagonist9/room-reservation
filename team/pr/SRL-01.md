Closes #1

## What changes

A `TimeSlot` value that refuses empty or reversed intervals and decides whether two bookings overlap.

Requirements and acceptance criteria: `docs/srs/SRL-01-time-slots.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Tarık

- What happens if `isBefore` becomes `!isAfter` in `overlaps`? Try it. Which test fails?
- Is there a case with one shared minute?
