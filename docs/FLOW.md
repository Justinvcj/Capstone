# FLOW — how things move through CollabSpace

Diagrams are Mermaid (render on GitHub, IntelliJ Markdown preview, or mermaid.live).

## 1. Operation lifecycle (the hot path)

```mermaid
sequenceDiagram
    participant P as EditorProducer (virtual thread)
    participant Q as ArrayBlockingQueue
    participant W as MergeWorker
    participant E as CollabEngine
    participant B as BroadcastFanOut
    participant M as Other sessions' mailboxes
    participant L as LatencyRecorder
    participant F as PersistenceFlusher
    participant DB as MySQL (batch)

    P->>Q: offer(envelope{op, sessionId, submittedNanos})
    Q->>W: take()
    W->>E: submit(sessionId, op)  // checks session active + heartbeat
    E->>E: lock(doc); transform vs log[baseRev..]; apply; rev++; unlock
    E->>B: merged(docId, newState, revision)
    par to each other active session
        B->>M: deliver(state)
    end
    B->>L: record(now - submittedNanos) when allOf completes
    E->>F: enqueue(transformed op)
    F->>DB: every 500 ms / 100 ops: INSERT … addBatch / executeBatch
```

## 2. Session state machine

```mermaid
stateDiagram-v2
    [*] --> Active: openSession()
    Active --> Active: submitOperation() / heartbeat (LastSeenAt = now)
    Active --> Idle: no op for 30 s (display only)
    Idle --> Active: submitOperation()
    Active --> Closed: closeSession()
    Idle --> Closed: closeSession()
    Active --> Expired: sweep, idle >= 120 s
    Idle --> Expired: sweep, idle >= 120 s
    Closed --> [*]
    Expired --> [*]
```
On `Closed` / `Expired`: release all section locks held by that session; remove from presence.
Submitting to `Closed`/`Expired` → `SessionExpiredException`.

## 3. Stale-session sweep (every 30 s)

```mermaid
flowchart TD
    T[Scheduler tick] --> S[Get Active/Idle sessions]
    S --> F{now - LastSeenAt >= 120 s?}
    F -- no --> K[keep]
    F -- yes --> X[status = Expired]
    X --> U[release section locks]
    U --> P[remove from presence]
    P --> D[(UPDATE Session SET Status='Expired' … in a transaction)]
```

## 4. Presence aggregation (dashboard refresh)

```mermaid
flowchart LR
    R[refresh every 2 s] --> A1[supplyAsync doc 1 → editors]
    R --> A2[supplyAsync doc 2 → editors]
    R --> An[supplyAsync doc n → editors]
    A1 & A2 & An --> J[CompletableFuture.allOf → List PresenceEntry]
    J --> V[render dashboard]
```

## 5. Restore version (menu option)

```mermaid
sequenceDiagram
    participant U as Console user
    participant M as MainModule
    participant S as ICollabSpaceService (JDBC)
    participant DB as MySQL
    U->>M: choose "Restore", enter docId + snapshotId
    M->>S: restoreVersion(docId, snapshotId)
    S->>DB: BEGIN
    S->>DB: SELECT snapshot (must belong to docId) else DocumentNotFoundException
    S->>DB: INSERT backup snapshot (current text, now)
    S->>DB: INSERT restored snapshot (chosen content, now + 1 µs)
    S->>DB: COMMIT (ROLLBACK on any error)
    S-->>M: true
    M->>M: engine.reload(docId) → broadcast new state
    M-->>U: "Document 3 restored to snapshot 12"
```

## 6. Console menu flow

```
CollabSpaceApp start
  ├─ load db.properties, connect (fallback: in-memory mode with a warning)
  ├─ load documents → CollabEngine
  ├─ start Pipeline (producers, workers, sweeper, flusher)
  └─ MENU loop
       1  Live dashboard (presence · ops/sec · 5 recent docs)  [Enter to return]
       2  Show document text
       3  List snapshots of a document
       4  Restore document to snapshot
       5  Open session (docId, userId)
       6  Close session
       7  Submit manual edit (insert/delete)
       8  Lock / unlock section
       9  Analytics report (by status, by op type, stale, top N)
       10 Latency benchmark (30 editors × 10 docs)
       0  Exit (stop pipeline, flush, close connection)
     every choice wrapped in try/catch → friendly message → back to menu
```

## 7. Day-by-day build flow
See `../plan/PLAN.md`.
