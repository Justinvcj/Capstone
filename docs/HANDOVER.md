# HANDOVER — current state (read this first every session)

> Updated at the **end** of every day by whoever (you or the agent) did the work. Keep it short and true.

## Status
- **Last completed day:** Day 2 (problem framing, DS decision table, 4 labs)
- **Next day to execute:** Day 3
- **Current sprint:** Phase 0 — Problem framing complete
- **Build:** no Maven project yet (Day 12); labs run with `java labs/day0N/X.java`
- **Tests:** 0 (JUnit starts Day 12)
- **DB:** not created
- **Last tag:** none

## What exists
- Planning docs in `docs/`, day plans in `plan/`, agent rules in `CLAUDE.md` / `AGENTS.md`, study guide `LEARNING.md`.
- Git repo on branch `main`, remote `origin` = `https://github.com/Justinvcj/Capstone.git`.
- Layered folder skeleton under `src/` (empty, `.gitkeep`).
- `labs/day01/`: OpSearch, OpSort, DuplicateSessions, TopDocuments, UndoStack + COMPLEXITY.md.
- `labs/day02/`: IntervalLocks, SlidingThroughput, SnapshotLookup, PresenceGraph + COMPLEXITY.md.
- `docs/PROBLEM_FRAMING.md`: problem statement, stakeholders, entity list, assumptions, DS decision table.

## What's in progress / half-done
- Nothing.

## Blockers
- None for Day 3.
- Machine setup still to do: **Maven** is not installed (needed Day 12). **MySQL 8.4** is installed but `mysql` is not on PATH — add `C:\Program Files\MySQL\MySQL Server 8.4\bin` to PATH before Day 5.

## Open questions (for the trainer / you)
1. GitHub or GitLab for the submission repo? (default: GitHub — D-19)
2. Is adding the `service` package OK? (D-02)
3. Is `Document.CreatedAt` meant to be DATE or DATETIME? (D-17)
4. Will the evaluation run on JDK 25, or must it compile on JDK 21? (we use nothing 22+-only unless noted)

## Notes for the next session
- Next: `plan/Day-03.md` (product backlog, stories, JIRA). No installs needed.

## History
| Day | Date done | Summary | Commit |
|---|---|---|---|
| 0 | — | docs + plan | c84797b |
| 1 | 2026-12-19 | repo, skeleton, 5 DSA labs, complexity note, LEARNING Day 1 | see `git log` |
| 2 | 2026-12-19 | problem framing, DS decision table, 4 labs, LEARNING Day 2 | see `git log` |
