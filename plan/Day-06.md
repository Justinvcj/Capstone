# Day 06 — Sprint 1 · Increment 2: Reporting queries + constraint verification

**Course topics:** DML, joins.
**Excel capstone column:** core reports → `reports.sql` with documented output.
**Case-study tasks:** S1-T5 (verify the schema).

## Goal
Business reports on the seed data, and proof that every constraint accepts valid and rejects invalid rows.

## Agent does (say: `execute Day 6`)
1. `sql/03_reports.sql` — each query preceded by a comment: business question, expected shape.
   - R1 Live presence: active sessions per document with editor full names (INNER JOIN Session–User–Document).
   - R2 Operation count per document and per type (GROUP BY, conditional SUM).
   - R3 User activity: ops per user across all documents (JOIN through Session).
   - R4 Owner summary: documents per owner, including owners with 0 documents (LEFT JOIN).
   - R5 Latest snapshot per document (JOIN on MAX(TakenAt) via derived table).
   - R6 Sessions with zero operations (LEFT JOIN … IS NULL).
   - R7 DML demos: UPDATE a session's LastSeenAt (heartbeat), soft-close a session, DELETE attempt blocked by FK (expected error, commented).
2. `sql/05_verify_constraints.sql` — for **each** UNIQUE, CHECK, DEFAULT, FK: one valid insert (succeeds) + one invalid insert (expected error code in a comment, e.g. 1062 duplicate, 3819 check, 1452 FK). Wrapped in a transaction ending in `ROLLBACK` so seed data is untouched.
3. `docs/sql-output/day06-reports.md` — actual result tables (agent runs the queries with `mysql --table` and pastes results), plus the error messages from the invalid inserts.
4. Commit `feat(db): reporting queries and constraint verification`.

## Verify
```powershell
mysql -u root -p CollabSpaceDB --table < sql\03_reports.sql
mysql -u root -p CollabSpaceDB --force < sql\05_verify_constraints.sql
```
Every invalid insert errors with the expected code; every valid one succeeds; row counts unchanged afterwards.

## YOU do manually
1. Run 3 reports yourself in Workbench and change a filter. Screenshot R1 → `docs/screenshots/day06-presence.png`.
2. SQL assignment Q&A from the course. Push. Stand-up.

## Understand it
- INNER vs LEFT JOIN — which report needs LEFT and why?
- What does `GROUP BY` do with non-aggregated columns in MySQL 8 (ONLY_FULL_GROUP_BY)?
- Error 1452 vs 1062 vs 3819 — what triggers each?
