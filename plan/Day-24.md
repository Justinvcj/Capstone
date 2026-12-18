# Day 24 — Hardening part 1 (course day: GenAI — no capstone topic)

**Course topics:** intro to GenAI, prompt engineering, agentic SDLC, MCP. Excel: *not part of the capstone*.
Use spare time to raise quality before the final evaluation.

## Agent does (say: `execute Day 24`)
Branch `chore/hardening`.
1. Add `jacoco-maven-plugin`; `mvn verify` produces `target/site/jacoco/index.html`. Report coverage per package in HANDOVER.
2. Add tests where coverage is weakest (target ≥ 80 % for `entity`, `util.MergeUtil`, `service`), especially edge cases: empty document, delete past end, insert at end, lock at boundaries (end exclusive), restore of a snapshot from another document.
3. Static clean-up: unused imports, magic numbers → constants, methods > 40 lines split, Javadoc on public classes.
4. Re-run TC10 at 60 editors to know the headroom; note results in `docs/PERFORMANCE.md` (editors, docs, ops/sec, p95, max).
5. Stretch (only if all green): undo last op per session, or auto-snapshot every 50 ops.

## Verify
```powershell
mvn verify
```

## YOU do manually
- Open the JaCoCo report in a browser; screenshot → `docs/screenshots/coverage.png`.
- GenAI course content + MCQ prep. Push. Stand-up.

## Understand it
- Line vs branch coverage; why 100 % isn't the goal.
- What your performance numbers mean and where the bottleneck would be at 10× load.
