Closes #15

## What changes

Three end-to-end scenarios over real HTTP, the NFR-01 measurement and the rollback procedure.

Requirements and acceptance criteria: `docs/srs/SRL-15-acceptance-and-performance.md`

## AI assistance

The patch was prepared with Claude. See `docs/ai-assistance.md`.

## What I checked myself

<!-- Author: replace this line with what you ran, read or tried, and anything you changed. -->

## Questions for Mert

- Find the `NFR-01 p95` line in the test output. What was your value?
- Read the known limit in the rollback guide. When would a rollback fail?
