# Day 14 — Sprint 2 CLOSE: Object identity, value objects, formatting

**Course topics:** interfaces, String API.
**Excel capstone column:** object equality for domain classes + formatted text reports; Sprint 2 review.
**Case-study tasks:** S2-T4 (console demo), S2-T5 (review, tag `sprint-2`).

## Goal
Domain objects behave correctly in sets/maps, value objects exist, console output looks like a real dashboard table, Sprint 2 is demoed and tagged.

## Agent does (say: `execute Day 14`)
Branch `feature/value-objects`.
1. `equals`/`hashCode` (on id; for unsaved entities with id 0 fall back to identity) and readable `toString` on all entities.
2. Records: `entity/DocumentActivity`, `entity/PresenceEntry` (defensive `List.copyOf`), `entity/SectionLock` (+ `overlaps`).
3. Double-dispatch hooks on EditOperation (`transformInsert`, `transformDelete`) declared — implemented on Day 16. Make the hierarchy `sealed` (`permits InsertOperation, DeleteOperation`) — a modern Java talking point.
4. `util/TextTable.java` — builds aligned console tables with `String.format`, `StringBuilder`, `String.repeat`, truncation with "…"; text-block banner.
5. Extend `main/DomainDemo`: print users/documents/sessions with TextTable; show a `HashSet<User>` deduplicating equal users; show a `TreeMap` of snapshots by time.
6. Tests: equals/hashCode contract, record immutability (`PresenceEntry` list can't be modified), TextTable alignment (≈ 6 tests).
7. `docs/agile/SPRINT-2-REVIEW.md` (demo script), retro entry. Merge to main, tag **`sprint-2`**.

## Verify
```powershell
mvn -q test
mvn -q exec:java "-Dexec.mainClass=com.collabspace.main.DomainDemo"
git tag
```

## YOU do manually
1. **Sprint 2 demo** to trainer (domain model, polymorphism, rule violations, no DB). Record feedback.
2. JIRA: close Sprint 2, start Sprint 3 (goal: services, exceptions, analytics, real-time pipeline).
3. `git push --follow-tags`. Stand-up.

## Understand it
- The equals/hashCode contract — what breaks in a HashSet if you override only equals?
- Why are records good value objects? What does the compact constructor do?
- `String` immutability, `StringBuilder`, `String.format` vs concatenation in loops.
- What does `sealed` buy you?
