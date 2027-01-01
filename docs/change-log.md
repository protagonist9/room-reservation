# Requirement change log

A change is implemented only after the client or the instructor decided on it. Fill in the decision and its date when it really happens.

**Deviation.** CR-001 to CR-003 were built by 31 December, before the client decided on them on 1 January. The client accepted all three, so nothing had to be undone. From CR-004 on, the decision comes first.

The client's reasons are in the [meeting record](meetings/2027-01-01-client-meeting.md).

| ID | Request | Requested by | Reason | Affected | Impact | Decision and date | Status |
|---|---|---|---|---|---|---|---|
| CR-001 | Limit active reservations per student | Change challenge in the course brief | Popular rooms should be shared fairly | SR-13 new, booking | One more rule and lock, no change to earlier tests | Accepted by the client, 2027-01-01 | Implemented in v1.0.0 |
| CR-002 | Laboratories need approval | Change challenge in the course brief | Laboratories need preparation and supervision | SR-08, SR-09, SR-14, UR-06 | Changes an implemented rule, two new statuses, one migration, one test replaced | Accepted by the client, 2027-01-01 | Implemented in v1.0.0 |
| CR-003 | Students cannot cancel in the last 30 minutes before the start | Team, work item SRL-12 | Others should have time to use the room | SR-10, SR-19 new | Changes an implemented rule, one test replaced | Limit accepted by the client, 2027-01-01. The addition is CR-004 | Implemented in v1.0.0 |
| CR-004 | A student who is too late to cancel can report "I'm not coming", which frees the room | Client | Empty rooms could be reused | SR-10, SR-19 | New action and a way to free the slot | Deferred by the team, 2027-01-01 | Not implemented |
| CR-005 | Closing a room shows the affected reservations, asks for confirmation, lets the administrator keep or cancel them and tells the students. Cancelling a reservation also asks for confirmation. **The client's first priority** | Client | A student could arrive with a confirmed reservation and find a locked door | SR-12, UR-04 | Administrator page and closing. Notifications are out of scope, so students would see it in "My reservations" | Deferred by the team, 2027-01-01 | Not implemented |
| CR-006 | Emergency closure of a room that is in use | Client | A leak or a chemical spill cannot wait for the end of a reservation | SR-20 | Changes an implemented rule and its tests | Deferred by the team, 2027-01-01 | Not implemented |
| CR-007 | A reason for every rejection and closure, shown to the student. **Needed before real use** | Client | Students only see "REJECTED" | SR-14, SR-12 | New field, one migration, both pages | Deferred by the team, 2027-01-01 | Not implemented |
| CR-008 | Undecided laboratory requests expire 24 hours before the start, later requests at the start | Client | A forgotten request must not block a laboratory | SR-08, SR-14 | New transition that depends on time | Deferred by the team, 2027-01-01 | Not implemented |
| CR-009 | Laboratories: up to 4 hours, 15 minutes between groups, earlier closing without staff | Client | Cleaning, safety checks and supervision | SR-02, SR-04, SR-05 | Rules per room category instead of one rule for all | Deferred by the team, 2027-01-01 | Not implemented |
| CR-010 | No-shows: release the room after 15 minutes, block new bookings for a week after three no-shows in a month | Client | Rooms stay empty | New requirement | New status, marking by staff, new booking rule | Deferred by the team, 2027-01-01 | Not implemented |
| CR-011 | A minimum booking length | Client | Missing in the rules. The client gave no value | SR-05 | One more rule | Deferred by the team, 2027-01-01 | Not implemented |
| CR-012 | Administrator page: full name, purpose and group size of a request, a "Tomorrow" button, messages visible after scrolling | Client | Better basis for decisions, quicker work | UR-04, UR-06 | Page changes. Purpose and group size need new fields | Deferred by the team, 2027-01-01 | Not implemented |

**Why CR-004 to CR-012 are deferred.** The scope of v1.0.0 is complete and covers the main workflow: see free time, reserve, cancel, decide, manage rooms. The requests are additions to it. CR-005 and CR-007 come first if the product is developed further, because the client needs them before real use.
