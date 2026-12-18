# DIFFS — what changed, and where we differ from the spec

Two sections:
1. **Spec deviations** — every place we differ from the case study (so you can defend it in the viva).
2. **Daily change log** — one entry per executed day: what files changed and why.

## 1. Spec deviations
| # | Spec says | We do | Why | Decision |
|---|---|---|---|---|
| X1 | 5 layers: entity, dao, exception, util, main | + `service` (and `service.realtime`) | Service-layer tests need a layer above the DAO; course plan lists `service` | D-02 |
| X2 | JDK 21 or later | JDK 25 LTS | course baseline | D-01 |
| X3 | `DocumentSnapshot.TakenAt` timestamp | `DATETIME(6)` | µs ordering for restore, no 2038 limit | MODELS §1 |
| X4 | 2 exceptions | 2 + `SectionLockedException` | clear error for locked ranges | D-09 |
| X5 | (not specified) | extra `SessionAudit` table + triggers, views, procedures | course Days 9–10 SQL topics | MODELS §1 |
| X6 | (not specified) | extra interface `IOperationRecorder` (batch insert) | keeps the 8-method interface exact while satisfying batch rule | ARCHITECTURE §2 |
| X7 | `CreatedAt` DATE ("date and time" in description) | DATE | follow the type | D-17 |

## 2. Daily change log
Template:
```
### Day NN — <title> (<date you did it>)
- Added: …
- Changed: …
- Removed: …
- Tests: N passing (was M)
- Commit: <sha>  Tag: <tag if any>
- Notes: …
```

### Day 00 — Project docs created
- Added: `CLAUDE.md`, `AGENTS.md`, `docs/*` (PRD, CONSTRAINTS, ARCHITECTURE, DECISIONS, FLOW, HANDOVER, CHECKLIST, BUGS, ROADMAP, ROLLBACK, DEPENDENCIES, DIFFS, ENV.template, MODELS), `plan/PLAN.md`, `plan/Day-01.md … Day-26.md`.
- No code yet.
- Added `LEARNING.md` (daily study guide, Day 0 filled); `CLAUDE.md`/`AGENTS.md` now require updating it on every executed day.

### Day 01 — Setup + DSA labs (2026-12-19)
- Added: git repo (`main`), `.gitignore`, `.gitattributes`, `README.md` stub, folder skeleton (`src/main/java/com/collabspace/{entity,dao,service/realtime,exception,util,main}`, `src/test/java`, `sql/`, `labs/`, `docs/screenshots/`).
- Added: `labs/day01/OpSearch.java`, `OpSort.java`, `DuplicateSessions.java`, `TopDocuments.java`, `UndoStack.java`, `COMPLEXITY.md`.
- Added: LEARNING.md Day 01 section + 8 glossary terms.
- Changed: HANDOVER, CHECKLIST (C-1), this file.
- Tests: 0 JUnit (labs self-check their results; all five print correct output).
- Notes: Maven not installed and `mysql` not on PATH — logged in HANDOVER blockers.

### Day 02 — Problem framing + DS decision table (2026-12-19)
- Added: `docs/PROBLEM_FRAMING.md` (problem statement, stakeholders, entity list with 6 relationships, assumptions, DS decision table with 9 entries).
- Added: `labs/day02/IntervalLocks.java`, `SlidingThroughput.java`, `SnapshotLookup.java`, `PresenceGraph.java`, `COMPLEXITY.md`.
- Added: LEARNING.md Day 02 section + 7 new glossary terms.
- Changed: HANDOVER, CHECKLIST (C-2), this file.
- Tests: 0 JUnit (labs self-check; all four print "All checks passed").
- Notes: GitHub remote added (`origin` → `https://github.com/Justinvcj/Capstone.git`), Day 1 pushed.
