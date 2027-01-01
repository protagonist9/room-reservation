# SRL-13 Laboratory approval (CR-002)

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-06 | An administrator shall be able to approve or reject laboratory requests. | User / functional | CR-002, from the change challenge in the course brief | Should | UR-04 | `ApprovalTest` |
| SR-14 | The system shall store a laboratory reservation as pending, keep its slot occupied, and confirm or reject it only by an administrator's decision. | System / functional, domain rule | CR-002 | Should | SR-03, SR-08, SR-09 | `ApprovalTest`, `BookingServiceTest` |
| SR-17 | The system shall refuse a new reservation whose start or end is not exactly at :00, :15, :30 or :45. | System / functional, domain rule | Work item SRL-13, part 2 (issue #13) | Should | SR-09 | `QuarterHourGridTest` |

## What changes

| | Before | After |
|---|---|---|
| Criterion | A free laboratory is confirmed at once | A free laboratory becomes pending until an administrator decides |
| Test | `confirmsALaboratoryImmediately` | **Replaced** by `aLaboratoryWaitsForApprovalButHoldsTheSlot`, because the old behavior is no longer wanted |
| Code | `BookingService` always confirms | `BookingService` asks the room category; `ApprovalService` is new |
| Database | – | `V5` adds two empty columns, existing rows stay valid |
| Unchanged | Study rooms | Still confirmed at once, checked by `confirmsAFreeStudyRoom` |

## State diagram, after CR-002

Replaces the baseline diagram in SRL-05.

```mermaid
stateDiagram-v2
    [*] --> Confirmed: reserve a study room
    [*] --> Pending: request a laboratory
    Pending --> Confirmed: administrator approves
    Pending --> Rejected: administrator rejects
    Pending --> Cancelled: cancel, before the start
    Confirmed --> Cancelled: cancel, before the start
    Rejected --> [*]
    Cancelled --> [*]
    Confirmed --> [*]: end time passes
```

## Sequence: request and decision

```mermaid
sequenceDiagram
    actor S as Student
    actor A as Administrator
    participant API
    participant DB as Database
    S->>API: reserve Chemistry Lab
    API->>DB: save as PENDING
    API-->>S: 201, PENDING
    A->>API: GET approvals
    API-->>A: waiting requests
    alt approved
        A->>API: approve
        API->>DB: CONFIRMED, decided by admin
    else rejected
        A->>API: reject
        API->>DB: REJECTED, the slot is free again
    else already decided or withdrawn
        A->>API: approve
        API-->>A: 409 NOT_PENDING
    end
```

## Acceptance criteria

1. A laboratory booking is pending and holds its slot.
2. Approval confirms the request, rejection frees the slot.
3. A decision is final. A second one is refused with `NOT_PENDING`.
4. Study rooms are still confirmed at once.
5. A reservation from 10:15 is accepted. A start or an end at 10:10 is refused with `NOT_ON_GRID` and nothing is stored.

**Confirmed by the client on 1 January 2027.** A pending request blocks the slot. The client also wants undecided requests to expire, which is deferred (CR-008). The alternative, letting several students wait for one slot, would need a rule for choosing between them.
