# SRL-12 Student page

| ID | Statement | Level / type | Source | Priority | Depends on | Verified by |
|---|---|---|---|---|---|---|
| UR-01, UR-02, UR-03 | See SRL-06, SRL-07 and SRL-08. This page makes them usable without API tools. | User / functional | Course brief, Topic 1 | Must | – | `StudentPageTest` and the usability check |
| NFR-04 | At least 4 of 5 students who have never seen the system shall reserve a given room and time, and then cancel it, within 3 minutes and without help. | System / non-functional (usability) | Team analysis | Should | UR-02, UR-03 | Usability session below |

## Usability session

Ask people outside the team. Give them the task, do not help, and write down what you see.

> Task: Reserve Study Room B tomorrow from 14:00 to 15:00. Then cancel it.

| Participant (no names) | Date | Minutes | Done without help | What confused them |
|---|---|---|---|---|
| | | | | |

## Decision: plain HTML and JavaScript

There are two small pages, so a front-end framework would add a second build and a second test setup without helping the booking rules. Rules stay on the server. The page only shows the server's message.

**Limitation.** Page behavior is checked by hand. The server rules behind it are tested automatically.
