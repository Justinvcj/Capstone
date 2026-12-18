# Day 05 — Sprint 1 · Increment 1: Database design

**Course topics:** intro to databases, normalization, managing databases/tables, DML.
**Excel capstone column:** schema with keys, constraints and seed data → `schema.sql` + `seed_data.sql`.
**Case-study tasks:** S1-T2 (ER diagram), S1-T3 (DDL), S1-T4 (sample data).

## Goal
`CollabSpaceDB` created exactly per `docs/MODELS.md`, filled with valid seed data, ER diagram exported.

## Before you start — YOU do manually *(before)*
1. MySQL 8.4 running; Workbench connects as root.
2. In Workbench run the user creation from `docs/ENV.template.md` §3 (pick your own password, keep it safe — **not** in Git).

## Agent does (say: `execute Day 5`)
1. `sql/01_schema.sql`:
   - `DROP DATABASE IF EXISTS CollabSpaceDB; CREATE DATABASE CollabSpaceDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci; USE CollabSpaceDB;`
   - 5 tables in FK order with every column, PK, FK (named `fk_<child>_<parent>`), UNIQUE, DEFAULT, CHECK (named `chk_…`), index `idx_editop_doc_applied`. `ENGINE=InnoDB`. Backticks on `` `User` `` and `` `Session` ``.
   - Comments on each table explaining purpose.
2. `sql/02_seed_data.sql`:
   - Starts with `SET FOREIGN_KEY_CHECKS=0; TRUNCATE …; SET FOREIGN_KEY_CHECKS=1;` (re-runnable).
   - 12 users, 10 documents, 30 sessions (mix of statuses; ~5 sessions with LastSeenAt older than 2 minutes but still `Active` so the sweep has work), 240 edit operations (≈70/30 insert/delete, positions valid for each document's text, timestamps increasing), 15 snapshots.
   - Realistic content (meeting notes, specs) — no lorem ipsum.
3. `docs/ER_DIAGRAM.md` with the Mermaid ER diagram (from MODELS.md) + relationship table.
4. `docs/NORMALIZATION.md` — show the 5 tables are in 3NF: list functional dependencies, why no partial/transitive dependencies; one example of a denormalised design you rejected (e.g. storing editor names in EditOperation).
5. Commit `feat(db): CollabSpaceDB schema and seed data`.

## Verify (agent runs, or tells you to run in Workbench)
```powershell
mysql -u root -p < sql\01_schema.sql
mysql -u root -p CollabSpaceDB < sql\02_seed_data.sql
mysql -u root -p CollabSpaceDB --table < sql\99_row_counts.sql
```
(Agent also creates `sql/99_row_counts.sql` — one `SELECT … COUNT(*)` per table with `UNION ALL`. A script file avoids PowerShell eating the backticks around `User`/`Session`.)
Counts ≥ 10 each, EditOperation ≥ 200. `SHOW CREATE TABLE EditOperation` shows the index.

## YOU do manually *(after)*
1. Workbench → Database → **Reverse Engineer** → CollabSpaceDB → export the diagram as PNG → `docs/screenshots/er-diagram.png`. This is the "ER diagram" deliverable.
2. Browse each table in Workbench; read 5 rows of EditOperation and check positions make sense.
3. JIRA: move today's stories to Done. Stand-up note. Push.

## Understand it
- 1NF/2NF/3NF in your own words with an example from this schema.
- Why is `EditOperation.OperationID` BIGINT but others INT?
- Why an index on `(DocumentID, AppliedAt)` — which query uses it? Why that column order?
- What does `ON DELETE RESTRICT` protect here?
- Why DATETIME(6)?
