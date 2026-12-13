# Guide for Mert

You own three pull requests and review three. Do the one-time setup in [team/README.md](../README.md) first.

| Week | Your pull request | You review |
|---|---|---|
| 1 | SRL-03 Opening hours and maximum duration | SRL-02 by Tarık |
| 2 | SRL-08 Availability | SRL-06 by Rafet |
| 3 | SRL-13 Laboratory approval (CR-002) | SRL-15 by Ahmet |

## Week 1: SRL-03 Opening hours and maximum duration

The booking policy: opening hours, at most 3 hours, not in the past.

### 1. Start

Move issue #3 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-03-opening-hours
git apply --3way team/patches/SRL-03.patch
```

### 2. Understand and test

Read `docs/srs/SRL-03-opening-hours-and-duration.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Why does the policy take a `Clock` instead of calling `LocalDateTime.now()`?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-03 Opening hours and maximum duration" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-03-opening-hours
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-03 Opening hours and maximum duration" --body-file team/pr/SRL-03.md --assignee "@me" --reviewer sencer-dede
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Sencer** (`sencer-dede`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Sencer starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-02 by Tarık

Get it with `git fetch` and `git switch feature/SRL-02-room-catalogue`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Do the columns in `V1__rooms.sql` match the `Room` class?
- Why does the API return `RoomView` and not `Room`?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #2 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 2: SRL-08 Availability

Free periods of a room on a chosen day.

**Before you start:** all five week 1 pull requests are merged.

### 1. Start

Move issue #8 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-08-availability
git apply --3way team/patches/SRL-08.patch
```

### 2. Understand and test

Read `docs/srs/SRL-08-availability.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Explain how the cursor moves through the day in `FreeSlots.between`.*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-08 Availability" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-08-availability
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-08 Availability" --body-file team/pr/SRL-08.md --assignee "@me" --reviewer akoalp
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Ahmet** (`akoalp`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Ahmet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-06 by Rafet

Get it with `git fetch` and `git switch feature/SRL-06-booking`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Delete the `@Lock` line in `RoomRepository` and run `ConcurrentBookingTest`. What happens? Restore it afterwards.
- Can a user book in someone else's name by adding `username` to the request?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #6 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 3: SRL-13 Laboratory approval (CR-002)

Requirement change: laboratory bookings wait for an administrator's decision.

**Before you start:** all five week 2 pull requests are merged.

### 1. Start

Move issue #13 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-13-lab-approval
git apply --3way team/patches/SRL-13.patch
```

### 2. Understand and test

Read `docs/srs/SRL-13-laboratory-approval.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Show the old rule, the new rule, and the test that changed.*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-13 Laboratory approval (CR-002)" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-13-lab-approval
```

### 4. Your own TDD cycle

**Quarter-hour grid.** Reservations start and end at :00, :15, :30 or :45. 10:15 is accepted. 10:10 is refused with `NOT_ON_GRID`, for the start and for the end.

Where: Write a new class in `booking` that implements `BookingRule`. You do not need the room or the user.

There is no patch for this part. Nobody has written it yet, so your test really does fail first. This is the TDD example you explain in your individual defense.

1. **Red.** Write only the test. If the code does not compile yet, add an empty class or method. Run `.\mvnw.cmd test` and check that the test fails because the rule is missing.

```powershell
git add -A
git commit -m "SRL-13 Red: quarter-hour grid"
git push
```

2. Save the failure text in `docs/testing.md`. The pipeline fails too, which is expected on a branch.
3. **Green.** Write the smallest code that passes, then run `.\mvnw.cmd verify`.

```powershell
git add -A
git commit -m "SRL-13 Green: quarter-hour grid"
git push
```

4. **Refactor** if something can be simpler, and commit it as `SRL-13 Refactor: ...`. If not, write one sentence saying why.
5. Add the requirement to `docs/srs/SRL-13-laboratory-approval.md` and fill in your row in `docs/testing.md`.

### 5. Open the pull request

```powershell
gh pr create --title "SRL-13 Laboratory approval (CR-002)" --body-file team/pr/SRL-13.md --assignee "@me" --reviewer rft0
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Rafet** (`rft0`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Rafet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-15 by Ahmet

Get it with `git fetch` and `git switch feature/SRL-15-acceptance`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Find the `NFR-01 p95` line in the test output. What was your value?
- Read the known limit in the rollback guide. When would a rollback fail?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #15 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.
