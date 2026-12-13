# SRL-04 Accounts and roles

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-05 | A student or administrator shall sign in to use the system. | User / functional | Course brief, Topic 1 (cancellation authority, administrator view) | Must | – | `SecurityTest` |
| SR-07 | The system shall refuse unauthenticated API requests with HTTP 401, shall refuse students on administrator functions with HTTP 403, and shall store passwords only as salted hashes. | System / functional and non-functional (security) | Derived from UR-05 | Must | – | `SecurityTest` |

**Rationale.** "Who may cancel" and "who may administer" have no meaning until the system knows who is asking.

**Out of scope.** Registration, password reset and university single sign-on. Accounts are synthetic: `student1`, `student2` and `admin`, all with the password `demo-pass`.

## Permissions

| Action | Student | Administrator |
|---|---|---|
| View rooms and availability | Yes | Yes |
| Reserve a room | Yes | Yes |
| Cancel own reservation | Yes | Yes |
| Cancel another person's reservation | No | Yes |
| View all reservations, close a room | No | Yes |
