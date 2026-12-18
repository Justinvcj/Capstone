# Day 26 — Final capstone review & evaluation

**Course topics:** Final capstone review & evaluation (Java + MySQL + JUnit) — demo + review, 75 % pass.

## Goal
Deliver: working project, test evidence, presentation, submission (zip or GitHub link) to trainer + Hexavarsity.

## Agent does (say: `execute Day 26`) — morning check only
1. Final run: `00_run_all.sql` rebuild, `mvn clean verify`, app smoke test (DB mode + in-memory mode). Paste results.
2. Tick every remaining CHECKLIST item with evidence; list anything still open (be honest).
3. Create submission zip (excluding `target/`, `.idea/`, `db.properties`): `git archive --format=zip -o collabspace-v1.0.zip v1.0` after tagging.
4. Tag **`v1.0`** (after your OK).
5. Final HANDOVER: what's done, known limitations, how to run.

## Verify
```powershell
mvn clean verify
git tag
```

## YOU do manually
1. Push `main` and tags: `git push --follow-tags`. Make the repo accessible to the trainer (add as collaborator or make it public — your call / trainer's instruction).
2. Share the GitHub link (or zip) with the trainer **and** Hexavarsity as instructed.
3. Present the demo (DEMO_SCRIPT.md). Answer questions — you built it, you know it.
4. Final retro in RETRO.md. Celebrate.
