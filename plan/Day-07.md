# Day 07 — Sprint 1 · Increment 3: Advanced reporting

**Course topics:** joins (self/multi-table), subqueries.
**Excel capstone column:** utilisation, inactive and performance reports → `advanced_reports.sql`.

## Agent does (say: `execute Day 7`)
1. `sql/04_advanced_reports.sql`:
   - A1 Documents never edited (NOT EXISTS).
   - A2 Inactive users: no session in the last N days (NOT IN / NOT EXISTS — show both, note the NULL trap with NOT IN).
   - A3 Most active editor per document (correlated subquery `= (SELECT MAX(...) …)`).
   - A4 Documents whose latest op is newer than their latest snapshot (needs a fresh snapshot) — subquery in WHERE.
   - A5 Stale sessions: still Active but `LastSeenAt < NOW(6) - INTERVAL 2 MINUTE` (this is the sweep's SQL).
   - A6 Users editing documents they don't own (self-join logic via Document.OwnerID ≠ Session.UserID).
   - A7 Average ops per session per document (subquery in FROM).
2. `docs/sql-output/day07-advanced.md` with real outputs.
3. Commit `feat(db): advanced reports`.

## Verify
```powershell
mysql -u root -p CollabSpaceDB --table < sql\04_advanced_reports.sql
```
A5 returns the ~5 stale seed sessions.

## YOU do manually
- Rewrite A3 yourself as a JOIN + GROUP BY version and compare results. Push. Stand-up.

## Understand it
- Correlated vs non-correlated subquery; which runs once per row?
- Why can `NOT IN` return nothing when the subquery has a NULL?
- `EXISTS` vs `IN` performance intuition.
