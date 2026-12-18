# DECISIONS — architecture decision log

Format: **ID — title** · status · why · consequences. Add new ones at the bottom; never delete, mark "superseded" instead.

---

**D-01 — JDK 25 LTS, Maven build** · Accepted
Case study says JDK 21+; course baseline says JDK 25 LTS. Use 25 (`maven.compiler.release=25`). Maven because it is standard for JUnit 5 + Mockito + Connector/J and IntelliJ imports it directly.
→ Everyone runs `mvn test`; no IDE-specific build.

**D-02 — Add a `service` package above `dao`** · Accepted
The case study puts `ICollabSpaceService` in `dao` and also demands "service-layer tests mock the dao interface" (TC09). That needs a layer that *uses* the DAO. The course plan's own structure is model/dao/service/app. So: `service.CollabEngine` uses `dao.ICollabSpaceService`.
→ Required names and packages stay exactly as specified; we only add one package. Logged in `DIFFS.md`.

**D-03 — Merge = server-side Operational Transformation with revision log** · Accepted
Central server per document (one lock), ops carry `baseRevision`, transform against ops applied since then. Deterministic tie-break by `sessionId`. Simple, explainable in a 10-minute demo, matches "transform against concurrent operations" in the spec.
Rejected: CRDT (too far from the `PositionIndex` schema), last-writer-wins (loses edits).
→ Known caveat: with 3+ mutually concurrent ops, position-based OT can fail the TP2 property in rare edge cases. Mitigation in BUGS.md B-R1 (randomised TC07 with fixed seeds; fallback = transform with tombstones).

**D-04 — `baseRevision` is transient (not a DB column)** · Accepted
Schema is fixed by the spec. Revision is derivable from op order in the DB `(AppliedAt, OperationID)`.

**D-05 — `DeleteOperation.Content` stores the deleted text** · Accepted
Delete length = `content.length()`. Keeps history precise and readable ("deleted 'abc' at 12"), allows undo later.

**D-06 — Status values** · Accepted
`'Active'`, `'Idle'`, `'Closed'` (explicit close), `'Expired'` (auto-closed by sweep). CHECK constraint enforces the set. Java enum `SessionStatus` maps to/from the DB text.

**D-07 — Stale rule is `>= 120 s`** · Accepted
TC03: 119 s → stays, 120 s → closed, 121 s → closed. `Duration.between(lastSeenAt, now).compareTo(timeout) >= 0`.

**D-08 — Section locks are in-memory only** · Accepted
No table in the spec. Locks belong to live sessions, so they must die with the process anyway. Sweep and `closeSession` release them.

**D-09 — Extra exception `SectionLockedException`** · Accepted
Spec requires ≥ 2 exceptions; a submit into another session's locked range needs a clear error. Also checked, also handled in `main`, also has a throw/no-throw test.

**D-10 — Submitting to a Closed session throws `SessionExpiredException`** · Accepted
Message distinguishes: `"Session 7 has expired (idle 130 s)"` vs `"Session 7 is closed"`. Avoids inventing another exception.

**D-11 — SQL errors wrapped in `IllegalStateException(msg, cause)`** · Accepted
Keeps the 8 method signatures small (`throws` only domain exceptions). Cause is preserved (H19). `main` catches `Exception` last.

**D-12 — Current content = latest snapshot + later ops** · Accepted
Gives `getDocumentSnapshot` and `restoreVersion` a clean definition. Restore inserts a backup snapshot + restored snapshot in one transaction (two rows → transaction requirement satisfied).

**D-13 — Hot path is in-memory; DB writes are async batches** · Accepted
Latency target (< 300 ms) must not depend on disk. `PersistenceFlusher` uses `addBatch/executeBatch` (satisfies the batch requirement).

**D-14 — Dashboard rendering** · Accepted
Use ANSI clear (`\033[H\033[2J`) when `System.console() != null`; else print a separator line. Dashboard runs until the user presses Enter, then returns to the menu (avoids reading input while printing).

**D-15 — Inject `java.time.Clock`** · Accepted
Every time-based rule (sweep, expiry, AppliedAt) takes a `Clock`, so tests set time exactly (TC03) without sleeping.

**D-16 — Table names `User` and `Session` quoted with backticks** · Accepted
They are MySQL keywords/function names; backticks avoid surprises. Names stay exactly as spec'd.

**D-17 — `Document.CreatedAt` is `DATE`** · Accepted (flagged)
Spec column type is DATE although its description says "date and time". We follow the type. Java: `LocalDate`. Raise with trainer if they want DATETIME.

**D-18 — Integration tests tagged `@Tag("integration")`** · Accepted
Default `mvn test` excludes them (no DB needed). Run with `mvn test -Dgroups=integration` against a separate `CollabSpaceDB_test`.

**D-19 — Git from Day 1, GitHub by default** · Accepted (pending clarification)
Case study says GitHub link; course plan mentions GitLab. Default GitHub; switch remote if the trainer wants GitLab.

**D-20 — Base package `com.collabspace`** · Accepted
