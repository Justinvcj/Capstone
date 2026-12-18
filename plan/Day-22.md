# Day 22 — Sprint 4 CLOSE: Incremental capstone evaluation

**Course topics:** Incremental capstone evaluation (Java + MySQL + JUnit) — demo + review, 75 % pass.
**Excel capstone column:** complete integrated system, absorbing a late business change; sprint review, programme retro, release.
**Case-study tasks:** S4-T9 (integration testing & bug fixing), S4-T11 (demo).

## Goal
Everything integrated, every checklist item A1–A12 true, a 10-minute demo rehearsed, tag `sprint-4`.

## Agent does (say: `execute Day 22`) — morning, before the evaluation
1. Full integration pass: rebuild DB from `00_run_all.sql`, run app in DB mode, walk every menu option with valid + invalid data (script in `docs/INTEGRATION_TEST.md` with expected vs actual). Fix defects → BUGS.md entries with regression tests.
2. Run `mvn test` 3× (TC10 stability) + integration tests.
3. Go through CHECKLIST §A line by line and prove each (file path / test name / screenshot).
4. `docs/DEMO_SCRIPT.md` — 10 minutes: problem (1) → schema & data (1) → domain model & OT example (2) → live dashboard with 30 editors (2) → restore + exception handling (1) → tests incl. TC10 (2) → Q&A buffer (1).
5. **Late business change** (the evaluation may give you one — examples to be ready for): "sessions expire after 90 s instead of 120", "show top 3 not top 5", "add a `RENAME` op". Agent makes timeout/topN configurable already and notes where a new op type would plug in (new subclass + transform methods → polymorphism pays off).
6. Sprint 4 review doc, retro, tag **`sprint-4`**.

## Verify
```powershell
mvn test
mvn -q test "-Dgroups=integration"
mvn -q exec:java
```

## YOU do manually
1. Rehearse the demo twice with a timer. Know where every class lives.
2. If a late change is announced: say "execute Day 22, late change: <describe it>" — the agent implements it with a test; **you** explain it.
3. Evaluation. Record feedback in RETRO.md. Push with tags.

## Understand it (likely evaluator questions)
- Walk me through what happens when an editor types one character.
- How do you guarantee two editors end up with the same text?
- What happens if a client disconnects without closing?
- How did you measure latency, and what's your p95/max?
- Show me a parameterised test / a mock / a transaction / a batch insert.
