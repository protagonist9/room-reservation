# Study Room and Laboratory Reservation

Students reserve study rooms and laboratories. Administrators see all reservations and manage rooms.
Course project, Topic 1. Team: Rafet, Tarık, Mert, Sencer, Ahmet. Method: Kanban.

## Run it

Requires JDK 21 or newer.

```
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd`. Open http://localhost:8080. The web pages arrive in week 3. Before that, the app offers sign-in and an API.

| Task | Command |
|---|---|
| Build, test, check coverage | `./mvnw verify` |
| Coverage report | `target/site/jacoco/index.html` |

## Find your way

| Document | Content |
|---|---|
| [team/README.md](team/README.md) | Setup, work plan and a guide for each member |
| [docs/srs/README.md](docs/srs/README.md) | Requirements |
| [docs/kanban.md](docs/kanban.md) | Workflow, limits, policies, Definition of Done, flow measures |
| [docs/change-log.md](docs/change-log.md) | Requirement changes |
| [docs/testing.md](docs/testing.md) | Test strategy and TDD records |
| [docs/ai-assistance.md](docs/ai-assistance.md) | What AI was used for |
| [docs/evidence-index.md](docs/evidence-index.md) | Evidence, defects, contributions |

Java 21, Spring Boot, Flyway, H2 for development and tests, PostgreSQL in containers, GitHub Actions.
