# BUGS — bug log and known risks

## How to log a bug
```
### B-NNN — short title
- Found: Day N, where (class / script / menu option)
- Steps: 1. … 2. …
- Expected: …
- Actual: …   (paste the error / stack trace top lines)
- Cause: …
- Fix: commit <sha>, test that now covers it: <TestClass#method>
- Status: Open | Fixed | Won't fix (why)
```
Rule: every fixed bug gets a regression test.

## Open bugs
_None yet._

## Fixed bugs
_None yet._

## Known risks (watch for these)

### B-R1 — OT convergence with 3+ concurrent ops (TP2)
Position-based OT guarantees convergence for 2 concurrent ops (TP1). With many mutually concurrent ops arriving in different orders, rare edge cases (insert inside a range deleted by another op while a third op inserts at the same point) can diverge.
- Mitigation: `ConvergenceTest` (TC07) runs many random permutations with fixed seeds; deletes are split around concurrent inserts; equal-position inserts tie-break by sessionId.
- Fallback if a seed fails: switch `MergeUtil` to a tombstone model (deleted chars kept as hidden markers until no concurrent op references them).

### B-R2 — Latency test flakiness (TC10)
Timing tests can fail on a busy laptop. Mitigations: warm-up phase (discard first 1 s), measure with `System.nanoTime`, assert **max < 300 ms** over a fixed run (e.g. 5 s), keep DB out of the hot path, worker pool = available processors, no `System.out` in the hot path.

### B-R3 — Mockito on JDK 25 (dynamic agent warning)
Recent JDKs warn about agents loaded at runtime. If Mockito prints the warning or fails, configure surefire with `-javaagent:${org.mockito:mockito-core:jar}` (using `maven-dependency-plugin:properties`). Resolve on Day 19.

### B-R4 — `User` / `Session` table names
They are MySQL keywords. Always backtick: `` `User` ``, `` `Session` ``, in SQL scripts *and* Java SQL strings.

### B-R5 — Time precision and timezone
Use `DATETIME(6)` + `LocalDateTime`; set `serverTimezone=UTC` in the URL and use `Clock.systemUTC()` in the app, or timestamps will shift by 5:30.

### B-R6 — Console input while dashboard prints
Reading `Scanner` input while another thread prints garbles the screen. Dashboard mode blocks the menu until Enter (D-14).

### B-R7 — Static shared `Connection` across threads
A single JDBC `Connection` is not safe for concurrent use. Only the `PersistenceFlusher` thread and the menu thread use the DB, and DAO methods are `synchronized` on the connection. Document this as a known trade-off of the spec's "static connection" rule.

### B-R8 — CHECK constraints silently ignored?
MySQL 8.0.16+ enforces CHECK. Verify in `05_verify_constraints.sql` that an invalid `Status` is rejected (error 3819).
