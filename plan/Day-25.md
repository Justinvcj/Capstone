# Day 25 — Hardening part 2: README, screenshots, rehearsal (course day: GenAI)

**Course topics:** AI output validation, responsible AI, GenAI review. Excel: *no capstone artifact required*.

## Agent does (say: `execute Day 25`)
1. Final `README.md`:
   - What CollabSpace is (problem → solution), feature list, architecture diagram (from ARCHITECTURE), tech stack with versions.
   - Setup: prerequisites, MySQL user, `sql/00_run_all.sql`, `db.properties` from template.
   - Run: `mvn -q exec:java`, in-memory mode, jar, Docker.
   - Tests: unit, integration, coverage; table TC01–TC10 → test class.
   - Screenshots (from `docs/screenshots/`).
   - Project structure tree, key design decisions (link DECISIONS.md), known limitations (link BUGS.md risks).
2. Fresh-clone test: clone into a temp folder, follow README exactly, report any step that fails, fix README.
3. Make sure no secret is tracked: `git ls-files` check for `db.properties`; scan for "password=" in tracked files.
4. Update `docs/DEMO_SCRIPT.md` with any trainer feedback from Day 22.
5. Commit `docs: final README`.

## Verify
- Fresh clone + README → app runs and tests pass.
- `git ls-files | Select-String db.properties` shows only the template.

## YOU do manually
1. Two full timed demo rehearsals. Record one on your phone and watch it.
2. Prepare answers for the viva list (all "Understand it" sections — skim them).
3. GenAI MCQ prep. Push.
