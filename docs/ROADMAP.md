# ROADMAP — sprints mapped onto the 26 course days

Dates in the Excel are ignored; **day numbers** are what matter. The Excel capstone column was written for a different sample project (a Training Management System); each day here keeps the Excel's *kind of work* and applies it to CollabSpace.

| Phase / Sprint | Course days | Case-study tasks | Milestone / tag |
|---|---|---|---|
| Phase 0 — Problem framing | 1–2 | S1-T1 (repo) | labs + problem framing |
| Sprint 0 — Planning (Agile) | 3–4 | — | JIRA backlog, Sprint 1 committed |
| **Sprint 1 — Database** | 5–10 | S1-T2…S1-T6 + course SQL extras | `sprint-1` (Day 10) |
| (MySQL coding challenge) | 11 | buffer | — |
| **Sprint 2 — OOP** | 12–14 | S2-T1…S2-T5 | `sprint-2` (Day 14) |
| **Sprint 3 — Advanced Java** | 15–18 | S3-T1…S3-T8 | `sprint-3` (Day 18) |
| **Sprint 4 — DB, tests, integration** | 18–22 | S4-T1…S4-T11 | `sprint-4` (Day 22) — incremental evaluation |
| (Java coding challenge) | 20 | JDBC impl in the evening | — |
| Deployment view | 23 | — | Dockerfile + sketch |
| Hardening (GenAI days, no capstone topic) | 24–25 | coverage, polish, README | — |
| Final review | 26 | demo | `v1.0` |

## Day → work at a glance
| Day | Course topic | CollabSpace work |
|---|---|---|
| 1 | Algorithms, DS basics, sort, search | Repo + skeleton; 5 DSA labs on edit-op data; complexity note |
| 2 | Trees, hashing, graphs, two-pointer/sliding window | Problem statement, entity list, DS decision table; 3 more labs (interval locks, sliding-window throughput, TreeMap snapshot lookup) |
| 3 | Agile, Scrum, stories, estimation | Vision, backlog, user stories + AC, DoR/DoD, points → JIRA |
| 4 | Scrum simulation, DevOps culture | Sprint 1 backlog + goal, impediment log, retro |
| 5 | DB intro, normalization, DDL, DML | ER diagram, `01_schema.sql`, `02_seed_data.sql`, normalization note |
| 6 | DML, joins | `03_reports.sql`, `05_verify_constraints.sql` |
| 7 | Joins, subqueries | `04_advanced_reports.sql` |
| 8 | Subqueries, window functions, transactions | ranked reports, `06_transactions.sql` with rollback evidence |
| 9 | Views, procedures, functions, cursors | `07_views.sql`, `08_procedures.sql` (cursor sweep) |
| 10 | Triggers | `09_triggers.sql`, `00_run_all.sql`, sprint review, tag `sprint-1` |
| 11 | MySQL coding challenge | buffer / catch-up |
| 12 | Java intro, control statements | Maven project, packages, menu skeleton |
| 13 | Arrays, OOP, interfaces, abstract classes | Entities + EditOperation hierarchy |
| 14 | Interfaces, String API | equals/hashCode/toString, records, TextTable, domain demo, tag `sprint-2` |
| 15 | Collections | `ICollabSpaceService`, in-memory DAO, 2 analytics |
| 16 | Lambdas, Optional, Date/Time | 2 more analytics, OT `MergeUtil`, engine merge |
| 17 | Exceptions, Streams | custom exceptions, stream analytics, reconcile with SQL, refactor |
| 18 | Threads, JDBC | full real-time pipeline; PropertyUtil + DBConnection; tag `sprint-3` |
| 19 | JUnit, Mockito | ≥ 25 tests incl. TC01–TC10 |
| 20 | Java coding challenge | `CollabSpaceServiceImpl` (JDBC), batch, transactions |
| 21 | Git | MainModule dashboard + menu; feature-branch PR, resolved conflict |
| 22 | Incremental evaluation | integration + bug fix, late change, demo, tag `sprint-4` |
| 23 | Cloud + Docker | Dockerfile, docker-compose, deployment sketch |
| 24 | GenAI (no capstone) | coverage (JaCoCo), refactor, edge-case tests |
| 25 | GenAI (no capstone) | README final, screenshots, rehearsal |
| 26 | Final review | final demo, `v1.0`, submit |

## Stretch goals (only after everything is green)
- Undo last op per session (uses stored delete content).
- Snapshot every N ops automatically.
- Export a document's history as a text timeline.
