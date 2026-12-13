Closes #2

## What changes

Room table with synthetic rooms, and `GET /api/rooms` with a category filter.

Requirements and acceptance criteria: `docs/srs/SRL-02-room-catalogue.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Mert

- Do the columns in `V1__rooms.sql` match the `Room` class?
- Why does the API return `RoomView` and not `Room`?
