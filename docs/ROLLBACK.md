# ROLLBACK — how to undo safely

## 1. Code (Git)
Every day ends with a commit; every sprint ends with a tag.

| Situation | Command (PowerShell) |
|---|---|
| Undo uncommitted changes to one file | `git restore path\to\File.java` |
| Throw away **all** uncommitted changes (careful) | `git stash push -m "backup before reset"` then decide; prefer stash over `reset --hard` |
| Undo the last commit but keep the changes | `git reset --soft HEAD~1` |
| Undo a pushed commit (safe, makes a new commit) | `git revert <sha>` |
| Go back to the end of a sprint to compare | `git switch --detach sprint-2` (return with `git switch main`) |
| Restore one file from a sprint tag | `git restore --source sprint-2 -- src\main\java\...\File.java` |
| A day went badly, start the day over | `git switch -c redo-day-NN <last-good-sha>` |

Rules: never `push --force` to `main`; never rewrite a tag that was already shown to the trainer.

## 2. Database
All scripts are re-runnable from scratch.

| Situation | Action |
|---|---|
| Schema broken / want clean DB | run `sql/00_run_all.sql` (drops and recreates `CollabSpaceDB`, then all scripts in order) |
| Only data messed up | re-run `sql/02_seed_data.sql` (it truncates in FK-safe order first) |
| Test DB dirty | run `sql/00_run_all.sql` against `CollabSpaceDB_test` (change the `USE`) or let integration tests clean up their own rows |
| Need a backup before a risky change | `mysqldump -u root -p CollabSpaceDB > backup\CollabSpaceDB_YYYYMMDD.sql` |
| Restore that backup | `mysql -u root -p CollabSpaceDB < backup\CollabSpaceDB_YYYYMMDD.sql` |

`backup/` is git-ignored.

## 3. In the app (runtime)
| Situation | Action |
|---|---|
| A document got garbled during a demo | Menu → Restore → pick an earlier snapshot (`restoreVersion`, transactional) |
| A failed restore | transaction rolls back automatically; the document is unchanged |
| Pipeline stuck | Menu → 0 Exit (graceful shutdown flushes the buffer); restart |
| DB down at startup | app starts in in-memory mode with a warning (`collab.inMemory`), so the demo can continue |

## 4. Dependencies
If a dependency upgrade breaks the build: revert `pom.xml` to the last tag (`git restore --source sprint-N -- pom.xml`) and record it in `BUGS.md`.

## 5. Agent-made changes
If an AI agent's day execution went wrong: `git diff` to inspect, `git restore .` to discard, then re-run "execute Day N" with a note about what went wrong. `DIFFS.md` tells you what each day was supposed to change.
