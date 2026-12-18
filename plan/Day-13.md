# Day 13 — Sprint 2 · Increment 2: Domain model

**Course topics:** arrays, OOP, interfaces, abstract classes.
**Excel capstone column:** domain classes with encapsulation, inheritance, composition, polymorphism; merged via PR.
**Case-study tasks:** S2-T1 (entities), S2-T2 (abstract type + subtypes + polymorphism), S2-T3 (encapsulation & validation).

## Goal
All entity classes exist and validate their data; `EditOperation` is abstract with `InsertOperation`/`DeleteOperation` that apply themselves to text polymorphically.

## Agent does (say: `execute Day 13`)
Branch `feature/domain-model`.
1. `entity/SessionStatus.java` (enum with `dbValue` + `fromDb`), `entity/OpType.java`.
2. `entity/User.java`, `Document.java`, `Session.java`, `DocumentSnapshot.java` — private fields per MODELS.md, no-arg + all-args constructors, getters/setters, validation rules from MODELS.md §2 (throw `IllegalArgumentException` with a clear message). `User.fullName()`, `Session.isOpen()`, `Session.touch(Clock)`, `Session.idleFor(Clock)`.
3. `entity/EditOperation.java` — **abstract**: common fields (+ transient `baseRevision`), validation, `abstract OpType getOpType()`, `abstract void applyTo(StringBuilder text)`, `abstract List<EditOperation> transformAgainst(EditOperation prior)` (stub today, real on Day 16), `length()`.
4. `InsertOperation` — `applyTo` inserts content at position (clamped to text length). `DeleteOperation` — `applyTo` deletes `content.length()` chars at position (clamped).
5. `main/DomainDemo.java` (demos stay out of `entity`): create users/doc/session, build a `List<EditOperation>` mixing inserts and deletes, apply all in a loop `for (EditOperation op : ops) op.applyTo(text);` (no instanceof), print text after each; show 3 validation failures caught and printed.
6. Tests: `entity/UserTest`, `SessionTest`, `EditOperationTest` — validation and `applyTo` behaviour (≈ 8 tests).
7. Commit, open a PR on GitHub `feature/domain-model → main` (agent gives you the `gh pr create` command or the URL), merge after you review.

## Verify
```powershell
mvn -q test
mvn -q exec:java "-Dexec.mainClass=com.collabspace.main.DomainDemo"
```

## YOU do manually
1. **Review the PR yourself** on GitHub — leave at least one comment (the course wants a reviewed PR). Merge.
2. Explain to yourself why `applyTo` is abstract and where polymorphism happens in the demo.
3. Stand-up. JIRA cards.

## Understand it
- Abstract class vs interface — why is EditOperation abstract (shared state + validation)?
- Encapsulation: why validate in setters *and* constructors?
- Where's the polymorphism? (Dynamic dispatch on `applyTo`.) What would the code look like without it?
- Why does `Session.touch` take a `Clock`?
