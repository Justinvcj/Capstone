# Day 20 — Java coding challenge + JDBC service implementation

**Course topics:** Java coding challenge (platform). No new topic.
**Case-study tasks:** S4-T3 (impl group 1), S4-T4 (impl group 2), batch + transactions.

## Goal
`CollabSpaceServiceImpl` implements all 8 methods against MySQL with `PreparedStatement`, batch recording, and transactions.

## YOU do manually *(first)*
1. The Java coding challenge — **no AI**. Revise collections/streams/exceptions before.

## Agent does (say: `execute Day 20`) — after the challenge
Branch `feature/jdbc-service`.
1. `dao/CollabSpaceServiceImpl implements ICollabSpaceService, IOperationRecorder`:
   - `private static Connection connection;` assigned in the constructor via `DBConnection.getConnection()` (H16). Constructor also takes a `Clock` and timeout.
   - SQL in `private static final String` text blocks; backticked `` `User` ``/`` `Session` ``.
   - `openSession` — check doc exists (else `DocumentNotFoundException`), INSERT with `RETURN_GENERATED_KEYS`.
   - `closeSession` — UPDATE status 'Closed', release in-memory locks.
   - `submitOperation` — load session; Closed/Expired or idle ≥ timeout → `SessionExpiredException` (mark Expired); else **transaction**: INSERT op + UPDATE LastSeenAt; commit/rollback; restore auto-commit in `finally`.
   - `mergeOperation` — SELECT ops since base (ordered by AppliedAt, OperationID) → `MergeUtil.transform` → INSERT transformed op(s).
   - `getDocumentSnapshot` — latest snapshot + later ops → `MergeUtil.apply`.
   - `lockSection` / `unlockSection` — in-memory static `ConcurrentHashMap` (D-08).
   - `restoreVersion` — **transaction**: verify snapshot belongs to doc, INSERT backup snapshot, INSERT restored snapshot.
   - `recordBatch` — `addBatch()` per op, `executeBatch()`, one transaction.
   - Every `SQLException` wrapped with cause (D-11). All statements/result sets in try-with-resources. Methods `synchronized` (B-R7).
2. Extra read methods the menu needs (in the impl, not the interface): `listDocuments`, `listSnapshots(docId)`, `listSessions`, `listUsers`.
3. Integration tests `@Tag("integration")` in `CollabSpaceServiceImplIT` against `CollabSpaceDB_test`: each method once happy-path + one failure; clean up rows they create.
4. Wire `Pipeline` to use `CollabSpaceServiceImpl` as `IOperationRecorder` when not in-memory mode.

## Verify
```powershell
mvn -q test
mvn -q test "-Dgroups=integration"
```
(Second command needs `src/test/resources/db-test.properties` and `CollabSpaceDB_test` built with `00_run_all.sql` — agent tells you the exact steps if missing.)

## YOU do manually
1. Create the test DB: edit a copy of `00_run_all.sql`/`01_schema.sql` to `CollabSpaceDB_test`, run it; create `db-test.properties`.
2. In Workbench, watch `EditOperation` row count grow while PipelineDemo runs in DB mode.
3. Push. Stand-up.

## Understand it
- `Statement` vs `PreparedStatement` — SQL injection example.
- `setAutoCommit(false)` / `commit` / `rollback` — why restore auto-commit in `finally`.
- `addBatch/executeBatch` and why `rewriteBatchedStatements=true` speeds it up.
- `RETURN_GENERATED_KEYS`.
- try-with-resources: what gets closed, in what order.
