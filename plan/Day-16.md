# Day 16 — Sprint 3 · Increment 2: Functional analytics + OT merge engine

**Course topics:** lambdas, functional interfaces, method references, Optional, Date/Time API.
**Excel capstone column:** composable validation rules, null-safe lookups, time logic.
**Case-study tasks:** S3-T3 part 2 (2 analytics), S3-T6 (merge rules in memory).

## Goal
The heart of the project: edits from different sessions merge deterministically. Plus the two time/ranking analytics.

## Agent does (say: `execute Day 16`)
Branch `feature/merge-engine`.
1. Implement transform rules (ARCHITECTURE §3) via double dispatch in `InsertOperation`/`DeleteOperation` (`transformAgainst`, `transformInsert`, `transformDelete`), including **delete split** around a concurrent insert and the equal-position **tie-break by sessionId**. No `instanceof` anywhere.
2. `util/MergeUtil.java` (pure): `List<EditOperation> transform(EditOperation op, List<EditOperation> concurrent)` and `String apply(String text, List<EditOperation> ops)`.
3. `service/CollabEngine.java` (first version): `ConcurrentHashMap<Integer, DocState>`; `DocState` = `StringBuilder text`, `List<EditOperation> log`, `int revision`, `ReentrantLock lock`. `merge(docId, op)` follows ARCHITECTURE §3; uses the DAO (`ICollabSpaceService`) for sessions/docs; `Optional<DocState>` lookups.
4. `InMemoryCollabSpaceService.mergeOperation` uses `MergeUtil` against ops since `baseRevision`.
5. `CollabAnalytics`: `getStaleSessions(List<Session>, LocalDateTime now, Duration timeout)` (`>=` rule, D-07) and `getMostActiveDocuments(List<Document>, List<EditOperation>, int topN)` → `List<DocumentActivity>` sorted by count desc then id asc via `Comparator.comparingLong(...).reversed().thenComparing(...)`, returned with `List.copyOf`; topN ≤ 0 or empty → empty list.
6. Validation rules as `Predicate<EditOperation>` composed with `.and()` (e.g. `positionInRange.and(contentNotBlank)`), used by the engine before merging.
7. Tests: TC01, TC02, TC06 (draft), 2-way concurrent cases (insert/insert same pos, delete/delete overlap, insert inside delete), TC08 analytics (normal, empty, ties) (≈ 10 tests).

## Verify
```powershell
mvn -q test
```
All merge tests green; the agent prints a small worked example (two editors, start text, ops, result) in its report.

## YOU do manually
1. On paper, work through TC02 (insert "X" at 5 and delete 3 chars at 5 on "Hello World") in both orders — you must get the same answer as the test. **Most likely viva question.**
2. Push. Stand-up.

## Understand it
- What is Operational Transformation and why do we need it (vs. last-writer-wins)?
- Why does a tie-break by sessionId guarantee convergence for same-position inserts?
- Lambda vs anonymous class; what's a functional interface; `Comparator.thenComparing`.
- Why `Optional` for lookups but not for fields/parameters?
- `Duration` vs `Period`; `LocalDateTime` vs `Instant`.
