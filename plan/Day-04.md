# Day 04 — Sprint 0 planning part 2: Sprint 1 committed

**Course topics:** Scrum sprint simulation, Agile + DevOps/CI-CD culture, distributed teams, Agile assessment.
**Excel capstone column:** Sprint 1 backlog, sprint goal, impediment log, retro actions; sprint goal = MySQL database layer, ready to execute from Day 5.

## Goal
Sprint 1 (Database, Days 5–10) planned and started in JIRA; sprint plan for 2–4 drafted.

## Agent does (say: `execute Day 4`)
1. `docs/agile/SPRINT-1.md`: sprint goal ("CollabSpaceDB schema, seed data, reports, views, procedures, triggers — verified and demo-ready"), selected stories with points, capacity (days × hours), daily task breakdown Days 5–10, risks.
2. `docs/agile/SPRINTS-2-4.md`: draft goals + story lists for sprints 2, 3, 4 (aligned with `docs/ROADMAP.md`).
3. `docs/agile/IMPEDIMENTS.md` (table: date, impediment, impact, owner, action, status) with realistic seeds (e.g. "MySQL install blocked by port 3306 in use").
4. `docs/agile/RETRO.md` with the Sprint 0 retro (keep / improve / action).
5. `docs/agile/STANDUP.md` template if not present.
6. Optional DevOps piece: `.github/workflows/build.yml` that runs `mvn -B test` on push (will go green from Day 12; until then it's skipped by a `hashFiles('pom.xml')` condition).
7. Commit `docs(agile): sprint 1 plan, impediments, retro`.

## Verify
- SPRINT-1.md points total ≈ capacity; every Sprint-1 story has AC.

## YOU do manually
1. In JIRA: create Sprint 1, drag the Sprint-1 stories in, **Start sprint** with the goal. Screenshot.
2. Agile/DSA MCQ assessment prep (it's on the evaluation sheet).
3. Push.

## Understand it
- What happens in sprint planning, review, retro? Time-boxes?
- What's an impediment and who removes it?
- How does CI fit into Scrum's DoD?
