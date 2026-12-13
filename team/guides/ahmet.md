# Guide for Ahmet

You own three pull requests and review three. Do the one-time setup in [team/README.md](../README.md) first.

| Week | Your pull request | You review |
|---|---|---|
| 1 | SRL-05 Reservation lifecycle | SRL-04 by Sencer |
| 2 | SRL-10 Container, test deployment and release pipeline | SRL-08 by Mert |
| 3 | SRL-15 Acceptance tests, performance check and rollback guide | SRL-12 by Tarık |

## Week 1: SRL-05 Reservation lifecycle

The `Reservation` entity, its allowed status changes and the overlap query.

### 1. Start

Move issue #5 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-05-lifecycle
git apply --3way team/patches/SRL-05.patch
```

### 2. Understand and test

Read `docs/srs/SRL-05-reservation-lifecycle.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Why are cancelled reservations kept, and what does the `version` column protect against?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-05 Reservation lifecycle" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-05-lifecycle
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-05 Reservation lifecycle" --body-file team/pr/SRL-05.md --assignee "@me" --reviewer rft0
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Rafet** (`rft0`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Rafet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-04 by Sencer

Get it with `git fetch` and `git switch feature/SRL-04-accounts`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Which paths are public, and should they be?
- Does the permission table match `SecurityConfig`?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #4 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 2: SRL-10 Container, test deployment and release pipeline

Dockerfile, Compose with PostgreSQL, a smoke test, and pipeline steps that deploy and release.

**Before you start:** all five week 1 pull requests are merged.

### 1. Start

Move issue #10 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-10-delivery
git apply --3way team/patches/SRL-10.patch
```

### 2. Understand and test

Read `docs/operations/deployment.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *How do you find the exact commit behind a running container?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-10 Container, test deployment and release pipeline" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-10-delivery
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-10 Container, test deployment and release pipeline" --body-file team/pr/SRL-10.md --assignee "@me" --reviewer protagonist9
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Tarık** (`protagonist9`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Tarık starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-08 by Mert

Get it with `git fetch` and `git switch feature/SRL-08-availability`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- What does `FreeSlots` do when bookings arrive unsorted?
- Does the answer reveal who reserved the room?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #8 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 3: SRL-15 Acceptance tests, performance check and rollback guide

Three end-to-end scenarios over real HTTP, the NFR-01 measurement and the rollback procedure.

**Before you start:** all five week 2 pull requests are merged.

### 1. Start

Move issue #15 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-15-acceptance
git apply --3way team/patches/SRL-15.patch
```

### 2. Understand and test

Read `docs/srs/SRL-15-acceptance-and-performance.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *What do the acceptance tests check that the other tests do not?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-15 Acceptance tests, performance check and rollback guide" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-15-acceptance
```

### 4. Your own TDD cycle

**One place at a time.** A student cannot hold two overlapping reservations in different rooms. 10:00-11:00 in Room A and 10:30-11:30 in Room B is refused with `ALREADY_BUSY`. 11:00-12:00 in Room B is accepted.

Where: Write a new class in `booking` that implements `BookingRule`. `TimeSlot.overlaps` does the comparison.

There is no patch for this part. Nobody has written it yet, so your test really does fail first. This is the TDD example you explain in your individual defense.

1. **Red.** Write only the test. If the code does not compile yet, add an empty class or method. Run `.\mvnw.cmd test` and check that the test fails because the rule is missing.

```powershell
git add -A
git commit -m "SRL-15 Red: one place at a time"
git push
```

2. Save the failure text in `docs/testing.md`. The pipeline fails too, which is expected on a branch.
3. **Green.** Write the smallest code that passes, then run `.\mvnw.cmd verify`.

```powershell
git add -A
git commit -m "SRL-15 Green: one place at a time"
git push
```

4. **Refactor** if something can be simpler, and commit it as `SRL-15 Refactor: ...`. If not, write one sentence saying why.
5. Add the requirement to `docs/srs/SRL-15-acceptance-and-performance.md` and fill in your row in `docs/testing.md`.

### 5. Open the pull request

```powershell
gh pr create --title "SRL-15 Acceptance tests, performance check and rollback guide" --body-file team/pr/SRL-15.md --assignee "@me" --reviewer mertyuks3l
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Mert** (`mertyuks3l`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Mert starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-12 by Tarık

Get it with `git fetch` and `git switch feature/SRL-12-student-page`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Run the app and try an overlap, a 4-hour booking and a cancellation.
- Why does `row()` in `api.js` add text instead of HTML?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #12 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.
