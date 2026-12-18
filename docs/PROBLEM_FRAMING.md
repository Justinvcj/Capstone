# PROBLEM FRAMING — CollabSpace

> Written Day 2. This document feeds the product backlog (Day 3) and the database schema (Day 5).

---

## 1. Problem statement

Inkwell Collaborative's document editor uses a check-out model: one person locks a file, everyone else sees a stale read-only copy. This blocks parallel work, causes version conflicts when two people edit offline, and means a crashed client can lock a document indefinitely.

**CollabSpace** replaces check-out with a real-time collaborative backend. Multiple editors open the same document simultaneously; their insert and delete operations are merged automatically using Operational Transformation so every participant converges to identical text. A heartbeat-based sweeper reclaims sessions that drop off, ensuring no document is ever locked by a ghost. The system targets submit-to-broadcast latency under 300 ms with 30 concurrent editors across 10 documents.

## 2. Stakeholders & goals

| Stakeholder | Goal |
|---|---|
| **Editor** (simulated) | Type into a shared document and see everyone else's changes appear in real time, with no lost keystrokes |
| **Team lead** (console operator) | Monitor who is in each document, check throughput, restore prior versions, run analytics reports |
| **System jobs** (sweeper, flusher, aggregator, broadcaster) | Keep sessions clean, persist edits, aggregate presence, fan out merged state — all within latency budget |
| **Trainer / evaluator** | Run the app + tests, verify the checklist, assess code quality and understanding |

## 3. Entity list

### 3.1 Entities

| Entity | Key | Attributes | Notes |
|---|---|---|---|
| **User** | UserID (PK) | FirstName, LastName, Email (UNIQUE) | A person who can edit documents |
| **Document** | DocumentID (PK) | Title, OwnerID (FK → User), CreatedAt | A plain-text document owned by one user |
| **Session** | SessionID (PK) | DocumentID (FK), UserID (FK), ConnectedAt, LastSeenAt, Status | An editor's connection to a document; status ∈ {Active, Idle, Closed, Expired} |
| **EditOperation** | OperationID (PK) | DocumentID (FK), SessionID (FK), OpType, PositionIndex, Content, AppliedAt | Abstract: InsertOperation or DeleteOperation |
| **DocumentSnapshot** | SnapshotID (PK) | DocumentID (FK), SnapshotContent, TakenAt | A frozen copy of the document text at a point in time |

### 3.2 Relationships (6)

```
User  ──1:N──▶  Document       (OwnerID)       a user owns many documents
User  ──1:N──▶  Session        (UserID)        a user opens many sessions
Document ──1:N──▶ Session      (DocumentID)    a document has many sessions
Document ──1:N──▶ EditOperation (DocumentID)   a document has many operations
Session  ──1:N──▶ EditOperation (SessionID)    a session produces many operations
Document ──1:N──▶ DocumentSnapshot (DocumentID) a document has many snapshots
```

### 3.3 Java subtype hierarchy

```
EditOperation (abstract)
├── InsertOperation   — inserts `content` at `positionIndex`
└── DeleteOperation   — deletes `content.length()` chars starting at `positionIndex`
```

Merge uses double dispatch (`transformAgainst` → `transformInsert` / `transformDelete`) so callers never check the concrete type.

## 4. Assumptions

1. **Single server, in-process.** No network; all editors are simulated virtual threads in the same JVM.
2. **Plain text only.** No formatting, images, or rich content.
3. **No authentication.** Users are pre-seeded rows; there are no passwords or tokens.
4. **Console-only UI.** A menu-driven text interface with a live dashboard; no web or GUI.
5. **2-minute idle timeout.** A session with no heartbeat for ≥ 120 s is marked Expired and its locks released. A session at exactly 119 s idle is *not* expired.
6. **Hot path is in-memory.** The merge engine, presence, and broadcast run without touching MySQL. Database writes happen asynchronously in batches.
7. **Deterministic tie-break.** When two inserts target the same position, the lower `sessionId` goes first — this guarantees convergence regardless of arrival order.

## 5. Data-structure & algorithm decision table

| Need | Structure | Why this one | Key complexity |
|---|---|---|---|
| **Presence map** — which sessions are in each document | `ConcurrentHashMap<Integer, Set<Integer>>` (docId → sessionIds) | O(1) lookup per document; thread-safe for concurrent reads/writes from producers and sweeper | `put`/`get`/`remove`: amortised O(1) |
| **Operation queue** — bounded buffer between producers and merge workers | `ArrayBlockingQueue<OperationEnvelope>` | Bounded capacity gives back-pressure; blocking `put`/`take` avoids busy-wait; FIFO order | `offer`/`poll`: O(1) |
| **Revision log** — ordered history of applied ops per document | `ArrayList<EditOperation>` per doc | O(1) append, O(1) random access by revision index for the `subList` during OT transform | `add`: amortised O(1); `subList`: O(1) view |
| **Section locks** — non-overlapping exclusive ranges per document | `TreeMap<Integer, Integer>` (start → end) for overlap check | `floorEntry(start)` + `ceilingEntry(start)` in O(log n) finds the two neighbours that could overlap; much faster than scanning a list | `floorEntry`/`ceilingEntry`: O(log n) |
| **Snapshot lookup by time** — find the snapshot in effect at a given timestamp | `TreeMap<LocalDateTime, DocumentSnapshot>` | `floorEntry(T)` returns the latest snapshot at or before T in O(log n); a list would need O(n) scan or manual binary search | `floorEntry`: O(log n) |
| **Throughput counter** — ops merged per second (sliding window) | `ArrayDeque<Long>` of nanosecond timestamps | Add each merge timestamp to the tail; evict from the head anything older than 1 s. Each event touches head + tail only → O(1) amortised | `addLast`/`pollFirst`: O(1) |
| **Top-N active documents** | Min-heap (`PriorityQueue`) or sort-then-take | Heap: O(d log N) for d documents keeping top N; sort: O(d log d). With d ≤ ~10 documents the difference is negligible; sort is simpler | Heap: O(d log N); Sort: O(d log d) |
| **Stale-session detection** — find sessions idle ≥ timeout | Scan `ConcurrentHashMap` values, compare `lastSeenAt` to `now` | With ≤ 30 sessions a full scan every 30 s is trivially fast. A `PriorityQueue` ordered by `LastSeenAt` would give O(1) peek for the stalest but adds complexity for updates on every heartbeat — not worth it at this scale | Scan: O(s) where s = session count |
| **Operation counts by type** — group ops by INSERT/DELETE | `EnumMap<OpType, Long>` | Enum-indexed array under the hood → O(1) lookup, no hashing, compact | `get`/`merge`: O(1) |
