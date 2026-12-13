# Guide for Tarık

You own three pull requests and review three. Do the one-time setup in [team/README.md](../README.md) first.

| Week | Your pull request | You review |
|---|---|---|
| 1 | SRL-02 Room catalogue | SRL-01 by Rafet |
| 2 | SRL-07 My reservations and cancellation | SRL-10 by Ahmet |
| 3 | SRL-12 Student web page | SRL-14 by Sencer |

## Week 1: SRL-02 Room catalogue

Room table with synthetic rooms, and `GET /api/rooms` with a category filter.

### 1. Start

Move issue #2 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-02-room-catalogue
git apply --3way team/patches/SRL-02.patch
```

### 2. Understand and test

Read `docs/srs/SRL-02-room-catalogue.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *What does Flyway do at startup, and what does `ddl-auto=validate` add?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-02 Room catalogue" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-02-room-catalogue
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-02 Room catalogue" --body-file team/pr/SRL-02.md --assignee "@me" --reviewer mertyuks3l
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Mert** (`mertyuks3l`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Mert starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-01 by Rafet

Get it with `git fetch` and `git switch feature/SRL-01-time-slots`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- What happens if `isBefore` becomes `!isAfter` in `overlaps`? Try it. Which test fails?
- Is there a case with one shared minute?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #1 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 2: SRL-07 My reservations and cancellation

A list of the student's own reservations, and cancellation by the owner or an administrator.

**Before you start:** all five week 1 pull requests are merged.

### 1. Start

Move issue #7 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-07-cancellation
git apply --3way team/patches/SRL-07.patch
```

### 2. Understand and test

Read `docs/srs/SRL-07-cancellation.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Which part of the rule is in `CancellationService`, which is in `Reservation`, and why?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-07 My reservations and cancellation" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-07-cancellation
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-07 My reservations and cancellation" --body-file team/pr/SRL-07.md --assignee "@me" --reviewer sencer-dede
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Sencer** (`sencer-dede`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Sencer starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-10 by Ahmet

Get it with `git fetch` and `git switch feature/SRL-10-delivery`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- What does `needs: build` do in `ci.yml`?
- Follow the guide on your own computer. Write down every step that was unclear.

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #10 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 3: SRL-12 Student web page

The page where students see free time, reserve and cancel.

**Before you start:** all five week 2 pull requests are merged.

### 1. Start

Move issue #12 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-12-student-page
git apply --3way team/patches/SRL-12.patch
```

### 2. Understand and test

Read `docs/srs/SRL-12-student-page.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Which rules does the page enforce itself? Why none?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-12 Student web page" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-12-student-page
```

### 4. Your own TDD cycle

**Late cancellation.** From 30 minutes before the start, only an administrator can cancel. A student can cancel 31 minutes before the start, but not 30 minutes before (`TOO_LATE_TO_CANCEL`). An administrator still can.

Where: Change `CancellationService`. The test `cancellationEndsExactlyAtTheStart` describes the old rule, so it has to change too. Write down why.

There is no patch for this part. Nobody has written it yet, so your test really does fail first. This is the TDD example you explain in your individual defense.

1. **Red.** Write only the test. If the code does not compile yet, add an empty class or method. Run `.\mvnw.cmd test` and check that the test fails because the rule is missing.

```powershell
git add -A
git commit -m "SRL-12 Red: late cancellation"
git push
```

2. Save the failure text in `docs/testing.md`. The pipeline fails too, which is expected on a branch.
3. **Green.** Write the smallest code that passes, then run `.\mvnw.cmd verify`.

```powershell
git add -A
git commit -m "SRL-12 Green: late cancellation"
git push
```

4. **Refactor** if something can be simpler, and commit it as `SRL-12 Refactor: ...`. If not, write one sentence saying why.
5. Add the requirement to `docs/srs/SRL-12-student-page.md` and fill in your row in `docs/testing.md`.

### 5. Open the pull request

```powershell
gh pr create --title "SRL-12 Student web page" --body-file team/pr/SRL-12.md --assignee "@me" --reviewer akoalp
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Ahmet** (`akoalp`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Ahmet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-14 by Sencer

Get it with `git fetch` and `git switch feature/SRL-14-admin-page`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Run the app as `admin`: approve one request, reject one, close a room.
- Can a student open `/admin.html`?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #14 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.
