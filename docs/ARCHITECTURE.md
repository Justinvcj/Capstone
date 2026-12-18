# ARCHITECTURE — CollabSpace

## 1. Big picture

```
                      ┌──────────────────────────────────────────────┐
                      │              main.MainModule                 │
                      │  menu loop + live dashboard (every 2–3 s)    │
                      └──────────────┬───────────────────────────────┘
                                     │ calls
                      ┌──────────────▼───────────────────────────────┐
                      │        service (engine + analytics)          │
                      │  CollabEngine · CollabAnalytics · realtime.* │
                      └───────┬──────────────────────┬───────────────┘
                 in-memory    │                      │ persistence
               merge (fast)   │                      │
                      ┌───────▼────────┐    ┌────────▼───────────────┐
                      │ util.MergeUtil │    │ dao.ICollabSpaceService│◄── mocked in tests
                      │ (OT transform) │    │ dao.IOperationRecorder │
                      └───────┬────────┘    └────────┬───────────────┘
                              │                      │ implemented by
                   ┌──────────▼─────────┐   ┌────────▼────────────────────┐
                   │ entity.*           │   │ dao.CollabSpaceServiceImpl  │ (JDBC)
                   │ EditOperation ...  │   │ dao.InMemoryCollabSpaceSvc  │ (Sprint 3, tests)
                   └────────────────────┘   └────────┬────────────────────┘
                                                     │ util.DBConnection / PropertyUtil
                                            ┌────────▼────────┐
                                            │  MySQL 8.4      │
                                            │  CollabSpaceDB  │
                                            └─────────────────┘
```

**Rule of dependencies (top → bottom only):** `main → service → dao → util → entity`; `exception` usable by all. Entities depend on nothing.

## 2. Packages and classes

Base package: `com.collabspace`

```
src/main/java/com/collabspace/
├── entity/
│   ├── User.java
│   ├── Document.java
│   ├── Session.java
│   ├── SessionStatus.java          enum ACTIVE, IDLE, CLOSED, EXPIRED  (DB text 'Active'…)
│   ├── EditOperation.java          abstract: applyTo(StringBuilder), transformAgainst(EditOperation) → List<EditOperation>
│   ├── InsertOperation.java
│   ├── DeleteOperation.java
│   ├── OpType.java                 enum INSERT, DELETE
│   ├── DocumentSnapshot.java
│   ├── DocumentActivity.java       record(documentId, title, opCount)        — immutable value object
│   ├── PresenceEntry.java          record(documentId, title, List<String> editors)
│   └── SectionLock.java            record(documentId, start, end, sessionId)
├── dao/
│   ├── ICollabSpaceService.java    the 8 required methods
│   ├── IOperationRecorder.java     recordBatch(List<EditOperation>) — JDBC batch
│   ├── CollabSpaceServiceImpl.java JDBC implementation (static connection)
│   └── InMemoryCollabSpaceService.java  maps-only implementation (Sprint 3, demos, tests)
├── service/
│   ├── CollabEngine.java           in-memory document state, per-doc lock, revision log, merge, presence
│   ├── CollabAnalytics.java        the 4 in-memory analytics methods
│   └── realtime/
│       ├── OperationEnvelope.java  record(op, sessionId, submittedNanos)
│       ├── EditorProducer.java     Runnable on a virtual thread
│       ├── MergeWorkerPool.java    consumers of the bounded queue
│       ├── StaleSessionSweeper.java ScheduledExecutorService, every 30 s
│       ├── PresenceAggregator.java CompletableFuture.allOf over open docs
│       ├── BroadcastFanOut.java    CompletableFuture per other session
│       ├── SessionMailbox.java     per-session inbox of broadcast states
│       ├── LatencyRecorder.java    submit→all-delivered timings, p50/p95/max
│       ├── ThroughputCounter.java  ops merged per second (sliding 1 s window)
│       ├── PersistenceFlusher.java buffers merged ops, flushes via IOperationRecorder every 500 ms / 100 ops
│       └── Pipeline.java           wires + starts/stops everything (try-with-resources friendly)
├── exception/
│   ├── DocumentNotFoundException.java
│   ├── SessionExpiredException.java
│   └── SectionLockedException.java   (extra, documented)
├── util/
│   ├── PropertyUtil.java           getPropertyString() → jdbc:mysql://host:port/db?user=..&password=..
│   ├── DBConnection.java           static Connection connection; getConnection()
│   ├── MergeUtil.java              pure OT: transform op against history, apply to text
│   └── TextTable.java              console table formatting (String.format / StringBuilder)
└── main/
    └── MainModule.java             CollabSpaceApp console: menu + dashboard
src/main/resources/
    db.properties                   (git-ignored; copy of db.properties.template)
src/test/java/com/collabspace/...  mirrors main packages
sql/                                00_run_all.sql … 09_triggers.sql
docs/                               these documents
plan/                               PLAN.md + Day-01.md … Day-26.md
labs/                               Day 1–2 DSA labs (not part of the app)
```

> `service` is an addition to the case study's 5 layers. The course plan's own structure lists `service`, and the case study requires service-layer tests with a mocked DAO, which needs a layer above the DAO. Logged in `DECISIONS.md` D-02.

## 3. The merge model (Operational Transformation)

- Each document has a **revision number** = count of ops applied. Each incoming op carries a transient `baseRevision` (the revision the editor last saw).
- `CollabEngine.merge(docId, op)`:
  1. lock the document's `ReentrantLock` (fair)
  2. `concurrent = log.subList(op.baseRevision, log.size())`
  3. `transformed = MergeUtil.transform(op, concurrent)` — calls `op.transformAgainst(prior)` polymorphically for each prior op
  4. `transformed.forEach(t -> t.applyTo(buffer))`, append to log, `revision++`
  5. unlock; hand result to broadcast + persistence
- Transform rules (character positions, 0-based):

| this \ prior | Insert(p2, s2) | Delete(p2, len2) |
|---|---|---|
| **Insert(p1, s1)** | if p2 < p1 or (p2 == p1 and prior.sessionId < this.sessionId) → p1 += len(s2) | if p2 < p1: p1 -= min(len2, p1-p2) (clamp into the deleted range start) |
| **Delete(p1, len1)** | if p2 <= p1 → p1 += len(s2); if p1 < p2 < p1+len1 → **split** into two deletes around the inserted text | remove the overlap; shift left by the part of prior that lies before p1 |

- Insert-vs-delete at the **same** position (TC02): the insert lands at p, the delete shifts to p+len(s) → inserted text survives, original range removed. Deterministic.
- Tie-break for equal-position inserts: lower `sessionId` goes first. This makes TC01/TC07 order-independent.
- `MergeUtil` is pure (no threads, no DB) → easy to unit test and used by both `CollabEngine` and `CollabSpaceServiceImpl.mergeOperation`.

## 4. Concurrency model

| Component | Mechanism | Count |
|-----------|-----------|-------|
| EditorProducer | `Executors.newVirtualThreadPerTaskExecutor()` | 1 per simulated session (30 in benchmark) |
| Queue | `ArrayBlockingQueue<OperationEnvelope>(1024)` — `offer(timeout)` gives back-pressure | 1 |
| MergeWorkerPool | `Executors.newFixedThreadPool(N)` N = cores | N |
| Per-document state | `ConcurrentHashMap<Integer, DocState>`; `DocState` guarded by `ReentrantLock` | 1 lock / doc |
| Section locks | `ConcurrentHashMap<Integer, List<SectionLock>>` (copy-on-write list) | — |
| Sweeper | `ScheduledExecutorService.scheduleAtFixedRate(…, 30, 30, SECONDS)` | 1 |
| Presence | `CompletableFuture.supplyAsync` per doc + `allOf` | per refresh |
| Fan-out | `CompletableFuture.runAsync` per other session + `allOf` → record latency on completion | per merge |
| Persistence | `PersistenceFlusher` on a scheduled thread, drains a `ConcurrentLinkedQueue`, JDBC batch | 1 |
| Time | `java.time.Clock` injected everywhere → tests control time (TC03) | — |

**Hot path never touches MySQL.** DB writes happen asynchronously in batches so the < 300 ms latency target is safe.

## 5. Data flow summary
See `FLOW.md` for sequence diagrams. Short version:

`EditorProducer → queue → MergeWorker → CollabEngine.merge (OT) → BroadcastFanOut (allOf) → LatencyRecorder`
and in parallel `→ PersistenceFlusher → IOperationRecorder.recordBatch (JDBC batch)`.

## 6. Persistence model
- Current document text = **latest `DocumentSnapshot`** + all `EditOperation`s with `AppliedAt > TakenAt`, applied in `(AppliedAt, OperationID)` order.
- `restoreVersion`: transaction → insert a *backup* snapshot of the current text, then insert a new snapshot whose content = chosen snapshot's content (TakenAt = now). Latest snapshot now equals the restored version; history is preserved.
- Section locks are **in-memory only** (no table in the spec) — see D-08.

## 7. Error handling
- Domain/service code throws `DocumentNotFoundException`, `SessionExpiredException` (checked), `SectionLockedException` (extra), `IllegalArgumentException` (validation).
- `SQLException` is wrapped in `IllegalStateException(msg, cause)` (cause kept), and caught in `main` (D-11). It is only turned into a domain exception when the meaning matches (e.g. no row found → `DocumentNotFoundException`).
- `MainModule` catches every exception per menu action and prints a friendly message; the loop never exits on error.

## 8. Configuration
- `src/main/resources/db.properties` (git-ignored) — keys in `ENV.template.md`.
- App tunables (constants in `Pipeline`/`MainModule`, overridable by system properties): editors (30), documents (10), sweep period (30 s), session timeout (120 s), dashboard refresh (2 s), flush interval (500 ms).
