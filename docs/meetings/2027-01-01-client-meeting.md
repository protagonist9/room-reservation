# Client meeting, 1 January 2027

| | |
|---|---|
| Client (role-player) | Ahmet Pehlivanlar, from outside the development team, as the administrator of a university library that also manages teaching laboratories |
| For the team | Rafet |
| Purpose | Interview, requirements review, walkthrough of the administrator page, acceptance |
| Version shown | `main` after release v1.0.0, which has the same program code |
| Record | Summary of the client's answers from Rafet's notes, not a word-for-word transcript |

CR numbers refer to the [change log](../change-log.md), D numbers to the defects in the [evidence index](../evidence-index.md).

## Interview

| Question | Answer | Result |
|---|---|---|
| 1. May one booking start exactly when another ends? | Yes, gaps would only create empty time. Laboratories may need 15 minutes between groups for cleaning and safety checks | SR-02 confirmed. Laboratories: CR-009 |
| 2. Are 08:00–22:00 and at most 3 hours right, for laboratories too? | Right for study rooms. Laboratory sessions should be allowed 4 hours, and laboratories should close earlier when no staff are present in the evening | SR-04 and SR-05 confirmed for study rooms. Laboratories: CR-009 |
| 3. Until when may a student cancel? What if nobody shows up? | Until 30 minutes before the start. If nobody arrives within 15 minutes, release the room. After three no-shows in a month, block new bookings for a week. Staff could mark no-shows by hand at first | SR-19 confirmed. No-shows: CR-010 |
| 4. When a room closes, what happens to its reservations? | Do not cancel them automatically, a closure may last only an hour. Show the affected reservations before confirming, let the administrator keep or cancel them, and tell the students | SR-12 confirmed, existing reservations stay. The rest: CR-005 |
| 5. Should a pending laboratory request block the slot? | Yes, otherwise two students expect the same slot. An undecided request should expire 24 hours before the start, and a request made later than that at the start | SR-14 confirmed. Expiry: CR-008 |

## Requirements review

| Rule | Requirement | Decision | Reason or condition |
|---|---|---|---|
| A. At most 3 active reservations | SR-13 | Accepted | Fair. The text should say that pending requests count and finished reservations do not |
| B. Laboratory reservations need approval | SR-14 | Accepted | Laboratories carry safety risks. Later, trusted students or courses could be approved automatically |
| C. No cancellation by students in the last 30 minutes | SR-19 | Limit accepted, addition requested | A student who is too late should still be able to say "I'm not coming", so the room can be reused (CR-004) |
| D. At most 14 days ahead | SR-16 | Accepted | Stops people reserving the whole term. Teaching staff may need longer for laboratories |
| E. Quarter-hour times | SR-17 | Accepted | Keeps the schedule tidy |
| F. No overlapping reservations of one student | SR-18 | Accepted | Nobody can be in two rooms at once |
| G. No closing during use | SR-20 | Change requested | Right for normal closures. An emergency option is needed, for example for a leak or a chemical spill (CR-006) |

- **Missing:** no-shows (CR-010), expiry of undecided requests (CR-008), reasons for rejections and closures (CR-007), a minimum booking length (CR-011).
- **Unclear:** what happens to future reservations when a room closes. They stay (SR-12), but the page does not say so (CR-005).
- **Unnecessary:** none.

Not reviewed in this meeting: the remaining system requirements and the non-functional requirements.

## Walkthrough of the administrator page

| Task | Result | What the client noticed |
|---|---|---|
| Find tomorrow's reservations for one room | Done, easy | The list updated by itself. A "Tomorrow" button would help (CR-012) |
| Approve one laboratory request, reject another | Done, one click each | Only the user name is shown, without full name, purpose or group size, which is little to base a decision on (CR-012). Rejecting asks for no reason, and the student only sees "REJECTED" (CR-007). Only one request was waiting, so the client made the second one as the student |
| Close a room and reopen it | Done, with concerns | Closing acts at once, without confirmation. Study Room B had a reservation for tomorrow at 16:00, which stayed confirmed without any warning (CR-005). The message appeared at the top of the page, out of sight after scrolling down (CR-012) |

Other observations:

- Cancelling a student's reservation also takes one click, without confirmation (CR-005).
- Today's free time was shown as "18:28–22:00", although reservations start only on a quarter hour. It should say 18:30 (D-6).
- The messages for overlapping reservations and for the limit of three were clear.

## Acceptance

**Accepted, with changes.** The daily work is quick, and the booking rules the client tried were enforced. Before real use, the client needs a safer way to close rooms and reasons for rejections.

**First improvement requested:** closing a room should show the affected reservations, ask for confirmation and tell the students (CR-005). Otherwise a student could arrive with a confirmed reservation and find a locked door.

## Follow-up by the team

The team deferred CR-004 to CR-012 and D-6 on 1 January 2027. The reason is in the [change log](../change-log.md).
