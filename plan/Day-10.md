# Day 10 — Sprint 1 CLOSE: Triggers + database layer complete

**Course topics:** triggers; Stage 1 capstone discussion.
**Excel capstone column:** audit + guard triggers, DB layer complete, Sprint Review/Retro, velocity.
**Case-study tasks:** S1-T6 (sprint review, tag `sprint-1`).

## Agent does (say: `execute Day 10`)
1. `sql/09_triggers.sql`:
   - Table `SessionAudit` (extra, see MODELS §1).
   - `trg_session_status_audit` AFTER UPDATE ON `Session` → insert into SessionAudit when Status changes.
   - `trg_editop_touch_session` AFTER INSERT ON EditOperation → set Session.LastSeenAt = NEW.AppliedAt (heartbeat).
   - `trg_editop_block_closed` BEFORE INSERT ON EditOperation → `SIGNAL` if the session is Closed/Expired (DB-level twin of `SessionExpiredException`).
   - Tests at bottom: insert op on active session (ok, LastSeenAt moved), on expired session (error), status change → audit row.
2. `sql/00_run_all.sql` — `SOURCE` each script in order (01, 02, 07, 08, 09; reports excluded) so a fresh DB is one command. Note in README: run from the `sql` folder.
3. `docs/agile/SPRINT-1-REVIEW.md` — what was delivered vs committed, demo script (5 minutes: schema → seed counts → 2 reports → transaction rollback → procedure sweep → trigger), velocity.
4. Append Sprint 1 retro to `docs/agile/RETRO.md`.
5. Tick CHECKLIST A-1 and C-5…C-10. Commit `feat(db): triggers and run-all script` and tag **`sprint-1`**.

## Verify
```powershell
cd sql
mysql -u root -p < 00_run_all.sql
mysql -u root -p CollabSpaceDB --force < 09_triggers.sql
cd ..
git tag
```
Fresh rebuild has no errors; trigger tests behave as commented.

## YOU do manually
1. **Sprint 1 demo** to the trainer using SPRINT-1-REVIEW.md. Note feedback in `RETRO.md`.
2. JIRA: complete Sprint 1, note velocity, re-prioritise backlog.
3. `git push --follow-tags`.
4. Start revising SQL for the MySQL MCQ + coding challenge (Day 11).

## Understand it
- BEFORE vs AFTER trigger; `NEW`/`OLD`.
- Why can a trigger make the Java code simpler — and why can it be dangerous (hidden logic)?
- How would you disable the guard trigger if it blocked a legitimate admin fix?
