# User guide

Open http://localhost:8080 and sign in. The accounts are made up for the course project, all with the password `demo-pass`.

| Account | Role |
|---|---|
| `student1`, `student2` | Student |
| `admin` | Library administrator |

## Students

**Reserve a room.** Choose the room and the date. The page shows the free times of that day. Enter the start and the end, then press **Reserve**.

- Study rooms are confirmed at once (`CONFIRMED`).
- Laboratories wait for an administrator (`PENDING`). The time is kept for you until the decision, which turns the status into `CONFIRMED` or `REJECTED`.

**Cancel.** Press **Cancel** next to the reservation under "My reservations". In the last 30 minutes before the start, only an administrator can cancel.

**Rules for a reservation**

- Between 08:00 and 22:00, at most 3 hours.
- Start and end at :00, :15, :30 or :45.
- The start is at most 14 days from now.
- At most 3 active reservations. Waiting requests count, finished reservations do not.
- No two reservations at the same time in different rooms.

## Administrators

Sign in and follow the link **Administration**.

| Task | How |
|---|---|
| Decide a laboratory request | Press **Approve** or **Reject** in the first table. A decision is final |
| See the reservations of a day | Choose the date and, if you want, a room |
| Cancel a reservation | Press **Cancel** in its row. This is possible until it starts |
| Close or reopen a room | Press **Close** or **Reopen** under "Rooms" |

**Before you close a room,** look at its reservations. Closing stops new reservations but keeps the existing ones, and the page does not warn you about them. **Close** and **Cancel** act at once, without a question.

## Messages

| Message | What to do |
|---|---|
| The room is already reserved at that time. | Choose one of the free times |
| A reservation must start and end at :00, :15, :30 or :45. | Change the time. Today's free time can begin in between, for example at 18:28. Then start at 18:30 |
| Rooms are open from 08:00 to 22:00. | Choose a time within the opening hours |
| A reservation can last at most 180 minutes. | Make it shorter |
| The start time has already passed. | Choose a later time |
| The end must be after the start. | Correct the times |
| A reservation can start at most 14 days from now. | Choose an earlier date |
| You already hold 3 active reservations. Cancel one first. | Cancel one, or wait until one has ended |
| You already have a reservation in another room at that time. | Choose another time |
| This room is closed for reservations. | Choose another room |
| From 30 minutes before the start, only an administrator can cancel. | Ask an administrator |
| A reservation cannot be cancelled after it starts. | Nothing, it ends by itself |
| A reservation is running in this room. Close it after the reservation ends. | For administrators: wait until it ends |
