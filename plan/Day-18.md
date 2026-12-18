# Day 18 — Sprint 3 CLOSE + Sprint 4 start: Real-time pipeline, PropertyUtil, DBConnection

**Course topics:** threads, JDBC & best practices; Stage 2 capstone discussion.
**Excel capstone column:** persistence layer begins (JDBC, Executor framework).
**Case-study tasks:** S3-T4 (stream + queue), S3-T5 (sweep, aggregation, fan-out), S3-T8 (review, tag `sprint-3`), S4-T1 (settings + PropertyUtil), S4-T2 (DBConnection).

> Biggest day of the project. If time runs out, finish the pipeline (part A) today and move part B to Day 20 morning.

## Before you start — YOU do manually *(before)*
1. Copy `src/main/resources/db.properties.template` → `db.properties`, put in the `collab_app` password from Day 5. Confirm `git status` does **not** show it.

## Agent does (say: `execute Day 18`)
Branch `feature/realtime-pipeline`.

### Part A — pipeline (in-memory, no DB)
1. `service/realtime/OperationEnvelope` (record), `SessionMailbox` (per session, keeps last state + revision).
2. `EditorProducer` — `Runnable` per session: loop while running → sleep random 20–150 ms (typing rate) → build random Insert/Delete valid for its last-seen text and `baseRevision` → `queue.offer(env, 50, ms)`. Some producers can be told to "drop" (stop without closing) to exercise the sweep.
3. `MergeWorkerPool` — N workers `take()` → `engine.submit(...)` → on success fan-out; exceptions logged + counted, never kill the worker.
4. `BroadcastFanOut` — for each other active session of the doc: `CompletableFuture.runAsync(() -> mailbox.deliver(state), executor)`; `allOf(...).thenRun(() -> latency.record(nanoTime - submittedNanos))`.
5. `LatencyRecorder` (count, max, p50, p95 from a bounded reservoir), `ThroughputCounter` (sliding 1 s window → ops/sec).
6. `StaleSessionSweeper` — `scheduleAtFixedRate` every 30 s (configurable for tests): `analytics.getStaleSessions(...)` → mark Expired, release locks, remove presence; `sweepOnce()` callable directly for tests.
7. `PresenceAggregator` — `supplyAsync` per open doc + `allOf` → `List<PresenceEntry>`.
8. `PersistenceFlusher` — buffer merged ops, every 500 ms or 100 ops call `IOperationRecorder.recordBatch` (a no-op/in-memory recorder for now).
9. `Pipeline` — builds and starts all above (virtual-thread executor for producers), `close()` stops in order: producers → drain queue → workers → flusher (final flush) → sweeper.
10. `main/PipelineDemo` — run 30 editors × 10 docs for 20 s printing ops/sec, latency max/p95, presence every 2 s.

### Part B — DB connection
11. `util/PropertyUtil.getPropertyString()` — reads `db.properties` from the classpath, builds the JDBC URL (ENV.template §1); `getUser()`/`getPassword()` helpers; clear error if file missing.
12. `util/DBConnection` — `private static Connection connection; public static synchronized Connection getConnection()` (re-creates if closed/invalid).
13. `main/DbCheck` — prints server version + row counts using `PreparedStatement`.

14. Tests: sweeper with fixed `Clock` (TC03 parameterised 119/120/121), presence aggregator, throughput window, PropertyUtil URL building (≈ 6 tests).
15. `docs/agile/SPRINT-3-REVIEW.md`; merge; tag **`sprint-3`**.

## Verify
```powershell
mvn -q test
mvn -q exec:java "-Dexec.mainClass=com.collabspace.main.PipelineDemo"
mvn -q exec:java "-Dexec.mainClass=com.collabspace.main.DbCheck"
```
PipelineDemo shows rising op counts, latency max well under 300 ms, no exceptions; DbCheck prints counts.

## YOU do manually
1. **Sprint 3 demo** (services, exceptions, pipeline running). Feedback → RETRO.md.
2. Run PipelineDemo and watch it; change `-Dcollab.editors=60` and see latency move.
3. JIRA: close Sprint 3, start Sprint 4. Push with tags. Stand-up.

## Understand it
- Platform thread vs virtual thread; why virtual threads fit 30+ sleepy producers.
- Why a **bounded** queue (back-pressure) and what `offer(timeout)` does when full.
- `ExecutorService` vs `ScheduledExecutorService`; `scheduleAtFixedRate` vs `WithFixedDelay`.
- `CompletableFuture.allOf` — what it returns and how you get results.
- Why per-document `ReentrantLock` instead of one global lock?
- Why is a static shared `Connection` risky with threads (BUGS B-R7)?
