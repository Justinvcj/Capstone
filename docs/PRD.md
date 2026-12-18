# PRD — CollabSpace (Real-Time Collaborative Document Editing Backend)

> Source of truth: `CollabSpace_CaseStudy.docx` (Hexaware / Hexavarsity case study) + `Java foundation training plan.xlsx` (day structure).
> Track: **Java** (JDK 25 LTS) + **MySQL 8.4 LTS** + **JUnit 5 / Mockito**. Console application only.

---

## 1. Problem

**Inkwell Collaborative** builds a lightweight document editor for small teams. Today a document is "checked out" like a library book: one person edits, everyone else sees a stale read-only copy.

**CollabSpace** is the backend that replaces check-out with true real-time collaboration. It runs as a **menu-driven console application** that simulates many editors and shows a live text dashboard.

## 2. Goals

| # | Goal | How we know it's met |
|---|------|----------------------|
| G1 | Concurrent editing: edits from different people merge automatically and consistently | TC01, TC02, TC06, TC07 pass; all runs converge to the same text |
| G2 | Live presence: show who is in each document right now | Dashboard section 1, `vw_live_presence`, presence aggregation via `CompletableFuture.allOf` |
| G3 | Session cleanup: a dropped connection never locks a document forever | Sweep every 30 s closes sessions idle ≥ 120 s and frees their section locks (TC03) |
| G4 | Operation-level edit history | Every insert/delete stored in `EditOperation` with position, content, timestamp (µs) |
| G5 | Performance | Submit → broadcast to all other sessions **< 300 ms** with 30 editors over 10 documents (TC10) — **this is the real acceptance criterion** |

## 3. Non-goals

- No web UI, REST API, GUI, WebSocket or network clients. Everything is simulated in-process.
- No authentication / passwords for users.
- No rich text (formatting). Plain text only.
- No distributed deployment (Docker/cloud only as a Day 23 *design view*).

## 4. Users / actors

| Actor | Description |
|-------|-------------|
| Editor (simulated) | A `User` with an open `Session` on a `Document`, producing insert/delete operations at a random typing rate |
| Team lead (console operator) | The person at the console: watches the dashboard, restores versions, opens/closes sessions, runs reports |
| System jobs | Stale-session sweeper (every 30 s), persistence flusher, presence aggregator, broadcaster |
| Trainer / evaluator | Runs the app + tests, checks the deliverables checklist |

## 5. Functional requirements

### 5.1 Database (Sprint 1)
- FR-DB-1 Database `CollabSpaceDB` with 5 tables: `User`, `Document`, `Session`, `EditOperation`, `DocumentSnapshot` — exact columns/types in `MODELS.md`.
- FR-DB-2 PKs, FKs, UNIQUE (`User.Email`), DEFAULT (`Session.Status = 'Active'`), CHECK constraints, index on `EditOperation(DocumentID, AppliedAt)`.
- FR-DB-3 Seed data: ≥ 10 rows per table, ≥ 200 rows in `EditOperation`, all FKs valid.
- FR-DB-4 Constraint verification script: one valid + one invalid insert per UNIQUE / CHECK / DEFAULT / FK.
- FR-DB-5 (course extras) reports, advanced reports, ranked reports, transactions, views, stored procedures/functions, cursor, triggers — all on the CollabSpace schema.

### 5.2 Domain model (Sprint 2)
- FR-OOP-1 One entity class per table: private fields, default + parameterised constructors, getters/setters, validation in setters/constructors, **no DB code**.
- FR-OOP-2 `EditOperation` is **abstract**, with `InsertOperation` and `DeleteOperation` subclasses, each with its own `applyTo(...)` and `transformAgainst(...)` behaviour.
- FR-OOP-3 Merging a mixed `List<EditOperation>` works via polymorphism only — **no `instanceof` / type checks in the caller** (TC06).
- FR-OOP-4 Console demo of the domain model with no database.

### 5.3 Service contract (Sprint 3) — `ICollabSpaceService` (package `dao`)
| Method | Behaviour |
|--------|-----------|
| `openSession(documentId, userId)` | Registers a new Active session. `DocumentNotFoundException` if the document does not exist |
| `closeSession(sessionId)` | Ends a session explicitly (status `Closed`), releases its section locks |
| `submitOperation(sessionId, op)` | Accepts an operation from a session. `SessionExpiredException` if the session is expired/closed or idle past timeout. Refreshes heartbeat (`LastSeenAt`) |
| `mergeOperation(documentId, op)` | Transforms the op against concurrent ops (those applied after the op's base revision) and applies it to the shared state |
| `getDocumentSnapshot(documentId)` | Returns current merged content. `DocumentNotFoundException` if missing |
| `lockSection(documentId, start, end, sessionId)` | Optional exclusive lock of a range (e.g. a table). Returns false if it overlaps another session's lock |
| `unlockSection(documentId, start, end)` | Releases the lock |
| `restoreVersion(documentId, snapshotId)` | Restores a document to a prior snapshot — **in a transaction** |

### 5.4 In-memory analytics (Sprint 3) — no DB access, handle empty input
- `getSessionsByStatus(sessions, status)` — filter
- `getOperationCountByType(ops)` — group + count
- `getStaleSessions(sessions, now, timeout)` — `now - lastSeenAt >= timeout`
- `getMostActiveDocuments(docs, ops, topN)` — group by doc, count, sort desc (ties broken by DocumentID asc), return top N as immutable records

### 5.5 Real-time pipeline (Sprint 3)
- FR-RT-1 `EditorProducer` per simulated session, **one virtual thread each**, random typing rate, several editors on the same document.
- FR-RT-2 Producers publish to a **bounded queue** (`ArrayBlockingQueue`), consumed by a **worker pool** (`ExecutorService`).
- FR-RT-3 **Scheduled sweep** every 30 s: close sessions with no heartbeat for ≥ 2 min, release their locks.
- FR-RT-4 **Presence aggregation**: every open document's presence list computed concurrently with `CompletableFuture.allOf`.
- FR-RT-5 **Broadcast fan-out**: after a merge, push the new state to every *other* active session on that document concurrently via `CompletableFuture`.
- FR-RT-6 **Latency instrumentation**: time from submit to "broadcast delivered to all other sessions".

### 5.6 Persistence (Sprint 4)
- FR-DBC-1 `db.properties` + `PropertyUtil.getPropertyString()` + `DBConnection.getConnection()` (static connection).
- FR-DBC-2 `CollabSpaceServiceImpl` implements all 8 methods with `PreparedStatement` only; static `connection` assigned in constructor.
- FR-DBC-3 Event recording uses **JDBC batch** (`addBatch/executeBatch`) when the pipeline flushes its buffer.
- FR-DBC-4 Multi-row changes are **transactions** (`setAutoCommit(false)` / commit / rollback): submit (insert op + update `LastSeenAt`), restore (backup snapshot + restored snapshot), sweep (status update + lock release audit).
- FR-DBC-5 Wrapped exceptions keep their cause (`super(message, cause)`).

### 5.7 Console — `MainModule` (class `CollabSpaceApp` entry)
On startup spins up the simulated pipeline and offers a menu. Live dashboard (refresh every 2–3 s) shows:
1. Live presence per document
2. Operations-merged-per-second throughput counter
3. 5 most recently active documents
4. Menu option to restore a document to a prior snapshot

Plus: manual open/close session, manual edit, list snapshots, analytics report, latency benchmark, exit. **The console must never crash** — every exception is caught and printed as a clear message in `main`.

### 5.8 Testing (Sprint 4)
- ≥ 25 JUnit 5 tests, including TC01–TC10 from the case study.
- Service-layer tests mock the DAO interface with Mockito (no real DB).
- ≥ 1 parameterised (data-driven) boundary test (TC03: 119 / 120 / 121 s).
- ≥ 1 test asserting exception type **and** message together (TC05).
- Every custom exception: one test that it is thrown, one that valid input does not throw.
- TC10: 30 editors × 10 documents, every op reaches every other session in < 300 ms.

## 6. Non-functional requirements

| Area | Requirement |
|------|-------------|
| Language | Java SE / JDK 25 LTS (case study minimum JDK 21) — use modern features: records, switch expressions, text blocks, virtual threads, `var`, sealed types where sensible |
| DB | MySQL 8.4 LTS, InnoDB, utf8mb4 |
| Security | No hard-coded credentials; `db.properties` is git-ignored; parameterised SQL only |
| Reliability | Console never crashes; dropped sessions are always cleaned |
| Performance | < 300 ms submit→broadcast under 30 editors / 10 docs |
| Code quality | Layered packages, Java naming (camelCase methods, PascalCase classes), no duplicated code |
| Docs | README with setup, scripts, how to run app + tests, screenshots |

## 7. Deliverables (from the case study checklist)

See `CHECKLIST.md` — 13 trainer-checked items, plus course-plan extras (JIRA backlog, SQL reports/views/procs/triggers, Git history with PR + resolved conflict, Dockerfile + deployment sketch).

## 8. Success metrics
- All 13 checklist items ticked.
- `mvn test` green, ≥ 25 tests, TC10 latency passing.
- Demo in ≤ 10 minutes without a crash.
- Sprint tags `sprint-1` … `sprint-4`, final `v1.0`.

## 9. Open questions
Tracked in `HANDOVER.md → Open questions`.
