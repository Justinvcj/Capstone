# PLAN — CollabSpace, day by day

**How to use:** each morning open `Day-NN.md`.
1. Do **"You do manually"** items marked *(before)*.
2. Tell your agent: **`execute Day N`**. It follows `CLAUDE.md` → reads the day file → builds → verifies → updates docs → commits.
3. Do the remaining **"You do manually"** items (demo, JIRA, screenshots, standup notes).
4. Read today's new section in **`LEARNING.md`** (the agent writes it every day): concepts in plain English, a code walk-through, viva Q&A, and a 10-minute exercise. The trainer *will* ask you to explain your code. If you can't explain a line, ask the agent to walk you through it before moving on.

Dates from the Excel are ignored. Day numbers follow the Excel's 26 training days.

| Day | Course topic | Capstone work | Tag |
|---|---|---|---|
| [01](Day-01.md) | Algorithms, DS basics, sort, search | Repo + skeleton + 5 DSA labs + complexity note | |
| [02](Day-02.md) | Trees, hashing, graphs, sliding window | Problem framing: statement, entities, DS decision table + 3 labs | |
| [03](Day-03.md) | Agile, Scrum, user stories | Product vision, backlog, stories + AC, DoR/DoD, points, JIRA | |
| [04](Day-04.md) | Scrum simulation, DevOps | Sprint 1 backlog + goal, impediment log, retro | |
| [05](Day-05.md) | DB intro, normalization, DDL, DML | ER diagram, schema, seed data | |
| [06](Day-06.md) | DML, joins | Reports + constraint verification | |
| [07](Day-07.md) | Joins, subqueries | Advanced reports | |
| [08](Day-08.md) | Window functions, transactions | Ranked reports, transaction scripts + rollback evidence | |
| [09](Day-09.md) | Views, procedures, functions, cursors | Views, procedures, function, cursor sweep | |
| [10](Day-10.md) | Triggers | Triggers, run-all script, Sprint 1 review | `sprint-1` |
| [11](Day-11.md) | MySQL coding challenge | Buffer / catch-up | |
| [12](Day-12.md) | Java intro, control statements | Maven project, packages, menu skeleton | |
| [13](Day-13.md) | Arrays, OOP, interfaces, abstract | Entities + EditOperation hierarchy | |
| [14](Day-14.md) | Interfaces, String API | Object contracts, records, formatter, domain demo | `sprint-2` |
| [15](Day-15.md) | Collections | Service interface, in-memory DAO, 2 analytics | |
| [16](Day-16.md) | Lambdas, Optional, Date/Time | 2 analytics, OT merge engine | |
| [17](Day-17.md) | Exceptions, Streams | Custom exceptions, stream reports, refactor | |
| [18](Day-18.md) | Threads, JDBC | Real-time pipeline, PropertyUtil, DBConnection | `sprint-3` |
| [19](Day-19.md) | JUnit, Mockito | ≥ 25 tests incl. TC01–TC10 | |
| [20](Day-20.md) | Java coding challenge | JDBC `CollabSpaceServiceImpl`, batch, transactions | |
| [21](Day-21.md) | Git | MainModule dashboard + menu; PR + conflict | |
| [22](Day-22.md) | Incremental evaluation | Integration, late change, demo | `sprint-4` |
| [23](Day-23.md) | Cloud, Docker | Dockerfile, compose, deployment sketch | |
| [24](Day-24.md) | GenAI (no capstone) | Coverage, edge cases, refactor | |
| [25](Day-25.md) | GenAI (no capstone) | README, screenshots, rehearsal | |
| [26](Day-26.md) | Final review | Final demo, submission | `v1.0` |

## Daily ritual (Scrum ceremonies from the case study)
- **Stand-up (15 min, write 3 lines in `docs/agile/STANDUP.md`):** done yesterday / doing today / blockers.
- **Task board:** move JIRA cards To Do → In Progress → Done.
- **End of sprint:** review demo to trainer + 10-min retro (1 keep, 1 improve) in `docs/agile/RETRO.md`.

## If you fall behind
Priority order when time is short (never skip the top three):
1. Things on the trainer's checklist (`docs/CHECKLIST.md` section A)
2. TC01–TC10 passing, especially TC10 latency
3. Console never crashes
4. Course SQL extras (views/procs/triggers)
5. Docker / coverage / stretch goals
