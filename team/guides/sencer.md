# Guide for Sencer

You own three pull requests and review three. Do the one-time setup in [team/README.md](../README.md) first.

| Week | Your pull request | You review |
|---|---|---|
| 1 | SRL-04 Accounts and roles | SRL-03 by Mert |
| 2 | SRL-09 Administrator view | SRL-07 by Tarık |
| 3 | SRL-14 Administrator web page | SRL-11 by Rafet |

## Week 1: SRL-04 Accounts and roles

Sign-in, student and administrator roles, and protection of the API.

### 1. Start

Move issue #4 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-04-accounts
git apply --3way team/patches/SRL-04.patch
```

### 2. Understand and test

Read `docs/srs/SRL-04-accounts-and-roles.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *What is the difference between 401 and 403, and what does CSRF protection prevent?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-04 Accounts and roles" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-04-accounts
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-04 Accounts and roles" --body-file team/pr/SRL-04.md --assignee "@me" --reviewer akoalp
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Ahmet** (`akoalp`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Ahmet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-03 by Mert

Get it with `git fetch` and `git switch feature/SRL-03-opening-hours`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Compare the decision table with `BookingPolicy.check`. Is the order the same?
- Which test covers a booking that runs past midnight?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #3 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 2: SRL-09 Administrator view

All reservations of a day with filters, and closing or reopening a room.

**Before you start:** all five week 1 pull requests are merged.

### 1. Start

Move issue #9 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-09-admin-api
git apply --3way team/patches/SRL-09.patch
```

### 2. Understand and test

Read `docs/srs/SRL-09-administrator-view.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *Which stakeholder conflict is behind the decision to keep existing bookings?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-09 Administrator view" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-09-admin-api
```

### 4. Open the pull request

```powershell
gh pr create --title "SRL-09 Administrator view" --body-file team/pr/SRL-09.md --assignee "@me" --reviewer rft0
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Rafet** (`rft0`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Rafet starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-07 by Tarık

Get it with `git fetch` and `git switch feature/SRL-07-cancellation`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Walk through the decision table. Does each row have a test?
- Is authority checked before the status changes?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #7 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.

## Week 3: SRL-14 Administrator web page

The page where administrators decide requests, see reservations and close rooms.

**Before you start:** all five week 2 pull requests are merged.

**Order:** SRL-13 must be merged first.

### 1. Start

Move issue #14 to **In Progress** on the board. Then:

```powershell
git switch main
git pull
git switch -c feature/SRL-14-admin-page
git apply --3way team/patches/SRL-14.patch
```

### 2. Understand and test

Read `docs/srs/SRL-14-administrator-page.md`, then the code with `git diff --cached`. Change what you disagree with.

```powershell
.\mvnw.cmd verify
```

You should see `BUILD SUCCESS`. Be ready to answer: *What happens if a booking and a room closure arrive at the same moment?*

### 3. Commit and push

```powershell
git add -A
git commit -m "SRL-14 Administrator web page" -m "Assisted-by: Claude (see docs/ai-assistance.md)"
git push -u origin feature/SRL-14-admin-page
```

### 4. Your own TDD cycle

**No closing during use.** A room cannot be closed while a reservation is running in it. Closing during a reservation is refused with `ROOM_IN_USE`. Closing exactly at its end is accepted.

Where: Change `AdminService.closeRoom`. It needs a `Clock` and `findOverlapping`.

There is no patch for this part. Nobody has written it yet, so your test really does fail first. This is the TDD example you explain in your individual defense.

1. **Red.** Write only the test. If the code does not compile yet, add an empty class or method. Run `.\mvnw.cmd test` and check that the test fails because the rule is missing.

```powershell
git add -A
git commit -m "SRL-14 Red: no closing during use"
git push
```

2. Save the failure text in `docs/testing.md`. The pipeline fails too, which is expected on a branch.
3. **Green.** Write the smallest code that passes, then run `.\mvnw.cmd verify`.

```powershell
git add -A
git commit -m "SRL-14 Green: no closing during use"
git push
```

4. **Refactor** if something can be simpler, and commit it as `SRL-14 Refactor: ...`. If not, write one sentence saying why.
5. Add the requirement to `docs/srs/SRL-14-administrator-page.md` and fill in your row in `docs/testing.md`.

### 5. Open the pull request

```powershell
gh pr create --title "SRL-14 Administrator web page" --body-file team/pr/SRL-14.md --assignee "@me" --reviewer protagonist9
gh pr edit --add-label ai-assisted
```

On GitHub, fill in **What I checked myself**, check that **Tarık** (`protagonist9`) is the requested reviewer, and move the issue to **Review**.
After the approval, move the issue to **Testing**. Tarık starts the app from your branch and ticks the acceptance criteria in the issue.
Then merge with **Create a merge commit** and move the issue to **Done**.

### Review this week: SRL-11 by Rafet

Get it with `git fetch` and `git switch feature/SRL-11-quota`. Run `.\mvnw.cmd verify`, then answer these questions in the pull request in your own words:

- Why is the room lock not enough here?
- Do finished reservations count? Where is that decided?

Ask for a change if something is wrong or unclear. Approve when your questions are answered. An approval without a comment is weak evidence under the course rules.

After approving, test it: start the app with `.\mvnw.cmd spring-boot:run`, check each acceptance criterion in issue #11 and tick it. If one fails, move the issue back to **In Progress** and say why. Where a criterion cannot be tried by hand, name the automated test that covers it.
