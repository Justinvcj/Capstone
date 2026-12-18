# Day 17 — Sprint 3 · Increment 3: Exceptions + Streams + refactor

**Course topics:** exception handling, Stream API, Collectors.
**Excel capstone column:** analytics layer reconciled against SQL reports.
**Case-study tasks:** S3-T2 (exceptions), S3-T7 (code review & refactor).

## Goal
Custom exceptions are thrown from the right places with good messages; analytics use streams and match the SQL reports.

## Agent does (say: `execute Day 17`)
Branch `feature/exceptions-streams`.
1. `exception/DocumentNotFoundException`, `SessionExpiredException`, `SectionLockedException` — checked, `(String)` + `(String, Throwable)` constructors, messages like `"Document 42 not found"`, `"Session 7 has expired (idle 130 s)"`, `"Session 7 is closed"`, `"Range 10–20 of document 3 is locked by session 5"`.
2. Throw them from `InMemoryCollabSpaceService` and `CollabEngine`: unknown doc → DocumentNotFound; submit on Closed/Expired or idle ≥ timeout → SessionExpired (lazily mark Expired); op overlapping another session's lock → SectionLocked. **Never from MainModule.**
3. Refactor `CollabAnalytics` to streams: `filter`, `Collectors.groupingBy(…, () -> new EnumMap<>(OpType.class), counting())`, `sorted(...).limit(topN)`, `partitioningBy` (open vs not), `summarizingLong` (ops per session). Keep the Day 15 loop versions in a test to compare results.
4. `service/ReconciliationReport.java` + test: computes R2/A3/W1 equivalents from the in-memory seed; `docs/sql-output/day17-reconciliation.md` compares with the Day 6–8 SQL outputs (same numbers for the same seed subset).
5. Code review pass (S3-T7): naming, duplicated code, long methods; list changes in DIFFS.
6. Tests: TC04, TC05 (type **and** message), SectionLocked throw/no-throw, each exception's no-throw case (≈ 7 tests).

## Verify
```powershell
mvn -q test
```

## YOU do manually
- Read every `throw` site — say why that layer is the right one to throw from. Push. Stand-up.

## Understand it
- Checked vs unchecked; why the case study wants `extends Exception`.
- Why keep the cause (`super(msg, cause)`) — what do you lose without it?
- Why throw from the service, not the menu?
- Intermediate vs terminal stream ops; laziness; why not modify shared state inside `forEach`.
- `groupingBy` + downstream collector.
