# Day 03 — Sprint 0 planning part 1: backlog

**Course topics:** Agile, Scrum roles/events/artifacts, user stories, backlog, estimation workshop.
**Excel capstone column:** product vision, prioritised backlog, user stories with acceptance criteria, DoR/DoD, story points, on a live JIRA board.

## Goal
A prioritised, estimated CollabSpace backlog that covers every case-study task, loaded into JIRA.

## Before you start — YOU do manually *(before)*
1. Create a free **JIRA Software** cloud site (atlassian.com) → Scrum project "CollabSpace" (key `CS`).

## Agent does (say: `execute Day 3`)
1. `docs/agile/VISION.md` — product vision (elevator pitch format: For / who / the / is a / that / unlike / our product).
2. `docs/agile/BACKLOG.md`:
   - Epics: E1 Database, E2 Domain model, E3 Service & analytics, E4 Real-time pipeline, E5 Persistence (JDBC), E6 Console app, E7 Testing & quality, E8 Delivery.
   - ~30 user stories "As a … I want … so that …", each with **Given/When/Then acceptance criteria**, MoSCoW priority, **story points** (Fibonacci), and the case-study task id (S1-T3, S3-T4 …) it covers. Every S-task and TC must map to at least one story.
   - **Definition of Ready** and **Definition of Done** (DoD = `docs/CHECKLIST.md` §D).
   - Estimation notes: reference story = "create entity class User" = 2 points.
3. `docs/agile/jira_import.csv` — columns `Summary,Issue Type,Description,Priority,Story Points,Epic Link,Labels` for JIRA CSV import.
4. Commit `docs(agile): vision and product backlog`.

## Verify
- Every case-study task S1-T1…S4-T11 appears in BACKLOG.md (agent prints a coverage table).
- CSV opens in Excel with one row per story.

## YOU do manually *(after)*
1. JIRA → Settings → System → External system import → CSV → upload `jira_import.csv` (or create the top 10 stories by hand if import is fiddly).
2. Order the backlog in JIRA by priority. Screenshot → `docs/screenshots/day03-backlog.png`.
3. Re-estimate 3 stories yourself — be ready to explain why a story is 5 and not 3.
4. Agile MCQ prep (assessed with DSA).

## Understand it
- Difference between epic, story, task. Who owns the backlog?
- What is INVEST? Pick one story and show it meets INVEST.
- Why story points instead of hours?
- DoR vs DoD.
