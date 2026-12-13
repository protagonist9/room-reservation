# SRL-02 Room catalogue

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| SR-03 | The system shall list rooms with name, category (study room or laboratory), capacity and open/closed state, and shall filter them by category. | System / functional | Course brief, Topic 1 (resource availability) | Must | – | `RoomControllerTest` |

**Rationale.** Students choose a room by type and size. The category also carries the approval rule planned in CR-002.

**Assumption.** Rooms are created by database migration. Editing rooms on screen is deferred.

## Acceptance criteria

1. The list returns all rooms, ordered by name.
2. `category=LABORATORY` returns laboratories only.
3. An unknown category is refused with HTTP 400, not shown as an empty list.
