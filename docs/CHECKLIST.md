# CHECKLIST — tick as you go

Update this file at the end of every day (the agent does it when executing a day; you double-check).

## A. Trainer's evaluation checklist (case study §7)
| # | Deliverable | Sprint | Day(s) | Done |
|---|---|---|---|---|
| 1 | ER diagram + SQL scripts (tables, constraints, sample data) for CollabSpaceDB | 1 | 5–6 | ☐ |
| 2 | Entity classes User, Document, Session, EditOperation, DocumentSnapshot | 2 | 13 | ☐ |
| 3 | Class hierarchy, interfaces, business rules, console demo of domain model | 2 | 13–14 | ☐ |
| 4 | `ICollabSpaceService` with all 8 method signatures | 3 | 15 | ☐ |
| 5 | 2 custom exceptions, thrown and handled | 3 | 17 | ☐ |
| 6 | Simulated stream, scheduled sweep, concurrent aggregation and fan-out | 3 | 18 | ☐ |
| 7 | Settings file, PropertyUtil, DBConnection | 4 | 18 | ☐ |
| 8 | `CollabSpaceServiceImpl` with all 8 methods, parameterised queries | 4 | 20 | ☐ |
| 9 | Console dashboard + menu-driven MainModule | 4 | 21 | ☐ |
| 10 | Unit tests TC01–TC10 passing (incl. latency) | 4 | 19–22 | ☐ |
| 11 | README with setup + run instructions | 4 | 21–25 | ☐ |
| 12 | Layered structure + Java naming conventions | all | all | ☐ |
| 13 | Zip or GitHub link shared with trainer + Hexavarsity | 4 | 26 | ☐ |

## B. Test cases
| ID | Scenario | Test class | Done |
|---|---|---|---|
| TC01 | two non-overlapping concurrent inserts merge | `MergeUtilTest` | ☐ |
| TC02 | insert + delete at same position → well-defined result | `MergeUtilTest` | ☐ |
| TC03 | sweep at 119/120/121 s (parameterised) | `StaleSessionSweeperTest` | ☐ |
| TC04 | submit on expired session → `SessionExpiredException` | `CollabEngineTest` | ☐ |
| TC05 | snapshot of missing doc → `DocumentNotFoundException` + message | `CollabEngineTest` | ☐ |
| TC06 | mixed Insert/Delete list merges polymorphically | `EditOperationPolymorphismTest` | ☐ |
| TC07 | many simultaneous ops, different arrival orders → same final text | `ConvergenceTest` | ☐ |
| TC08 | `getStaleSessions` + `getMostActiveDocuments`: normal, empty, ties | `CollabAnalyticsTest` | ☐ |
| TC09 | open session via service, DAO mocked, created once | `CollabEngineTest` | ☐ |
| TC10 | 30 editors × 10 docs, every op to every other session < 300 ms | `LatencyTest` | ☐ |
| — | ≥ 25 tests total | all | ☐ |
| — | ≥ 1 parameterised test | TC03 | ☐ |
| — | ≥ 1 type + message assertion | TC05 | ☐ |
| — | per exception: throws + does-not-throw | exceptions | ☐ |

## C. Course-plan deliverables (Excel "Capstone" column)
| Day | Deliverable | Done |
|---|---|---|
| 1 | DSA labs on CollabSpace data + complexity note | ☐ |
| 2 | Problem statement + entity list + DS decision table | ☐ |
| 3 | Product backlog with stories, AC, DoR/DoD, points (JIRA) | ☐ |
| 4 | Sprint 1 backlog, sprint goal, impediment log, retro actions | ☐ |
| 5 | `01_schema.sql` + `02_seed_data.sql` + ER diagram | ☐ |
| 6 | `03_reports.sql` + documented output; constraint verification | ☐ |
| 7 | `04_advanced_reports.sql` | ☐ |
| 8 | ranked reports + transaction script with rollback evidence | ☐ |
| 9 | views + procedures + function + cursor | ☐ |
| 10 | triggers; DB layer complete; tag `sprint-1` | ☐ |
| 12 | compiling Java 25 Maven project | ☐ |
| 13 | domain model (entities + hierarchy) | ☐ |
| 14 | equals/hashCode/toString, value objects, formatter; tag `sprint-2` | ☐ |
| 15 | interface + collections-based in-memory DAO + 2 analytics | ☐ |
| 16 | functional analytics + OT merge | ☐ |
| 17 | exceptions + stream analytics reconciled with SQL | ☐ |
| 18 | real-time pipeline; PropertyUtil/DBConnection; tag `sprint-3` | ☐ |
| 19 | green test suite (≥ 25) | ☐ |
| 20 | JDBC implementation of all 8 methods + batch + transactions | ☐ |
| 21 | MainModule dashboard; Git PR + resolved conflict | ☐ |
| 22 | integrated system, late change absorbed; tag `sprint-4` | ☐ |
| 23 | Dockerfile + deployment sketch + AWS/Azure note | ☐ |
| 26 | final demo; tag `v1.0`; submission | ☐ |

## D. Definition of Done (every story)
- [ ] Code compiles: `mvn -q compile`
- [ ] Tests green: `mvn -q test`
- [ ] No SQL outside `dao`/`util`; no credentials in code
- [ ] Javadoc on public interface methods
- [ ] `HANDOVER.md`, `CHECKLIST.md`, `DIFFS.md` updated
- [ ] Committed with a meaningful message; pushed

## E. Pre-submission
- [ ] Fresh clone → follow README → app runs
- [ ] `sql/00_run_all.sql` builds DB from scratch without errors
- [ ] `db.properties` NOT in repo (`git ls-files | findstr db.properties` shows only the template)
- [ ] Screenshots in `docs/screenshots/`
- [ ] Tags `sprint-1..4`, `v1.0` pushed
