# Day 08 — Sprint 1 · Increment 4: Ranking & transactions

**Course topics:** subqueries contd., CTEs, window functions, transactions & ACID.
**Excel capstone column:** ranked reports + transactional operation script with rollback evidence.

## Agent does (say: `execute Day 8`)
1. Append to `sql/04_advanced_reports.sql` (section "Ranked"):
   - W1 `RANK()` documents by op count; `DENSE_RANK()` to show tie handling.
   - W2 `ROW_NUMBER() OVER (PARTITION BY DocumentID ORDER BY TakenAt DESC)` → latest snapshot per doc (compare with Day 6 R5).
   - W3 `LAG(AppliedAt)` per document → gap between consecutive ops; find bursts (< 1 s gaps).
   - W4 Running count of ops per document (`COUNT(*) OVER (… ROWS UNBOUNDED PRECEDING)`) = the revision number.
   - W5 CTE + window: top 3 editors per document.
   - W6 Recursive CTE: generate a minute-by-minute timeline and LEFT JOIN op counts (throughput chart data).
2. `sql/06_transactions.sql`:
   - T1 **Submit operation** = INSERT EditOperation + UPDATE Session.LastSeenAt → `START TRANSACTION … COMMIT`.
   - T2 Same but force a failure (invalid OpType) → `ROLLBACK`; show counts before/after are equal (**rollback evidence**).
   - T3 **Restore version** = INSERT backup snapshot + INSERT restored snapshot in one transaction; `SAVEPOINT` demo.
   - T4 Isolation demo notes: two Workbench tabs, `SELECT … FOR UPDATE` on a session row, explain what blocks.
3. `docs/sql-output/day08-ranked-and-tx.md` with outputs and the before/after counts.
4. Commit `feat(db): window-function reports and transaction scripts`.

## Verify
```powershell
mysql -u root -p CollabSpaceDB --table < sql\06_transactions.sql
```
T2 shows identical counts before and after.

## YOU do manually
1. Do T4 yourself with two Workbench tabs — screenshot the waiting query. This is a great demo moment.
2. Push. Stand-up. (DSA/Agile reassessment day if you needed it.)

## Understand it
- ACID: give a CollabSpace example for each letter.
- RANK vs DENSE_RANK vs ROW_NUMBER.
- Why does restore need a transaction?
- What isolation level is InnoDB's default and what does it prevent?
