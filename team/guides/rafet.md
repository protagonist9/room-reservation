# Guide for Rafet

You own three pull requests and review three. Do the one-time setup in [team/README.md](../README.md) first.

| Week | Your pull request | You review |
|---|---|---|
| 1 | SRL-01 Time slots and overlap rule | SRL-05 by Ahmet |
| 2 | SRL-06 Reserve a room, safe under simultaneous requests | SRL-09 by Sencer |
| 3 | SRL-11 Student booking quota (CR-001) | SRL-13 by Mert |

## Week 1: SRL-01 Time slots and overlap rule

A `TimeSlot` value that refuses empty or reversed intervals and decides whether two bookings overlap.

### 1. Start

Move issue #1 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-01-time-slots
git apply --3way team/patches/SRL-01.patch
```

### 2. Understand and test

Read `docs/srs/SRL-01-time-slots.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Why is the interval half-open, and which two tests prove it?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-01 Time slots and overlap rule" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-01-time-slots
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-01 Time slots and overlap rule" --body-file team/pr/SRL-01.md --assignee "@me" --reviewer protagonist9
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Tarık** (`protagonist9`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Tarık starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-05 by Ahmet

Get it with `git fetch` and `git switch feature/SRL-05-lifecycle`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Can any code change the status without going through `cancel`?
- Does the query agree with the rule in SRL-01 for adjacent bookings?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #5 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 2: SRL-06 Reserve a room, safe under simultaneous requests

`POST /api/reservations`, conflict handling, and a room lock so that only one of several competing requests wins.

**Before you start:** all five week 1 pull requests are merged.

### 1. Start

Move issue #6 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-06-booking
git apply --3way team/patches/SRL-06.patch
```

### 2. Understand and test

Read `docs/srs/SRL-06-booking.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Draw the two-student scenario. Where does the second request wait?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-06 Reserve a room, safe under simultaneous requests" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-06-booking
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-06 Reserve a room, safe under simultaneous requests" --body-file team/pr/SRL-06.md --assignee "@me" --reviewer mertyuks3l
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Mert** (`mertyuks3l`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Mert starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-09 by Sencer

Get it with `git fetch` and `git switch feature/SRL-09-admin-api`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Is a booking at 00:00 the next day excluded? Which test shows it?
- What happens to existing bookings when a room closes? Do you agree?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #9 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 3: SRL-11 Student booking quota (CR-001)

Requirement change: a student may hold at most 3 active reservations.

**Before you start:** all five week 2 pull requests are merged.

### 1. Start

Move issue #11 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-11-quota
git apply --3way team/patches/SRL-11.patch
```

### 2. Understand and test

Read `docs/srs/SRL-11-student-quota.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Show the path from CR-001 to requirement, code and test.*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-11 Student booking quota (CR-001)" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-11-quota
```

### 4. Your own TDD cycle

**Booking horizon.** A reservation can start at most 14 days from now. Exactly 14 days ahead is accepted. One minute more is refused with `TOO_FAR_AHEAD`.

Where: Write a new class in `booking` that implements `BookingRule`. Use `StudentQuotaRule` as the example.

There is no patch for this part. Nobody has written it yet, so your test really does fail first. This is the TDD example you explain in your individual defense.

1. **Red.** Write only the test. If the code does not compile yet, add an empty class or method. Run `.\mvnw.cmd test` and check that the test fails because the rule is missing.

```powershell
git add -A
git commit -m "SRL-11 Red: booking horizon"
git push
```

2. Save the failure text in `docs/testing.md`. The pipeline fails too, which is expected on a branch.
3. **Green.** Write the smallest code that passes, then run `.\mvnw.cmd verify`.

```powershell
git add -A
git commit -m "SRL-11 Green: booking horizon"
git push
```

4. **Refactor** if something can be simpler, and commit it as `SRL-11 Refactor: ...`. If not, write one sentence saying why.
5. Add the requirement to `docs/srs/SRL-11-student-quota.md` and fill in your row in `docs/testing.md`.

### 5. Open the pull request

```powershell
gh pr create --title "SRL-11 Student booking quota (CR-001)" --body-file team/pr/SRL-11.md --assignee "@me" --reviewer sencer-dede
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Sencer** (`sencer-dede`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Sencer starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-13 by Mert

Get it with `git fetch` and `git switch feature/SRL-13-lab-approval`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Which existing test was replaced, and is the reason written down?
- Why is migration `V5` safe for existing rows?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #13 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.
