# Team handbook

Five people, three weeks, fifteen pull requests. Open your own guide after the setup:
[Rafet](guides/rafet.md) · [Tarık](guides/tarik.md) · [Mert](guides/mert.md) · [Sencer](guides/sencer.md) · [Ahmet](guides/ahmet.md)

## One-time setup

1. Accept the repository invitation in your email.
2. Install the tools. Skip what you already have, then open a new terminal.

```powershell
winget install --id Git.Git -e
winget install --id EclipseAdoptium.Temurin.21.JDK -e
winget install --id GitHub.cli -e
```

3. Use your own name and the email of your GitHub account, so commits are linked to you.

```powershell
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
gh auth login
```

4. Get the project and run it. Replace `OWNER` with Tarık's GitHub name.

```powershell
gh repo clone OWNER/room-reservation
cd room-reservation
.\mvnw.cmd verify
.\mvnw.cmd spring-boot:run
```

On macOS or Linux use `./mvnw` instead of `.\mvnw.cmd`. Docker is needed from week 2 on for the deployment steps.

## Work plan

| Item | Week | Title | Owner | Reviewer |
|---|---|---|---|---|
| SRL-01 | 1 | Time slots and overlap rule | Rafet | Tarık |
| SRL-02 | 1 | Room catalogue | Tarık | Mert |
| SRL-03 | 1 | Opening hours and maximum duration | Mert | Sencer |
| SRL-04 | 1 | Accounts and roles | Sencer | Ahmet |
| SRL-05 | 1 | Reservation lifecycle | Ahmet | Rafet |
| SRL-06 | 2 | Reserve a room, safe under simultaneous requests | Rafet | Mert |
| SRL-07 | 2 | My reservations and cancellation | Tarık | Sencer |
| SRL-08 | 2 | Availability | Mert | Ahmet |
| SRL-09 | 2 | Administrator view | Sencer | Rafet |
| SRL-10 | 2 | Container, test deployment and release pipeline | Ahmet | Tarık |
| SRL-11 | 3 | Student booking quota (CR-001) | Rafet | Sencer |
| SRL-12 | 3 | Student web page | Tarık | Ahmet |
| SRL-13 | 3 | Laboratory approval (CR-002) | Mert | Rafet |
| SRL-14 | 3 | Administrator web page | Sencer | Tarık |
| SRL-15 | 3 | Acceptance tests, performance check and rollback guide | Ahmet | Mert |

Items of the same week can be done in any order, except that SRL-13 is merged before SRL-14. A week starts only when all items of the previous week are merged, because its patches are built on them.

## When something goes wrong

| Problem | What to do |
|---|---|
| `patch does not apply` | The previous week is not fully merged, or your `main` is old. Run `git switch main`, `git pull`, delete the branch and start again |
| Conflict markers after `git apply --3way` | Someone changed the same lines. Fix the file, run `.\mvnw.cmd verify`, then `git add -A` |
| `JAVA_HOME` or Java version error | Install JDK 21 and open a new terminal. Check with `java -version` |
| A test fails | Read the first `[ERROR]` line. If it is a real defect, log it in `docs/evidence-index.md` |
| Port 8080 is in use | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` |

## Rules we do not bend

- Commit only under your own name, and only code you have read and can explain.
- Never invent a client meeting, a review, a failed test or a date. If it did not happen, leave the row empty.
- Never push to `main`.
