# Day 09 — Sprint 1 · Increment 5: Views, stored procedures, functions, cursors

**Course topics:** views, stored procedures & functions, cursors.
**Excel capstone column:** reporting views, transactional procedure, cursor-based follow-up job.

## Agent does (say: `execute Day 9`)
1. `sql/07_views.sql`:
   - `vw_live_presence` (DocumentID, Title, SessionID, UserName, LastSeenAt) for Active/Idle sessions.
   - `vw_document_activity` (DocumentID, Title, InsertCount, DeleteCount, TotalOps, LastOpAt).
   - `vw_session_summary` (SessionID, user, document, status, op count, idle seconds).
2. `sql/08_procedures.sql` (with `DELIMITER $$`):
   - `fn_document_op_count(p_doc INT) RETURNS INT DETERMINISTIC READS SQL DATA`.
   - `sp_open_session(IN p_doc, IN p_user, OUT p_session_id)` — validates doc exists (`SIGNAL SQLSTATE '45000'` "Document not found"), inserts session.
   - `sp_submit_operation(...)` — transactional insert op + heartbeat, with `DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END`; rejects non-Active sessions.
   - `sp_restore_version(IN p_doc, IN p_snapshot)` — transactional (Day 8 T3 as a procedure).
   - `sp_sweep_stale_sessions(IN p_timeout_seconds INT, OUT p_closed INT)` — **cursor** over stale sessions, marks each `Expired`, counts them (the DB twin of the Java sweeper).
3. Calls + expected outputs at the bottom of each file; outputs into `docs/sql-output/day09-views-procs.md`.
4. Commit `feat(db): views, procedures, function and cursor sweep`.

## Verify
```powershell
mysql -u root -p CollabSpaceDB < sql\07_views.sql
mysql -u root -p CollabSpaceDB < sql\08_procedures.sql
mysql -u root -p CollabSpaceDB -e "CALL sp_sweep_stale_sessions(120, @n); SELECT @n;"
```
`@n` ≈ number of stale seed sessions; a second call returns 0.

## YOU do manually
- Call each procedure once in Workbench, including one that fails (missing doc). Screenshot. Push. Stand-up.

## Understand it
- View vs table; can you UPDATE through `vw_live_presence`? why/why not?
- Procedure vs function; why `DETERMINISTIC`/`READS SQL DATA`?
- Cursor lifecycle: DECLARE → OPEN → FETCH loop with NOT FOUND handler → CLOSE. When is a set-based UPDATE better than a cursor?
