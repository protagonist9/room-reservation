# Study Room and Laboratory Reservation

Students reserve study rooms and laboratories. Administrators see all reservations and manage rooms.
Course project, Topic 1. Team: Rafet, Tarık, Mert, Sencer, Ahmet. Method: Kanban.

## Run it

Requires JDK 21 or newer.

```
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd`. Open http://localhost:8080. Sign in as `student1` or `admin`, password `demo-pass`. Students start on the reservation page, the administrator also has the link **Administration**. Data is kept in memory and is empty again after a restart. To run it with Docker and PostgreSQL, see [deployment.md](docs/operations/deployment.md).

The current release is [v1.0.0](https://github.com/protagonist9/room-reservation/releases/tag/v1.0.0).

| Task | Command |
|---|---|
| Build, test, check coverage | `./mvnw verify` |
| Coverage report | `target/site/jacoco/index.html` |

## Find your way

| Document | Content |
|---|---|
| [docs/user-guide.md](docs/user-guide.md) | How to use the app, rules and messages |
| [docs/operations](docs/operations/deployment.md) | Setup, deployment, [release and rollback](docs/operations/release-and-rollback.md) |
| [docs/reports](docs/reports/progress-report-weeks-1-3.md) | Progress report, [proposal](docs/reports/project-proposal.md) |
| [docs/licences.md](docs/licences.md) | Third-party licences |
| [team/README.md](team/README.md) | Setup, work plan and a guide for each member |
| [docs/srs/README.md](docs/srs/README.md) | Requirements |
| [docs/kanban.md](docs/kanban.md) | Workflow, limits, policies, Definition of Done, flow measures |
| [docs/change-log.md](docs/change-log.md) | Requirement changes |
| [docs/testing.md](docs/testing.md) | Test strategy and TDD records |
| [docs/evidence-index.md](docs/evidence-index.md) | Evidence, client feedback, defects, contributions |

Java 21, Spring Boot, Flyway, H2 for development and tests, PostgreSQL in containers, GitHub Actions.
