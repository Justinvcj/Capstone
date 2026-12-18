# Day 21 — Git deep-dive + MainModule dashboard

**Course topics:** version control, Git terminology, branching strategies, code review.
**Excel capstone column:** branch-per-story history, a resolved conflict, a reviewed PR, tagged sprint releases.
**Case-study tasks:** S4-T5 (MainModule), S4-T6 (validation & exception handling), S4-T10 start (README).

## Goal
The real console app: pipeline starts on launch, live dashboard + full menu, never crashes. Git history shows PRs and one resolved conflict.

## Agent does (say: `execute Day 21`)
Branch `feature/main-module`.
1. `main/MainModule` (CollabSpaceApp):
   - Startup: try DB (`CollabSpaceServiceImpl`); on failure print warning and use `InMemoryCollabSpaceService` (D-14 / ROLLBACK §3). Load docs into `CollabEngine`, start `Pipeline`.
   - Menu (FLOW §6), each action in its own method, each wrapped in `try { … } catch (DocumentNotFoundException | SessionExpiredException | SectionLockedException e) { print } catch (IllegalArgumentException e) {…} catch (Exception e) { print "Unexpected: " + e.getMessage() }`.
   - Input helpers `readInt(prompt, min, max)`, `readText(prompt, maxLen)` — re-prompt on bad input.
   - **Dashboard** (option 1): scheduled refresh every 2 s until Enter: (1) presence per doc via `PresenceAggregator`, (2) ops merged/sec + total + latency p95/max, (3) 5 most recently active docs (by last op time), (4) hint "press Enter, then 4 to restore". Rendered with `TextTable`; ANSI clear when `System.console()!=null`.
   - Restore (option 4): list snapshots → choose → `restoreVersion` → `engine.reload(docId)` → broadcast.
   - Latency benchmark (option 10): runs the TC10 scenario and prints stats.
   - Exit: `pipeline.close()`, final flush, close connection.
2. Shutdown hook so Ctrl+C also flushes.
3. README draft: prerequisites, DB setup (`00_run_all.sql`), `db.properties`, run, tests, troubleshooting.
4. **Git exercise (agent prepares, you perform):** agent writes `docs/GIT_EXERCISE.md` with exact commands to (a) create `feature/readme-a` and `feature/readme-b` that edit the same README line, (b) merge one, (c) merge the other → conflict, (d) resolve, commit, (e) open PR for `feature/main-module`, review, merge with `--no-ff`, (f) `git log --graph --oneline --all` screenshot.

## Verify
```powershell
mvn -q test
mvn -q exec:java
```
Manual script: dashboard shows all 4 parts; enter garbage everywhere; restore a doc; submit to an expired session (friendly message); exit cleanly.

## YOU do manually
1. Do `GIT_EXERCISE.md` yourself (this is the course's Git deliverable — do it by hand). Screenshot the graph → `docs/screenshots/git-graph.png`.
2. Run the app in **Windows Terminal** (`mvn -q exec:java`) and take dashboard screenshots → `docs/screenshots/dashboard.png`, `restore.png`, `menu.png`.
3. Git/Cloud MCQ prep. Push with tags. Stand-up.

## Understand it
- merge vs rebase; fast-forward vs `--no-ff`; what a merge conflict really is.
- Branching strategy you used (feature branches off main) and why.
- How MainModule guarantees "never crashes".
- Why the dashboard blocks menu input while it renders.
