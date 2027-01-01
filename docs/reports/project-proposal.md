# Project proposal

**Study Room and Laboratory Reservation** (course brief, Topic 1)
Written on 1 January 2027, in project week 3. It describes the plan the team has worked to since 13 December 2026 and adds nothing that was not already decided in the repository.

## Team and method

| Member | GitHub | Main area so far |
|---|---|---|
| Rafet | `rft0` | Time slots, booking, quota |
| Tarık | `protagonist9` | Rooms, cancellation, student page |
| Mert | `mertyuks3l` | Opening hours, availability, laboratory approval |
| Sencer | `sencer-dede` | Accounts and roles, administrator view and page |
| Ahmet | `akoalp` | Reservation lifecycle, delivery, acceptance tests |

**Method: Kanban.** We are five people and the work items are small and similar. Kanban shows waiting work quickly and needs no artificial sprints. Workflow, limits and policies are in [kanban.md](../kanban.md).

## Client and problem

**Client (simulated).** The administrator of a university library that also manages teaching laboratories. A person outside the development work has to play this role. **Not agreed yet.**

**Problem.** Students cannot tell whether a study room or laboratory is free, and need a reservation that others respect. Administrators have no single place to see and manage reservations.

**Expected value.** A room is never promised to two people for the same time, and everyone can see why a request was refused.

## Stakeholders

| Role | Goal | Conflict |
|---|---|---|
| Library administrator (client, operates the system) | Fair use, few empty rooms | Wants early cancellation |
| Student (user) | A room at a suitable time | Wants to cancel at any time |
| Laboratory technician (affected, does not use the system) | Laboratories used only when prepared | Wants approval before use |

## Scope

**Core capabilities**

1. See the free periods of a room on a chosen day
2. Reserve a room, with conflict handling
3. See and cancel own reservations
4. Administrator view: all reservations of a day, close and reopen rooms
5. Approval of laboratory requests

**System boundary.** A web application with its own database and its own accounts. Its interfaces are two web pages and a JSON API. All data is synthetic.

**Out of scope.** Calendar integration, recurring reservations, notifications, university sign-on, editing rooms on screen.

**Could be deferred.** The student quota and the laboratory approval. The main workflow works without them.

## Candidate requirements

| ID | Statement |
|---|---|
| UR-02 | A student shall be able to reserve a free room for a chosen time. |
| SR-02 | The system shall reject a reservation that overlaps an active reservation of the same room. |
| NFR-02 | With 20 simultaneous requests for the same room and time, exactly 1 reservation shall exist afterwards. |

**Preliminary scenario.** Study Room A is free tomorrow from 10:00 to 11:00. Two students request it at the same moment. One gets the reservation, the other is told that the room is already reserved. Exactly one reservation is stored.

**Example of a testable rule.** With a reservation from 10:00 to 11:00, a request for 10:30–11:30 is refused and a request for 11:00–12:00 is accepted.

## Feasibility

| Aspect | Assessment |
|---|---|
| Technology | Feasible. Java, Spring Boot and PostgreSQL cover every need. No external system is required |
| Team | Feasible. Five members, one small work item each per week |
| Data | Feasible. Synthetic rooms, accounts and reservations only |
| Infrastructure | Feasible at no cost. GitHub runs the pipeline, Docker runs the test environment on a laptop |
| Time | Feasible within six weeks, because optional features can be deferred |
| Access to people | **Open.** The project needs a client role-player and five usability participants |

## Initial risks

| Risk | Likelihood | Impact | Mitigation | Owner |
|---|---|---|---|---|
| Two bookings for one slot | Medium | High | Lock and concurrency test | Rafet |
| Nobody plays the client in time | Medium | High | Agree on a person and a weekly time | Tarık |
| Members cannot explain the code they own | High | High | Defense question for each item | Everyone |
| A late item blocks the next week | Medium | Medium | Work-in-progress limits | Mert |
| The deployment works only on one computer | Medium | Medium | Independent setup attempt | Ahmet |

## Stack and toolchain

| Need | Tool | How it connects |
|---|---|---|
| Work management | GitHub Issues and Projects board | One issue per work item, closed by its pull request |
| Version control and review | Git, GitHub pull requests | `main` accepts only reviewed changes with a passing build |
| Application | Java 21, Spring Boot, plain HTML and JavaScript | Built by Maven into one runnable file |
| Database | H2 for development and tests, PostgreSQL in containers | Flyway runs the same migrations on both |
| Tests and coverage | JUnit, JaCoCo | Run by `mvnw verify`, which fails below 80 percent line coverage |
| Continuous integration | GitHub Actions | Runs on every pull request and on `main` |
| Packaging and test deployment | Docker Compose | The pipeline builds the image, starts it and runs a smoke test |
| Documentation | Markdown in the repository | Versioned and reviewed together with the code |

## Feedback and independent review

- **Client:** one interview, then a short weekly meeting with the role-player. Questions are ready in [the SRS](../srs/README.md#elicitation).
- **Users:** five students who have never seen the system try the student page.
- **Independent requirements review:** the instructor or a member of another team.

None of these is recorded yet. Results belong in the [evidence index](../evidence-index.md).
