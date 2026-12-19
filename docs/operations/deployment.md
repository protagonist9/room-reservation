# SRL-10 Deployment and setup

| ID | Statement | Level / type | Source | Priority | Verified by |
|---|---|---|---|---|---|
| OR-02 | The pipeline shall build, test, package and deploy every shared change, and shall stop before packaging when a test fails. | Organizational | Course brief, section 8 | Must | `.github/workflows/ci.yml` |
| NFR-05 | A previous release shall be running again, with the smoke test passing, within 5 minutes of the decision to roll back, on a laptop with Docker. | System / non-functional (recoverability) | Course brief, section 8 | Should | Timed rehearsal, recorded in the evidence index |

## Run with Docker

Requires Docker with Compose. From the project folder:

```
cp .env.example .env
docker compose up --build -d
bash scripts/smoke-test.sh
```

Open http://localhost:8080 and sign in as `student1` or `admin`, password `demo-pass`.

## Everyday commands

| Need | Command |
|---|---|
| Read the log | `docker compose logs -f app` |
| Stop, keep the data | `docker compose down` |
| Reset to fresh synthetic data | `docker compose down -v`, then start again |
| Check the health | `curl http://localhost:8080/actuator/health` |

Each refused request writes one log line with its rule code. Passwords and request bodies are never logged.

## Run without Docker

`./mvnw spring-boot:run` uses an in-memory database that is empty again after every restart.
