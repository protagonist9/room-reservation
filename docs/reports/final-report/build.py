"""Builds final-report.pdf: python build.py (needs Chrome, internet for Mermaid, and the packages websockets and pymupdf)."""
import asyncio, base64, os, re, sys, tempfile
sys.dont_write_bytecode = True
from lib import *
from chrome import Chrome

R = requirements()
SR15 = 'Every refusal shall be answered as `application/problem+json` with a stable `code`, for example `SLOT_TAKEN`.'
R['SR-15'] = (SR15, 'Team analysis', 'Must', '`ApiExceptionHandlerTest`')
R['SR-08'] = (R['SR-08'][0].replace('shown below', 'shown in the state diagram'),) + R['SR-08'][1:]
R['NFR-03'] = ('Automated tests shall cover at least 80 percent of the lines of all code except the start class.', 'Course brief, section 7', 'Must', 'JaCoCo check in `mvnw verify`')
R['NFR-05'] = ('A previous release shall be running again, with the smoke test passing, within 5 minutes of the decision to roll back, on a laptop with Docker.', 'Course brief, section 8', 'Should', 'Timed rehearsal')
R['OR-01'] = ('Every change shall be reviewed by another member before it is merged.', 'Course brief, section 6', 'Must', 'Branch rule on `main`')
R['OR-02'] = ('The pipeline shall build, test, package and deploy every shared change, and shall stop before packaging when a test fails.', 'Course brief, section 8', 'Must', '`.github/workflows/ci.yml`')
R['NFR-04'] = R['NFR-04'][:3] + ('Team check, see 3.5',)


def refs(*items):
    return '<div class="refs">' + ''.join(f'<p>[{i}] {md(x)}</p>' for i, x in enumerate(items, 1)) + '</div>'


def req(*ids):
    return [['ID', 'Requirement', 'Source', 'Priority']] + [[f'**{i}**', *R[i][:3]] for i in ids]


def actor(x, y, name):
    return f'<g stroke="#222" stroke-width="1.5" fill="none"><circle cx="{x}" cy="{y}" r="9"/><path d="M{x} {y+9}v24M{x-15} {y+18}h30M{x} {y+33}l-12 19M{x} {y+33}l12 19"/></g><text x="{x}" y="{y+70}" font-weight="bold">{name}</text>'


_cases = ['View availability', 'Reserve a room', 'Cancel a reservation', 'View all reservations', 'Close or reopen a room', 'Decide a laboratory request']
_line = lambda x, y, k: f'<path d="M{x} {y}L{"217" if x < 300 else "423"} {62 + 52 * k}" stroke="#555"/>'
USE_CASES = ('<svg viewBox="0 0 640 360" font-family="Arial" font-size="12.5" text-anchor="middle"><rect x="175" y="8" width="290" height="344" fill="#fff" stroke="#222" stroke-width="1.2"/><text x="320" y="27" font-weight="bold">Reservation system</text>'
    + ''.join(_line(85, 118, k) for k in (0, 1, 2)) + ''.join(_line(553, 218, k) for k in (2, 3, 4, 5))
    + ''.join(f'<ellipse cx="320" cy="{62 + 52 * k}" rx="103" ry="19" fill="#e8eefb" stroke="#3f6fc6" stroke-width="1.2"/><text x="320" y="{66 + 52 * k}">{c}</text>' for k, c in enumerate(_cases))
    + actor(65, 100, 'Student') + actor(575, 200, 'Administrator') + '</svg>')
_boxes = [('Browser', 'pages'), ('Controllers', 'HTTP and JSON'), ('Services', 'rules, transactions'), ('Repositories', 'data access, locks'), ('Database', 'H2 or PostgreSQL')]
LAYERS = ('<svg viewBox="0 0 680 76" font-family="Arial" font-size="12" text-anchor="middle"><defs><marker id="arr" viewBox="0 0 8 8" refX="7" refY="4" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L8 4L0 8z" fill="#444"/></marker></defs>'
    + ''.join(f'<rect x="{2 + 139 * k}" y="12" width="118" height="50" rx="7" fill="#e8eefb" stroke="#3f6fc6" stroke-width="1.2"/><text x="{61 + 139 * k}" y="34" font-weight="bold">{a}</text><text x="{61 + 139 * k}" y="50" font-size="10.5">{b}</text>' for k, (a, b) in enumerate(_boxes))
    + ''.join(f'<path d="M{121 + 139 * k} 37h18" stroke="#444" stroke-width="1.3" marker-end="url(#arr)"/>' for k in range(4)) + '</svg>')

S = []
add = S.append
def h1(t): add(f'<h1>{t}</h1>')
def h2(t): add(f'<h2>{t}</h2>')
def h3(t): add(f'<h3>{t}</h3>')

# ------------------------------------------------------------------ 1
h1('1. Introduction')
h2('1.1 Product Vision and Scope')
add(p('The **Study Room and Laboratory Reservation** system is a web application for a university library that also manages teaching laboratories. Students see when a room is free and reserve it. Administrators see all reservations, decide about laboratory requests and close rooms.',
      'The intended outcome is simple: a room is never promised to two people for the same time, and everyone can see why a request was refused.',
      'The product has five core capabilities. Students can (1) see the free periods of a room on a chosen day, (2) reserve a room, with conflict handling, and (3) see and cancel their own reservations. Administrators can (4) see all reservations of a day and close or reopen rooms, and (5) approve or reject laboratory requests.'))
h2('1.2 Problem Statement')
add(p('Students cannot tell whether a study room or laboratory is free. Without one shared record, two groups can expect the same room at the same time. Administrators have the same problem from the other side: there is no single place where they can see and manage all reservations.', 'Laboratories need more control than study rooms. They carry safety risks and need preparation, so a free time alone is not enough. An administrator has to agree before a laboratory is used.'))
h2('1.3 Project Methodology: Kanban')
add(p('We are five people, and our work items are small and similar. Kanban shows waiting work quickly and needs no artificial sprints. It is allowed for teams of three to five in this course.'))
add(p('A **work item** is one task that leads to one reviewed pull request. At most 3 items may be in progress, 3 in review and 2 in testing. We measure cycle time, throughput, work in progress and age, and use these numbers to improve the process (chapter 9).', "The team used GitHub Issues, the board, pull requests and Actions. The project started with GitHub's own project management workflow. Later, the team switched to **Jira**. The source code and all documents are in the project repository [6]."))
h2('1.4 Definitions and Acronyms')
add(p(f'{tn()} explains the terms and abbreviations used in this report.'))
add(table([['Term', 'Meaning'], ['Active reservation', 'Pending or confirmed. It occupies the room'], ['Slot', 'Time from a start up to, but not including, an end'], ['Quota', 'Number of active reservations a student may hold'], ['UR, SR, NFR, OR', 'User, system, non-functional and organizational requirement'], ['CR', 'Change request in the change log'], ['SRL', 'Number of a work item, SRL-01 to SRL-15'], ['TDD', 'Test-driven development: Red (failing test), Green (passing), Refactor'], ['CI', 'Continuous integration, here GitHub Actions'], ['p95', 'Value that 95 percent of the measurements do not exceed']], 'Definitions', [28, 72]))

# ------------------------------------------------------------------ 2
h1('2. Feasibility Study and Plan')
h2('2.1 Feasibility Executive Summary')
add(p('The project was judged **feasible**, and the result confirmed this: the complete product was released as v1.0.0.'))
add(table([['Aspect', 'Assessment at the start', 'Result'],
    ['Technology', 'Java, Spring Boot and PostgreSQL cover every need. No external system is required', 'Confirmed. The same migrations run on H2 and PostgreSQL'],
    ['Team', 'Five members, one small work item each per week', 'Confirmed. 15 items, three per member'],
    ['Data', 'Synthetic rooms, accounts and reservations only', 'Confirmed'],
    ['Infrastructure', 'GitHub runs the pipeline, Docker runs the test environment on a laptop', 'Confirmed'],
    ['Time', 'Small scope, one work item per member and week', 'Confirmed. All 15 items were merged by 31 December'],
    ['Access to people', 'A client role-player is needed', 'Confirmed. The client meeting took place on 1 January 2027']], 'Feasibility findings', [18, 42, 40]))
h2('2.2 Project Background and Scope')
h3('2.2.1 Client and Context')
add(p('The client is **simulated**: the administrator of a university library that also manages teaching laboratories. **Ahmet Pehlivanlar**, from outside the development team, played this role.'))
h3('2.2.2 System Boundary')
add(p('The system is a web application with its own database and its own accounts. Its interfaces are two web pages and a JSON API. It covers availability, reservation with conflict handling, cancellation, the administrator view and laboratory approval.', 'Calendar integration, recurring reservations, notifications, university sign-on and editing rooms on screen are **out of scope**.'))
h2('2.3 Technical Feasibility')
add(p(f'{tn()} shows the selected technologies and the reason for each choice.'))
add(table([['Need', 'Selected technology', 'Why'],
    ['Application', 'Java 21, Spring Boot 4.1', 'Default language of the course, with transactions, security and tests in one framework'],
    ['Pages', 'Plain HTML and JavaScript', 'Two small pages. A front-end framework would add a second build without helping the rules'],
    ['Database', 'PostgreSQL 17, H2 for development and tests', 'Row locks for simultaneous bookings. H2 starts with no setup'],
    ['Schema', 'Flyway', 'The same versioned migrations run on both databases'],
    ['Tests', 'JUnit, JaCoCo', 'Required for Java. The build fails below 80 percent line coverage'],
    ['Pipeline', 'GitHub Actions', 'Runs on every pull request and on `main`'],
    ['Packaging', 'Docker Compose [5]', 'Starts the application and its database together'],
    ['Work management', 'Jira, GitHub Issues', 'One item per task, linked to its pull request']], 'Technology stack', [18, 32, 50]))
h2('2.4 Economic Feasibility')
add(p('The project caused **no licence or hosting costs**. All tools are free for a public repository, all libraries are open source, and the test environment runs on a laptop. The only cost is the working time of the team.'))
h2('2.5 Operational and Legal Feasibility')
add(p('In operation, the system needs one container for the application and one for the database. A smoke test and a health address show whether it runs.', 'Only synthetic accounts and rooms are used, so no **personal data** is processed. Availability never shows who holds a reservation, and passwords are stored only as salted hashes.', 'The release uses 100 third-party dependencies, 80 of them under the Apache 2.0 **licence**. The full list is in `docs/licences.md`.'))
h2('2.6 Schedule')
add(p(f'{tn()} compares the plan weeks with the dates on which the work was merged.'))
add(table([['Plan week', 'Merged', 'Work', 'Tests on `main`'],
    ['1', '13 December', 'Setup, pipeline, first requirements. SRL-01 to SRL-05: time slots, rooms, opening hours, accounts, lifecycle', '37'],
    ['2', '19 December', 'SRL-06 to SRL-10: booking, cancellation, availability, administrator view, delivery', '67'],
    ['3', '31 December', 'SRL-11 to SRL-15: quota, pages, laboratory approval, acceptance tests. Five TDD cycles', '104'],
    ['After', '1 January', 'Releases v0.2.0 and v1.0.0, rollback rehearsal, client meeting, project records', '104']], 'Plan and actual dates', [12, 16, 56, 16]))
add(p('By the calendar, the items of plan week 2 were merged on the last day of project week 1.'))

# ------------------------------------------------------------------ 3
h1('3. Requirements Engineering')
h2('3.1 Elicitation')
add(p('We used two complementary techniques. The first was **document analysis** of the course brief, Topic 1 [2], which gave the first candidate requirements. The second was an **interview with the client** on 1 January 2027 with five prepared questions, followed by a review of the rules and a walkthrough of the administrator page. For requirements engineering, the brief refers to Sommerville [1] and ISO/IEC/IEEE 29148 [3].'))
h2('3.2 User Requirements')
add(p(f'{tn()} lists what users must be able to do.'))
add(table(req('UR-01', 'UR-02', 'UR-03', 'UR-04', 'UR-05', 'UR-06'), 'User requirements', [10, 48, 30, 12]))
h2('3.3 Stakeholders')
add(p(f'{tn()} shows who has an interest in the system, and where these interests conflict.'))
add(table(rows('docs/srs/README.md', '| Role | Goal'), 'Stakeholders, goals and conflicts', [30, 24, 23, 23]))
h2('3.4 System Requirements')
h3('3.4.1 Time and Rooms')
add(p(f'{tn()} contains the rules about rooms, opening hours and time intervals.'))
add(table(req('SR-01', 'SR-02', 'SR-03', 'SR-04', 'SR-05', 'SR-06', 'SR-11'), 'Time and room requirements', [10, 48, 30, 12]))
h3('3.4.2 Access and Lifecycle')
add(p(f'{tn()} defines who may do what, and how a reservation changes its status.'))
add(table(req('SR-07', 'SR-08', 'SR-10', 'SR-12', 'SR-15'), 'Access and lifecycle requirements', [10, 48, 30, 12]))
h3('3.4.3 Booking Rules')
add(p(f'{tn()} contains the rules that every new reservation, cancellation and closure must respect.'))
add(table(req('SR-09', 'SR-13', 'SR-14', 'SR-16', 'SR-17', 'SR-18', 'SR-19', 'SR-20'), 'Booking rule requirements', [10, 48, 30, 12]))
h2('3.5 Non-Functional and Organizational Requirements')
add(p(f'{tn()} shows each quality requirement with its result.'))
add(table([['ID', 'Requirement', 'Result']] + [[f'**{i}**', R[i][0], x] for i, x in (('NFR-01', '**Met.** 39 ms in the pipeline'), ('NFR-02', '**Met.** Exactly 1 reservation'), ('NFR-03', '**Met.** 98.6 percent'), ('NFR-04', '**Checked by the team,** without timing. No problems found'), ('NFR-05', '**Met.** 12 seconds, images already downloaded'), ('OR-01', '**Met.** `main` accepts only approved changes'), ('OR-02', '**Met.** Runs on every pull request'))], 'Non-functional and organizational requirements with results', [11, 55, 34]))
h2('3.6 Requirements Validation')
h3('3.6.1 Client Meeting')
add(p('The meeting took place on 1 January 2027 with Ahmet Pehlivanlar as the client and Rafet for the team. The full record is in `docs/meetings/2027-01-01-client-meeting.md`.'))
add(table(rows('docs/meetings/2027-01-01-client-meeting.md', '| Question | Answer'), 'Interview answers', [24, 48, 28]))
add(table(rows('docs/meetings/2027-01-01-client-meeting.md', '| Rule | Requirement'), 'Review of the rules by the client', [25, 14, 19, 42]))
h3('3.6.2 Acceptance')
add(p('The client **accepted the product, with changes**. The daily work is quick, and the rules the client tried were enforced. For real use, the client asked for a safer way to close rooms and for reasons with rejections (10.4).'))
h3('3.6.3 Conflicts and Ambiguities')
add(p(f'{tn()} shows the open points we found and how they were resolved.'))
add(table([['Topic', 'Problem', 'Resolution'],
    ['Touching bookings', '"No overlapping bookings" does not say whether one may start when another ends', 'Allowed, by half-open intervals (SR-01). Confirmed by the client'],
    ['Cancellation time', 'Students want to cancel at any time. The administrator wants rooms back early', 'Students until 30 minutes before the start, administrators until the start (SR-19). Confirmed'],
    ['Closing a room', 'Cancel the existing reservations automatically, or keep them?', 'They stay (SR-12). Confirmed. The client also wants a warning before closing (CR-005)'],
    ['Pending requests', 'Does an undecided laboratory request block the slot?', 'Yes (SR-14), otherwise two students expect the same slot. Confirmed']], 'Conflict resolution', [18, 42, 40]))
h2('3.7 Requirement Changes')
add(p(f'{tn()} shows the three requirement changes of the project. All of them are implemented, tested and accepted by the client.'))
cl = rows('docs/change-log.md', '| ID | Request')
add(table([['ID', 'Change', 'Effect on implemented rules', 'Decision']] + [[r[0], r[1], r[5], r[6]] for r in cl[1:4]], 'Requirement changes', [10, 32, 34, 24]))
add(p('The changes were built by 31 December and confirmed in the client meeting on 1 January. New wishes from that meeting, CR-004 to CR-012, are listed in 10.4.'))

# ------------------------------------------------------------------ 4
h1('4. System Modeling (UML)')
h2('4.1 Use Case Diagram')
add(p(f'{fn()} shows the six use cases of the two actors. Every use case is specified below.'))
add(svg(USE_CASES, 'UML use case diagram'))
h3('4.1.1 Use Case Specifications')
def uc(n, name, actor, desc, pre, flow, alt, post):
    add(card([('Use case ID', f'UC-{n:02}'), ('Name', f'**{name}**'), ('Primary actor', actor), ('Description', desc), ('Precondition', pre), ('Main flow', flow), ('Alternative flow', alt), ('Postcondition', post)], f'Use case: {name}'))
uc(1, 'View availability', 'Student', 'The student looks for a free time of a room (UR-01).', 'The user is signed in.', ['The student chooses a room and a date.', 'The system reads the active reservations of that day.', 'The system shows the free periods between 08:00 and 22:00.'], 'For a past date, a full day or a closed room the list is empty.', 'Nothing is stored.')
uc(2, 'Reserve a room', 'Student', 'The student reserves a free room (UR-02).', 'The user is signed in.', ['The student enters room, date, start and end.', 'The system checks interval, opening hours and duration.', 'The system locks the room and checks that it is open.', 'The system checks quota, 14 days, quarter hours and one place at a time.', 'The system checks for an overlap and stores the reservation.', 'The page shows "Reservation confirmed."'], 'If a check fails, the system stores nothing and shows the reason, for example "The room is already reserved at that time." A laboratory is stored as pending, see UC-06.', 'One more active reservation, or nothing changed.')
uc(3, 'Cancel a reservation', 'Student, Administrator', 'A reservation is no longer needed (UR-03).', 'The reservation is pending or confirmed.', ['The user presses **Cancel** next to the reservation.', 'The system checks who is asking, the time and the status.', 'The system stores who cancelled and when.'], 'Another student is refused. From 30 minutes before the start, only an administrator can cancel. After the start, nobody can.', 'The reservation is cancelled and the room is free again.')
uc(4, 'View all reservations', 'Administrator', 'The administrator checks the reservations of a day (UR-04).', 'The user is signed in as an administrator.', ['The administrator chooses a date and, if wanted, a room.', 'The system lists the reservations in time order.'], 'A student is refused with HTTP 403.', 'Nothing is stored.')
uc(5, 'Close or reopen a room', 'Administrator', 'A room is out of use (UR-04).', 'The user is signed in as an administrator.', ['The administrator presses **Close** next to the room.', 'The system checks that no reservation is running there.', 'The system closes the room for new reservations.'], 'If a reservation is running, closing is refused. Existing later reservations stay.', 'The room is closed, or open again after **Reopen**.')
uc(6, 'Decide a laboratory request', 'Administrator', 'Laboratories need preparation and supervision (UR-06).', 'A laboratory request is pending.', ['The administrator sees the waiting requests.', 'The administrator presses **Approve** or **Reject**.', 'The system stores the decision, who made it and when.'], 'If the request was already decided or cancelled, the system refuses the second decision.', 'The request is confirmed, or rejected and the slot is free again.')
h2('4.2 Class Diagram')
add(p(f'{fn()} shows the main classes and how the booking rules are connected to the booking service.'))
add(diagram('''classDiagram
    class Room {
        name
        category
        capacity
        active
        close()
        reopen()
    }
    class Reservation {
        startsAt
        endsAt
        status
        cancelledBy, cancelledAt
        decidedBy, decidedAt
        approve(by, now)
        reject(by, now)
        cancel(by, now)
    }
    class AppUser {
        username
        displayName
        passwordHash
        role
    }
    class TimeSlot {
        start
        end
        overlaps(other)
    }
    class BookingService {
        book(roomId, username, slot)
    }
    class BookingRule {
        <<interface>>
        check(room, username, slot)
    }
    class StudentQuotaRule
    class BookingHorizonRule
    class QuarterHourGridRule
    class OnePlaceAtATimeRule
    Room "1" --> "0..*" Reservation : is reserved by
    AppUser "1" --> "0..*" Reservation : owns
    BookingService ..> Reservation : creates
    BookingService --> BookingRule : applies all
    BookingRule ..> TimeSlot : checks
    BookingRule <|.. StudentQuotaRule
    BookingRule <|.. BookingHorizonRule
    BookingRule <|.. QuarterHourGridRule
    BookingRule <|.. OnePlaceAtATimeRule''', 'Core domain and booking rules'))
add(p('**Room.** A room has a category, study room or laboratory. The category decides whether an approval is needed.', '**Reservation.** A reservation controls its own status changes. Cancelled reservations are kept, so administrators can see who cancelled and when.', '**TimeSlot.** A time slot is a half-open interval with the overlap rule. Touching times do not overlap.', '**BookingRule.** Each later rule is its own class. Four rules were added in week 3 without changing the booking service for them.'))
h2('4.3 Sequence Diagrams')
h3('4.3.1 Two Students Request the Same Room')
add(diagram(mermaid('docs/srs/SRL-06-booking.md', 0), 'Two simultaneous requests, the second one is refused'))
add(p('This is the failure path. The first request locks the room row. The second one waits, then sees the stored reservation and is refused with `SLOT_TAKEN`. Exactly one reservation exists afterwards (SR-09, NFR-02).'))
h3('4.3.2 Laboratory Request and Decision')
add(diagram(mermaid('docs/srs/SRL-13-laboratory-approval.md', 1), 'Laboratory request, approval, rejection and a late decision'))
h2('4.4 State Diagram')
add(p(f'{fn()} shows every status a reservation can have and what changes it.'))
add(diagram(mermaid('docs/srs/SRL-13-laboratory-approval.md', 0), 'Lifecycle of a reservation', 'low'))
add(p('**How it changed.** The first version had only Confirmed and Cancelled. Pending and Rejected came with the laboratory approval (CR-002). With CR-003, a student can cancel only until 30 minutes before the start.'))

# ------------------------------------------------------------------ 5
h1('5. Architectural Design')
h2('5.1 Layers')
add(p(f'{fn()} shows the path of a request through the application. {tn()} explains what each layer is responsible for.'))
add(svg(LAYERS, 'Layers of the application'))
add(table([['Layer', 'Responsibility', 'Examples'],
    ['Pages', 'Show data and the messages of the server. They contain no rule', '`index.html`, `admin.html`'],
    ['Controllers', 'Translate HTTP to service calls', '`BookingController`, `AdminController`'],
    ['Services', 'Rules and transactions', '`BookingService`, `CancellationService`, `ApprovalService`'],
    ['Entities and values', 'Status changes and interval logic', '`Reservation`, `Room`, `TimeSlot`'],
    ['Repositories', 'Database access and row locks', '`RoomRepository`, `ReservationRepository`']], 'Responsibilities', [22, 40, 38]))
h2('5.2 Decisions and Trade-offs')
add(p(f'{tn()} shows our main decisions with their reasons and their price.'))
add(table([['Decision', 'Reason', 'Trade-off'],
    ['Lock the room row while booking', 'Works on H2 and PostgreSQL, and also covers rules that count', 'Bookings of one room wait for each other'],
    ['Rules only on the server', 'One place to test, and the pages cannot bypass a rule', 'The user sees a broken rule only after sending'],
    ['One application, packages by feature', 'Five people can work side by side', 'Cannot be scaled in parts, which nobody needs'],
    ['Later booking rules as separate classes', 'New rules do not change the booking service', 'The order of these rules is not fixed']], 'Architecture decisions', [30, 40, 30]))
add(p('For simultaneous bookings we compared three options. A database exclusion constraint is the strongest guarantee, but works only on PostgreSQL, so our tests could not use H2. A check without a lock is the simplest, but two requests can both see a free room. We chose the room lock.'))
h2('5.3 Interfaces')
add(p(f'The pages use the JSON interface in {tn()}. Every refusal has a stable code and a message.'))
add(table([['Request', 'Purpose', 'Who'],
    ['`GET /api/me`', 'Signed-in user and role', 'All'], ['`GET /api/rooms`', 'Rooms, optionally by category', 'All'], ['`GET /api/rooms/{id}/availability`', 'Free periods of a day', 'All'], ['`POST /api/reservations`', 'Reserve a room', 'All'], ['`GET /api/reservations/mine`', 'Own reservations', 'All'], ['`POST /api/reservations/{id}/cancel`', 'Cancel', 'Owner, administrator'], ['`GET /api/admin/reservations`', 'Reservations of a day', 'Administrator'], ['`POST /api/admin/rooms/{id}/close`, `/reopen`', 'Close or reopen a room', 'Administrator'], ['`GET /api/admin/approvals`', 'Waiting laboratory requests', 'Administrator'], ['`POST /api/admin/approvals/{id}/approve`, `/reject`', 'Decide a request', 'Administrator']], 'JSON interface', [50, 30, 20]))
h2('5.4 Database Design')
add(p(f'{fn()} shows the three tables of the database. The data dictionary below describes every column.'))
add(diagram('''erDiagram
    ROOMS ||--o{ RESERVATIONS : "is reserved by"
    APP_USERS ||--o{ RESERVATIONS : owns
    ROOMS {
        bigint id PK
        varchar name UK
        varchar category
        integer capacity
        boolean active
    }
    APP_USERS {
        varchar username PK
        varchar display_name
        varchar password_hash
        varchar role
    }
    RESERVATIONS {
        bigint id PK
        bigint room_id FK
        varchar username FK
        timestamp starts_at
        timestamp ends_at
        varchar status
        timestamp created_at
        varchar cancelled_by
        timestamp cancelled_at
        varchar decided_by
        timestamp decided_at
        bigint version
    }''', 'Entity relationship diagram'))
h3('5.4.1 Data Dictionary')
W = [22, 20, 24, 34]
add(table([['Column', 'Type', 'Constraints', 'Description'], ['id', 'BIGINT', 'PK, identity', 'Number of the room'], ['name', 'VARCHAR(80)', 'Not null, unique', 'Name shown to users'], ['category', 'VARCHAR(20)', 'Not null', 'STUDY_ROOM or LABORATORY'], ['capacity', 'INTEGER', 'Not null, above 0', 'Number of seats'], ['active', 'BOOLEAN', 'Not null, default true', 'False when the room is closed']], 'Table rooms', W, 'left'))
add(table([['Column', 'Type', 'Constraints', 'Description'], ['username', 'VARCHAR(40)', 'PK', 'Sign-in name'], ['display_name', 'VARCHAR(80)', 'Not null', 'Name shown on the page'], ['password_hash', 'VARCHAR(120)', 'Not null', 'Salted hash, never the password'], ['role', 'VARCHAR(20)', 'Not null', 'STUDENT or ADMIN']], 'Table app_users', W, 'left'))
add(table([['Column', 'Type', 'Constraints', 'Description'], ['id', 'BIGINT', 'PK, identity', 'Number of the reservation'], ['room_id', 'BIGINT', 'FK, not null', 'Reserved room'], ['username', 'VARCHAR(40)', 'FK, not null', 'Owner'], ['starts_at, ends_at', 'TIMESTAMP', 'Not null, end after start', 'Reserved time'], ['status', 'VARCHAR(20)', 'Not null', 'PENDING, CONFIRMED, REJECTED or CANCELLED'], ['created_at', 'TIMESTAMP', 'Not null', 'When it was requested'], ['cancelled_by, cancelled_at', 'VARCHAR(40), TIMESTAMP', 'Optional', 'Who cancelled, and when'], ['decided_by, decided_at', 'VARCHAR(40), TIMESTAMP', 'Optional', 'Who approved or rejected, and when'], ['version', 'BIGINT', 'Not null, default 0', 'Detects simultaneous changes']], 'Table reservations', W, 'left'))
h2('5.5 User Interface')
h3('5.5.1 Sign-in')
add(p(f'Every page needs a sign-in ({fn()}).'))
add(figure('app-login', 'Sign-in page', 'mid'))
h3('5.5.2 Student Page')
add(p(f'{fn()} shows the free times of the chosen room and day, the reservation form and the student\'s own reservations. {fn(2)} shows how the page explains a refused request.'))
add(figure('app-student', 'Student page with a confirmed and a pending reservation', 'short'))
add(figure('app-refused', 'A refused request: the student already has another room at that time (SR-18)', 'short'))
h3('5.5.3 Administrator Page')
add(p(f'The administrator page ({fn()}) has three parts: waiting laboratory requests, the reservations of a day and the rooms.'))
add(figure('app-admin', 'Administrator page', 'tall'))

# ------------------------------------------------------------------ 6
h1('6. Test Planning and Results')
h2('6.1 Test Strategy')
add(p(f'The tests use JUnit [4] and work on four levels, shown in {tn()}.'))
add(table(rows('docs/testing.md', '| Level | What it checks'), 'Levels of testing', [18, 45, 37]))
h2('6.2 Results')
add(p(f'{tn()} shows the results of the release that is assessed.'))
add(table([['Measure', 'Result'], ['Automated tests', '104, no failures, in 24 test classes'], ['Line coverage', '98.6 percent (343 of 348 lines)'], ['Branch coverage', '93.8 percent'], ['Scope', 'All code except the start class, which contains no rule']], 'Test results of v1.0.0', [32, 68]))
h2('6.3 Requirement Traceability Matrix')
add(p(f'{tn()} links every requirement to its work item, its test and its result.'))
ov = {}
for r in rows('docs/srs/README.md', '| ID | Short form')[1:]:
    for i in r[0].split(', '): ov[i] = r
def result(i):
    if i == 'NFR-04': return 'Checked'
    return 'Met' if i[0] in 'NO' else 'Pass'
order = [f'UR-0{n}' for n in range(1, 7)] + [f'SR-{n:02}' for n in range(1, 21)] + [f'NFR-0{n}' for n in range(1, 6)] + ['OR-01', 'OR-02']
add(table([['ID', 'Requirement', 'Work item', 'Verified by', 'Result']] + [[f'**{i}**', ov[i][1], ov[i][2], re.sub(r'; refusal in.*?\)', '', R[i][3]).replace(' (SRL-06)', '').replace(' and the usability check', ''), result(i)] for i in order], 'Traceability from requirement to test', [10, 31, 17, 30, 12], 'small'))
h2('6.4 Test-Driven Development')
add(p('Every member owns one rule that was written test first. The pull request was opened before this work, so the pipeline recorded the failing test. The Red and Green commits stay in the history, because we merge without squashing.'))
runs = {'Rafet': '52965396169', 'Mert': '52970466552', 'Ahmet': '52972467349', 'Tarık': '52974662096', 'Sencer': '52976127943'}
for r in rows('docs/testing.md', '| Member | Work item and rule')[1:]:
    add(card([('Member', f'**{r[0]}**'), ('Work item and rule', r[1]), ('Red commit', f'{r[2]}, [failed run]({REPO}/actions/runs/{runs[r[0]]})'), ('Failure output', r[3]), ('Why it showed missing behavior', r[4]), ('Green commit', r[5]), ('Refactoring', r[6])], f'TDD cycle: {r[1].split(", ", 1)[1]}'))
add(p('**Limitation.** The other features came from prepared patches that contain code and tests together. They are tested, but they are not evidence of test-first work. Details are in `docs/testing.md`.'))
h2('6.5 Selected Test Cases')
add(p(f'The following six cases cover the most important rules. All of them run automatically.'))
def tc(n, name, rq, data, steps, exp, test):
    add(card([('Test case ID', f'TC-{n:02}'), ('Scenario', f'**{name}**'), ('Requirement', rq), ('Test data', data), ('Steps', steps), ('Expected result', exp), ('Automated in', test), ('Status', '**PASS**')], f'Test case: {name}'))
tc(1, 'Overlap is refused, neighbours are accepted', 'SR-01, SR-02', 'Room A is reserved from 10:00 to 11:00', ['Request 10:30–11:30.', 'Request 11:00–12:00.'], 'The first request is refused with `SLOT_TAKEN` and the existing reservation is unchanged. The second one is stored.', '`BookingServiceTest`')
tc(2, 'Simultaneous requests', 'SR-09, NFR-02', '20 requests for the same room and time', ['Start all requests together.', 'Count the stored reservations.'], 'Exactly one reservation is stored.', '`ConcurrentBookingTest`')
tc(3, 'Student quota', 'SR-13', 'A student with 2 active reservations', ['Reserve a third room.', 'Reserve a fourth room.'], 'The third is accepted. The fourth is refused with `QUOTA_REACHED` and nothing is stored.', '`StudentQuotaTest`')
tc(4, 'Authority to cancel', 'SR-07, SR-10', 'A reservation of Student 1', ['Student 2 tries to cancel it.', 'The administrator cancels it.'], 'The first attempt is refused with HTTP 403. The second one succeeds.', '`CancellationTest`, `AcceptanceTest`')
tc(5, 'Laboratory approval', 'SR-08, SR-14', 'A free laboratory', ['A student requests it.', 'Another student requests the same time.', 'The administrator rejects the first request.'], 'The first request is pending and blocks the slot. After the rejection, the slot is free.', '`BookingServiceTest`, `ApprovalTest`')
tc(6, 'Main workflow over HTTP', 'UR-01, UR-02, UR-03', 'A running server and two students', ['Student 1 reserves a room.', 'Student 2 is refused for the same time.', 'Student 1 cancels.', 'Student 2 reserves the room.'], 'Every step behaves as described. The tests sign in through the login form.', '`AcceptanceTest`')
h2('6.6 Changed Rules and Regression')
add(p(f'Two rule changes made earlier tests obsolete. {tn()} shows which tests were replaced, and why.'))
add(table([['Change', 'Old test', 'New test', 'Why it was replaced'],
    ['CR-002, laboratory approval', '`confirmsALaboratoryImmediately`', '`aLaboratoryWaitsForApprovalButHoldsTheSlot`', 'A laboratory is no longer confirmed at once'],
    ['CR-003, late cancellation', '`cancellationEndsExactlyAtTheStart`', '`anAdministratorCanCancelUntilExactlyTheStart`', 'It expected a student to cancel one minute before the start']], 'Tests replaced on purpose', [20, 27, 27, 26], 'small'))
add(p('After each change, the complete test suite passed again in the pipeline.'))
h2('6.7 Fault Injection')
add(p('On 19 December, Mert removed the room lock in a separate copy. `ConcurrentBookingTest` noticed it at once: `Expected size: 1 but was: 10`. Ten requests were booked instead of one. With the lock restored, the test passed again. This shows that the test is sensitive to the most important rule of the system.'))
h2('6.8 Scope of Our Tests')
add(p('The behavior of the **pages** is checked by hand. Only the server rules behind them are tested automatically. **Performance** was measured with H2 on one machine, so the speed with PostgreSQL over a network can be different.'))

# ------------------------------------------------------------------ 7
h1('7. Continuous Integration, Delivery and Operation')
h2('7.1 Pipeline')
add(p('The pipeline has three stages. The **build** compiles the code, runs all tests and checks the coverage. Its reports are published even when a test fails. The **deployment to the test environment** starts only after a successful build: the pipeline builds the image for this exact commit, starts it with PostgreSQL and runs the smoke test. A **release** is started by a version tag. It runs all tests again, publishes the image and creates the GitHub release with the runnable file.'))
add(table([['Measure, until 1 January 2027', 'Result'], ['CI runs', '64'], ['Passed', '59'], ['Failed', '5, all of them planned Red commits'], ['Runs on `main`', '22, all passed'], ['Release runs', '2, both passed']], 'Pipeline history', [50, 50]))
h2('7.2 A Failed Run and Its Correction')
add(p('The Red commit `82104e0` added a test for the 14-day limit before the rule existed. The build failed and the deployment step did not run. The Green commit `f494bca` added the rule, and both steps passed. This is a planned failure. We had no unplanned one.'))
add(figure('ci-red', 'Failed run of the Red commit 82104e0: deployment was skipped', 'half'))
add(figure('ci-green', 'Passing run of the Green commit f494bca', 'half'))
h2('7.3 Releases')
add(p(f'Two versions were released ({tn()}). {fn()} shows the final release on GitHub.'))
add(table([['Release', 'Commit', 'Content'], ['v0.2.0', '`d656cdb`', 'Main workflow without pages, before the requirement changes'], ['v1.0.0', '`ef7e64d`', 'Complete product. This is the version for the final assessment']], 'Releases', [18, 20, 62]))
add(figure('release', 'Release v1.0.0 on GitHub', 'rel'))
h2('7.4 Rollback Rehearsal')
add(p(f'Ahmet went back from v1.0.0 to v0.2.0 to test the recovery ({tn()}).'))
rb = rows('docs/operations/release-and-rollback.md', '| Date | From')
add(table(rb, 'Rollback rehearsal'))
add(p('The rollback took **12 seconds**. The target is 5 minutes. The images were already downloaded.',
      '**Data compatibility.** Migration V5 only adds columns, so the older release can still run on the newer database. It does not know the statuses Pending and Rejected, though. Before a rollback, pending requests therefore have to be cancelled. If rejected ones exist, the backup from before the upgrade has to be restored, which loses everything stored since then. The backup and restore commands were tried separately on a local PostgreSQL container (pull request 29).'))
h2('7.5 Setup by Another Person')
add(p('Ahmet wrote the setup guide. Rafet started the application on another computer with the steps for running it without Docker, and used it without problems. Nothing in the guide had to be changed.'))

# ------------------------------------------------------------------ 8
h1('8. Risk and Defect Management')
h2('8.1 Risks')
add(p(f'{tn()} shows the risks from the project proposal and what became of them.'))
add(table([['Risk', 'Owner', 'Likelihood', 'Impact', 'Mitigation', 'Outcome'],
    ['Two bookings for one slot', 'Rafet', 'Medium', 'High', 'Room lock and concurrency test', 'Did not happen. Fault injection shows the test works'],
    ['Nobody plays the client in time', 'Tarık', 'Medium', 'High', 'Agree on a person and a weekly time', '**Happened.** The first meeting was on 1 January, not in week 1'],
    ['Members cannot explain their code', 'Everyone', 'High', 'High', 'Defense question for each item, own TDD cycle per member', 'Open until the individual defense'],
    ['A late item blocks the next week', 'Mert', 'Medium', 'Medium', 'Work-in-progress limits', 'Did not happen'],
    ['The deployment works only on one computer', 'Ahmet', 'Medium', 'Medium', 'Independent setup attempt', 'Did not happen']], 'Risks and what became of them', [21, 11, 12, 10, 22, 24], 'small'))
h2('8.2 Defects')
add(p(f'{tn()} lists the defects we found. E-1 is an exercise, not a real defect.'))
df = rows('docs/evidence-index.md', '| ID | ')
for d in df[1:]:
    d[6] = d[6].replace('Deferred. A booking', 'Open. A booking').replace('Not corrected in code. The guide says', 'The guide says')
add(table([['ID', 'Symptom', 'Found', 'Cause and type', 'Severity', 'Correction']] + [[r[0], r[1], r[2], r[4], r[5], r[6]] for r in df[1:]], 'Defects and one exercise', [7, 25, 16, 21, 10, 21], 'small'))
add(p('**What we learned.** D-1 and D-2 had the same cause on two pages and were found by hand, so page errors are the weakest part of our automated checks. Two corrections became rules: tests for time-dependent rules use the fixed clock (D-5), and every upgrade starts with a backup (D-3).'))

# ------------------------------------------------------------------ 9
h1('9. Project Management')
h2('9.1 Kanban Workflow')
add(p(f'{tn()} shows the steps of our workflow and when an item may move on.'))
add(table(rows('docs/kanban.md', '| Column | Limit'), 'Workflow, limits and rules', [15, 10, 38, 37]))
add(p('**Definition of Done:** acceptance criteria met, tests and pipeline green, reviewed by another member, documentation updated, no open critical defect, and the owner can explain the change.'))
h2('9.2 Flow Measures')
add(p('Cycle time runs from opening a pull request to merging it. Work done before the pull request was opened is not included, so the real times are longer, above all in week 1.'))
kt = rows('docs/kanban.md', '| Item | Opened')
prs = {re.search(r'SRL-\d\d', r[0]).group(): (int(re.search(r'/pull/(\d+)', r[0]).group(1)), *r[1:]) for r in kt[1:]}
add(table(rows('docs/kanban.md', '| Week | Throughput'), 'Flow measures per calendar week'))
add(table(kt, 'Cycle time of every work item', [25, 25, 25, 25], 'small'))
h2('9.3 Bottleneck and Improvements')
add(p(f'{tn()} shows two improvements with numbers from before and after.'))
add(table([['', 'Before', 'Action', 'After'],
    ['**Bottleneck and improvement 1**', 'SRL-01 to SRL-05 were opened within 31 minutes and waited for review together. Five open items broke our limit of three. Average: 3.0 hours', 'An item is merged before the next pull request is opened', 'One open item at a time. Average: 0.2 hours'],
    ['**Improvement 2**', 'The pipeline runs only on pull requests, so an earlier failing test left no record. Recorded Red runs: 0', 'The pull request is opened before the test-first work', 'Recorded Red runs: 5, one per member']], 'Process improvements', [20, 34, 24, 22]))
add(p('The sample is small: five items before and ten after.'))
h2('9.4 Execution and Tracking')
add(p('The pictures show our work items in Jira. The existing items were imported when the team switched to Jira.'))
h3('9.4.1 Plan Week 1: Basic Rules')
add(p('Goal: a working repository, pipeline and the rules everything else depends on. Result: time slots, rooms, opening hours, accounts and the reservation lifecycle, with 37 tests.'))
add(jira('jira-week-1', 'Work items of plan week 1 in Jira', 'Jira list or board, filtered by the label week-1'))
h3('9.4.2 Plan Week 2: Usable Workflow')
add(p('Goal: join the rules into a workflow. Result: booking, cancellation, availability, administrator view and the first test deployment, with 67 tests.'))
add(jira('jira-week-2', 'Work items of plan week 2 in Jira', 'Jira list or board, filtered by the label week-2'))
h3('9.4.3 Plan Week 3: Pages and Requirement Changes')
add(p('Goal: a complete product. Result: both pages, quota, laboratory approval, acceptance tests and five TDD cycles, with 104 tests.'))
add(jira('jira-week-3', 'Work items of plan week 3 in Jira', 'Jira list or board, filtered by the label week-3'))
h3('9.4.4 Closure')
add(p('All 15 work items and the four documentation items are done.'))
add(jira('jira-board', 'Jira board at the end of the project', 'The whole Jira board with all columns'))
add(jira('jira-item', 'Work item SRL-11 in Jira, with its assignee and acceptance criteria', 'One opened item'))
h2('9.5 Contributions')
ct = rows('docs/evidence-index.md', '| Member | Requirements')
for r in ct[1:]:
    add(card([(k, v) for k, v in zip(ct[0][1:], r[1:])], f'Contribution of {r[0]}'))
add(p('**Weak point.** Reviews were uneven. Rafet approved 10 of the 15 work items, and most review comments are one short sentence. A better review names what was checked.'))

# ------------------------------------------------------------------ 10
h1('10. Conclusion')
h2('10.1 Result')
add(p('All 15 planned work items are merged and released as v1.0.0. Students can see free times, reserve and cancel. Administrators can see all reservations, decide laboratory requests and close rooms. All 104 tests pass, and the client accepted the product with changes.'))
h2('10.2 Deviations and Limitations')
add(p('**Deviations from the plan.** The client meeting was planned for week 1 and took place on 1 January. The three requirement changes were therefore built before the client confirmed them. Nothing had to be undone.',
      '**Limitations.** A room closes without a warning, so the administrator has to check its reservations first. A rejection carries no reason, so the student has to ask. An undecided laboratory request keeps its slot occupied until somebody decides or cancels it. The pages have no automated tests, so an error there can be noticed late. The 3-minute target of NFR-04 was checked without timing, so we cannot state how long a new user needs.'))
h2('10.3 What We Learned')
add(p('**Small items flow faster.** Merging one item before opening the next reduced the waiting time clearly.', '**Talk to the client early.** One short meeting brought up one defect and nine new requests.', '**Open the pull request first.** Only then does the pipeline keep the failing test as evidence.', '**A test must be able to fail.** Removing the lock proved that the concurrency test protects the rule.'))
h2('10.4 Next Version')
add(p('The client meeting gave clear directions for a next version. The first step is a safer way to close rooms: today a room closes at once, without a warning about existing reservations (CR-005). The second is a reason for every rejection and closure (CR-007). The client asked for both before real use.',
      'Further wishes are a message from students who come too late to cancel (CR-004), an emergency closure (CR-006), the expiry of undecided requests (CR-008), separate limits for laboratories (CR-009), rules for no-shows (CR-010), a minimum booking length (CR-011) and more details on the administrator page (CR-012). Free times of the current day should also start on a quarter hour (D-6), and the pages should get automated tests.'))

# ------------------------------------------------------------------ 11
h1('11. References')
add(refs('Sommerville, I. *Software Engineering*, chapter 4: Requirements Engineering.'.replace('*', ''), 'Software Engineering Semester Project: Process Management, Requirements Engineering and DevOps. Course brief, fall 2026.', 'ISO/IEC/IEEE 29148:2018, Requirements engineering. https://www.iso.org/standard/72089.html', 'JUnit User Guide. https://docs.junit.org/current/user-guide/', 'Docker concepts. https://docs.docker.com/get-started/', f'Project repository. [{REPO}]({REPO})'))
add('<div style="break-before:page"></div>')
h2('11.1 Evidence Index')
add(p('The links lead to the public repository. The Jira board opens only for invited accounts, so this report also shows pictures of it. The program code on `main` is the same as in the assessed release.'))
def doc(path, label=None): return f'[{label or path}]({REPO}/{"blob" if path.endswith((".md", ".yml", ".csv")) else "tree"}/main/{path})'
add(table([['Evidence', 'Link', 'In this report'],
    ['Repository', f'[protagonist9/room-reservation]({REPO})', ''],
    ['Work items and board', f"[GitHub issues]({REPO}/issues?q=is%3Aissue), [Jira board](https://rafettaskindev.atlassian.net/jira/software/projects/RES/boards/2), {doc('docs/jira/work-items.csv', 'Jira export')}", '9.1, 9.2, 9.4'],
    ['Requirements (SRS)', doc('docs/srs/README.md'), 'Chapter 3'],
    ['Diagrams', doc('docs/srs'), 'Chapter 4'],
    ['Decision records', f"{doc('docs/srs/SRL-06-booking.md')}, {doc('docs/srs/README.md', 'architecture')}", '5.2'],
    ['Client feedback and acceptance', doc('docs/meetings/2027-01-01-client-meeting.md'), '3.6'],
    ['Requirement changes', doc('docs/change-log.md'), '3.7'],
    ['TDD examples and fault injection', doc('docs/testing.md'), '6.4, 6.7'],
    ['Test and coverage reports', f'[Attached to every pipeline run]({REPO}/actions/runs/52965784696)', '6.2'],
    ['CI history', f"[Actions]({REPO}/actions), {doc('.github/workflows/ci.yml')}", '7.1, 7.2'],
    ['Deployment instructions', doc('docs/operations/deployment.md'), '7.5'],
    ['Release and rollback', doc('docs/operations/release-and-rollback.md'), '7.3, 7.4'],
    ['Flow measures and improvements', doc('docs/kanban.md'), '9.2, 9.3'],
    ['Defects and contributions', doc('docs/evidence-index.md'), '8.2, 9.5'],
    ['User guide', doc('docs/user-guide.md'), 'Appendix A'],
    ['Third-party licences', doc('docs/licences.md'), '2.5'],
    ['Assessed release', f'[v1.0.0]({REPO}/releases/tag/v1.0.0), commit [ef7e64d]({REPO}/commit/ef7e64d)', '7.3']], 'Evidence index', [36, 47, 17], 'small'))

# ------------------------------------------------------------------ appendix
h1('Appendix A. Quick-Start Guide')
add(ol('Install JDK 21 or newer and get the repository.', 'Run `./mvnw spring-boot:run`, on Windows `.\\mvnw.cmd spring-boot:run`.', 'Open http://localhost:8080.', 'Sign in as `student1`, `student2` or `admin` with the password `demo-pass`. The accounts are synthetic.', 'As a student, choose a room and a date, enter the times and press **Reserve**.', 'As the administrator, follow the link **Administration**.'))
add(p('The data is kept in memory and is empty again after a restart. The setup with Docker and PostgreSQL is described in `docs/operations/deployment.md`.'))
add('<div style="break-before:page"></div>')
h1('Appendix B. Pull Requests of the 15 Work Items')
add(p('Every work item was merged through its own pull request, with a passing pipeline and the approval of another member. The pictures were taken from the public GitHub pages on 1 January 2027, in the order of the work items.'))
who = {'SRL-01': ('Rafet', 'Tarık'), 'SRL-02': ('Tarık', 'Sencer'), 'SRL-03': ('Mert', 'Rafet'), 'SRL-04': ('Sencer', 'Ahmet'), 'SRL-05': ('Ahmet', 'Rafet'), 'SRL-06': ('Rafet', 'Mert'), 'SRL-07': ('Tarık', 'Rafet'), 'SRL-08': ('Mert', 'Rafet'), 'SRL-09': ('Sencer', 'Rafet'), 'SRL-10': ('Ahmet', 'Rafet'), 'SRL-11': ('Rafet', 'Mert'), 'SRL-12': ('Tarık', 'Rafet'), 'SRL-13': ('Mert', 'Rafet'), 'SRL-14': ('Sencer', 'Rafet'), 'SRL-15': ('Ahmet', 'Mert, Rafet')}
title = {'SRL-01': 'Time slots and overlap rule', 'SRL-02': 'Room catalogue', 'SRL-03': 'Opening hours and maximum duration', 'SRL-04': 'Accounts and roles', 'SRL-05': 'Reservation lifecycle', 'SRL-06': 'Reserve a room, safe under simultaneous requests', 'SRL-07': 'My reservations and cancellation', 'SRL-08': 'Availability', 'SRL-09': 'Administrator view', 'SRL-10': 'Container, test deployment and release pipeline', 'SRL-11': 'Student booking quota (CR-001)', 'SRL-12': 'Student web page', 'SRL-13': 'Laboratory approval (CR-002)', 'SRL-14': 'Administrator web page', 'SRL-15': 'Acceptance tests, performance check and rollback guide'}
add(table([['Item', 'Title', 'Pull request', 'Owner', 'Approved by', 'Merged']] + [[k, title[k], f'[{prs[k][0]}]({REPO}/pull/{prs[k][0]})', *who[k], prs[k][2]] for k in sorted(prs)], 'Pull requests', [9, 36, 11, 11, 15, 18], 'small'))
for k in sorted(prs):
    n, opened, merged, minutes = prs[k]
    add(f'<section class="shot"><h2>{k} {html.escape(title[k])}</h2>{p(f"Owner: **{who[k][0]}**. Approved by: **{who[k][1]}**. Opened {opened}, merged {merged}.")}{figure(f"pr-{n}", f"Pull request {n}, {k}")}</section>')

# ------------------------------------------------------------------ page
TEAM = [('230315086', 'Rafet TAŞKIN'), ('220315049', 'Ahmet Alp ÖZDEMİR'), ('220315044', 'Mert YÜKSEL'), ('230315088', 'Tarık BOZĞAN'), ('220315046', 'Sencer DEDE')]
COVER = ('<div class="cover"><img src="images/logo.png"><div class="head">FACULTY OF ENGINEERING AND NATURAL SCIENCES<br>DEPARTMENT OF COMPUTER ENGINEERING<br>CSE4123 SOFTWARE ENGINEERING</div><div>TERM PROJECT FINAL REPORT</div>'
    '<div class="title">Study Room and Laboratory Reservation</div><div>PROJECT TEAM (1<sup>st</sup> Ed.):</div><div class="team">'
    + '<br>'.join(f'{i}&nbsp; {n}' for i, n in TEAM) + '</div><div class="year">2026-2027 FALL</div></div>')
CSS = '''@page{size:A4;margin:25.4mm 25mm 25mm}*{box-sizing:border-box}body{font:11pt/14.5pt Arial,sans-serif;margin:0;color:#000}
h1{font-size:13pt;line-height:16pt;text-transform:uppercase;margin:17pt 0 6pt}h2{font-size:11.5pt;line-height:14pt;margin:12pt 0 5pt}h3{font-size:11pt;line-height:14pt;font-style:italic;margin:10pt 0 2pt}h1,h2,h3{break-after:avoid}
p{margin:0 0 6pt;text-align:justify;orphans:2;widows:2}ul,ol{margin:0 0 7pt;padding-left:26pt}li{margin-bottom:4pt;text-align:justify}a{color:#1f4e9e;text-decoration:none}code{font:.9em Consolas,monospace;overflow-wrap:anywhere}
table{width:100%;border-collapse:collapse;margin:8pt 0 12pt;font-size:9.5pt;line-height:11.4pt}caption{text-align:center;font-style:italic;padding-bottom:7pt;break-after:avoid}th,td{border:.5pt solid #8a94a6;padding:4.5pt 5pt;text-align:left;vertical-align:middle;overflow-wrap:break-word}td.mid{text-align:center}
th{background:#dbe5f7;text-align:center}tr{break-inside:avoid}thead{display:table-header-group;break-after:avoid}tbody tr:first-child,tbody tr:nth-child(2){break-before:avoid}table.small{font-size:9pt;line-height:10.8pt}table.card{break-inside:avoid}table.card th{width:24%;text-align:left}table.card ol{margin:0;padding-left:14pt}table.card li{margin:0;text-align:left}
figure{margin:8pt 0 11pt;text-align:center;break-inside:avoid}figure img{max-width:100%;max-height:200mm;border:.5pt solid #c3c9d4}figure.mid img{max-width:65%}figure.short img{max-height:66mm}figure.rel img{max-height:80mm}figure.half img{max-height:92mm}figure.tall img{max-height:150mm}figcaption{font-style:italic;font-size:9.5pt;line-height:12pt;margin-top:6pt}
.diagram pre{margin:0;text-align:center}.diagram pre p{text-align:center;margin:0}.diagram svg{max-width:100%!important;max-height:165mm}.diagram.low svg{max-height:95mm}.drawing svg{width:100%}.n{white-space:nowrap}p:has(+table),p:has(+figure){break-after:avoid}
.slot{border:1pt dashed #777;height:78mm}.shot{break-before:page}.shot h2{margin-top:0}.shot img{max-height:206mm}.refs p{font-size:10pt;line-height:13pt;text-align:left;padding-left:20pt;text-indent:-20pt}
.cover{text-align:center;font-size:14pt;line-height:20pt}.cover img{height:53mm;margin:5mm 0 8mm}.cover .head{font-size:15pt;line-height:23.5pt;font-weight:bold}.cover .title{font-size:15pt;font-weight:bold;margin:12mm 0 16mm}.cover .team{font-weight:bold;margin-top:3mm}.cover .year{margin-top:20mm}.cover sup{font-size:9pt;line-height:0}
.toc{break-before:page;break-after:page}.toc .t{font-size:13pt;font-weight:bold;margin-bottom:8pt}.toc a{display:flex;color:#000;font-size:10pt;line-height:13.6pt}.toc a i{flex:1;border-bottom:.8pt dotted #777;margin:0 4pt 3.5pt}.toc .l1{font-weight:bold;text-transform:uppercase;margin-top:4pt}.toc .l2{padding-left:14pt}'''


def page(pages):
    n = 0
    toc = []
    def mark(m):
        nonlocal n
        if m[1] == '3':
            return '<h3>' + re.sub(r'^[\d.]+ ', '', m[2]) + '</h3>'
        n += 1
        toc.append((n, m[1], m[2]))
        return f'<h{m[1]} id="s{n}">{m[2]}</h{m[1]}>'
    body = re.sub(r'<h([123])>(.*?)</h\1>', mark, ''.join(S))
    lines = ''.join(f'<a class="l{l}" href="#s{i}"><span>{t}</span><i></i><span>{pages.get(i, "00")}</span></a>' for i, l, t in toc)
    return f'''<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>Study Room and Laboratory Reservation, final report</title><style>{CSS}</style></head><body>{COVER}
<div class="toc"><div class="t">TABLE OF CONTENTS</div>{lines}</div>{body}
<script src="https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.min.js"></script><script>mermaid.initialize({{startOnLoad:false,theme:'base',themeVariables:{{fontFamily:'Arial',primaryColor:'#e8eefb',primaryBorderColor:'#3f6fc6',primaryTextColor:'#000',lineColor:'#444',actorBkg:'#e8eefb',actorBorder:'#3f6fc6',labelBoxBkgColor:'#dbe5f7',labelBoxBorderColor:'#3f6fc6',noteBkgColor:'#fff6dd',noteBorderColor:'#c9a227',edgeLabelBackground:'#fff',attributeBackgroundColorOdd:'#fff',attributeBackgroundColorEven:'#f3f6fd'}},securityLevel:'strict',flowchart:{{htmlLabels:true}},er:{{useMaxWidth:true}}}});
window.ready=mermaid.run().then(()=>document.fonts.ready).then(()=>'ok',e=>'mermaid: '+(e.message||e))</script></body></html>'''


async def main():
    import pymupdf
    out = os.path.join(HERE, '..', 'final-report.pdf')
    src = os.path.join(HERE, 'report.html')
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as prof:
        async with Chrome(9366, prof) as c:
            t = await c.tab()
            pages = {}
            for _ in range(2):
                with open(src, 'w', encoding='utf8') as f: f.write(page(pages))
                await t.go('file:///' + src.replace('\\', '/'), .3)
                print(await t.js('window.ready'), await t.js("[...document.images].filter(i=>!i.naturalWidth).map(i=>i.src)"))
                r = await t.call('Page.printToPDF', printBackground=True, preferCSSPageSize=True, generateDocumentOutline=True, generateTaggedPDF=True)
                data = base64.b64decode(r['data'])
                doc = pymupdf.open(stream=data, filetype='pdf')
                order = []
                for pg in doc:
                    order += [l['page'] for l in sorted((l for l in pg.get_links() if l['kind'] in (pymupdf.LINK_GOTO, pymupdf.LINK_NAMED) and l.get('page', -1) >= 0), key=lambda l: l['from'].y0)]
                new = {i + 1: n for i, n in enumerate(order)}
                print('toc entries', len(new), 'pages', len(doc))
                stable = new == pages
                pages = new
            with open(src, 'w', encoding='utf8') as f: f.write(page(pages))
            if not stable:
                await t.go('file:///' + src.replace('\\', '/'), .3); await t.js('window.ready')
                r = await t.call('Page.printToPDF', printBackground=True, preferCSSPageSize=True, generateDocumentOutline=True, generateTaggedPDF=True)
                data = base64.b64decode(r['data'])
            doc = pymupdf.open(stream=data, filetype='pdf')
            font = pymupdf.Font(fontfile='C:/Windows/Fonts/arial.ttf')
            for i in range(1, len(doc)):
                doc[i].wrap_contents()
                w = pymupdf.TextWriter(doc[i].rect)
                w.append((doc[i].rect.width / 2 - font.text_length(str(i), 9) / 2, 803), str(i), font, 9)
                w.write_text(doc[i])
            doc.subset_fonts()
            doc.save(out, garbage=3, deflate=True)
    os.remove(src)
    print('written', round(len(data) / 1e6, 1), 'MB')

asyncio.run(main())
