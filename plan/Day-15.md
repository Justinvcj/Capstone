# Day 15 — Sprint 3 · Increment 1: Service interface + in-memory data layer

**Course topics:** Collections, generics, Comparable/Comparator.
**Excel capstone column:** collections-based service layer; Sprint 3 planning.
**Case-study tasks:** S3-T1 (interface), S3-T3 part 1 (2 analytics), S3-T6 start (rules in memory).

## Goal
`ICollabSpaceService` with all 8 methods exists, an in-memory implementation works on collections, and the first two analytics are done.

## Agent does (say: `execute Day 15`)
Branch `feature/service-interface`.
1. `dao/ICollabSpaceService.java` — the 8 methods with Javadoc (signatures in PRD §5.3). Declare `throws DocumentNotFoundException` / `SessionExpiredException` — create those two exception classes now as minimal stubs (completed on Day 17).
2. `dao/IOperationRecorder.java` — `void recordBatch(List<EditOperation> ops)`.
3. `dao/InMemoryCollabSpaceService.java` — `ConcurrentHashMap`s for users, docs, sessions, ops per doc (`List`), snapshots per doc (`TreeMap<LocalDateTime, DocumentSnapshot>`), section locks; `AtomicInteger`/`AtomicLong` id generators; constructor takes a `Clock`; `seedDemoData()` loads a small dataset mirroring `02_seed_data.sql`. Implement: openSession, closeSession (releases locks), getDocumentSnapshot (latest snapshot + later ops), lockSection/unlockSection (overlap via `SectionLock.overlaps`), restoreVersion. Submit/merge are simple appends for now (OT on Day 16).
4. `service/CollabAnalytics.java` — `getSessionsByStatus(List<Session>, SessionStatus)` and `getOperationCountByType(List<EditOperation>)` → `Map<OpType, Long>` (EnumMap, every type present, 0 if none). Null/empty input → empty result. Plain loops today (streams Day 17 — you'll compare).
5. Tests for the in-memory DAO (open/close/lock overlap/restore) and both analytics incl. empty list (≈ 8 tests).
6. PR → merge.

## Verify
```powershell
mvn -q test
```

## YOU do manually
- Sprint 3 planning in JIRA if not done. Read the interface Javadoc — explain all 8 methods in one sentence each. Stand-up. Push.

## Understand it
- List vs Set vs Map, and which each field uses and why.
- `HashMap` vs `TreeMap` vs `EnumMap` vs `ConcurrentHashMap`.
- Generics: why `List<EditOperation>` can hold an InsertOperation; what `? extends` would mean.
- Comparable vs Comparator — where you'd use each.
