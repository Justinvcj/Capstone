# CLAUDE.md — agent instructions for the CollabSpace capstone

> Same content as `AGENTS.md` (read by Codex / Antigravity / other agents). If you edit one, copy it to the other.

## Project in one paragraph
CollabSpace is a **console-based** real-time collaborative document-editing backend in **Java 25 + MySQL 8.4 + JDBC + JUnit 5/Mockito**, built as a Hexaware incremental capstone. Simulated editors (virtual threads) send insert/delete operations through a bounded queue to a worker pool; an OT merge engine merges them per document; merged state is broadcast to other sessions with `CompletableFuture`; stale sessions are swept every 30 s; a live text dashboard shows presence, ops/sec and recent documents. The real acceptance criterion: submit→broadcast **< 300 ms** with 30 editors over 10 documents.

## AI use
AI assistance is permitted for this capstone. The user must still understand and be able to explain everything — that is what `LEARNING.md` is for.

## Read these before any work
1. `docs/HANDOVER.md` — current state, next day, open questions
2. `plan/Day-NN.md` — the day you were asked to execute
3. `docs/CONSTRAINTS.md` — hard rules (never break)
4. `docs/ARCHITECTURE.md`, `docs/MODELS.md`, `docs/DECISIONS.md` — as needed

## "Execute Day N" protocol
When the user says **"execute Day N"** (or "do Day N", "run day N"):
1. Read `docs/HANDOVER.md`. If Day N-1 is not marked done, tell the user what is missing and ask whether to continue anyway.
2. Read `plan/Day-NN.md` (two-digit, e.g. `Day-01.md`).
3. Check the **"Before you start"** list. If a manual prerequisite is not met (e.g. MySQL not installed, JDK missing), stop and tell the user exactly which manual step to do first.
4. Do every item in the **"Agent does"** section, in order. Create exactly the files listed. Follow the conventions below.
5. Run every command in **"Verify (Definition of Done)"**. Paste real results into your report. If something fails, fix it or log it in `docs/BUGS.md` — never claim done when it isn't.
6. Update: `docs/HANDOVER.md` (status, history row), `docs/CHECKLIST.md` (tick items), `docs/DIFFS.md` (daily change log entry), `docs/BUGS.md` (if any).
7. **Update `LEARNING.md` — mandatory, every day, no exceptions.** Append a "Day NN" section using the template at the bottom of that file: what was built, each concept explained in plain English with a short snippet from *our* code, a file/line walk-through table, how it connects to earlier and later days, what the commands' output means, common mistakes, 5–8 viva questions with `<details>` answers (cover every question in the day file's "Understand it"), and a 10-minute "Try it yourself" with the expected result. Add new terms to the Glossary, tick "Section added" in the Progress tracker, add the day to Contents. If a day only partly ran, write up the part that was done. Write for someone who did not type the code and must defend it in a viva. Also update LEARNING.md when code from an earlier day is changed later (fix that day's section, note the change).
8. Commit with the message given in the day file (ask before pushing if the user hasn't said to push). Create the tag only if the day file says so and verification passed.
9. End with: what was done, test/verification results, the **"You do manually"** items the user still has to do today (copy them from the day file), and a pointer to today's section in `LEARNING.md`.

If the user says "execute Day N, step X" only do that step.
If the user asks to explain a day, explain without writing code.

## Conventions
- Base package `com.collabspace`; packages `entity`, `dao`, `service`, `service.realtime`, `exception`, `util`, `main`.
- Java 25, Maven. Records for value objects, switch expressions, text blocks for SQL, `var` for locals where obvious, try-with-resources for all JDBC objects.
- Methods camelCase exactly as in the spec: `openSession`, `closeSession`, `submitOperation`, `mergeOperation`, `getDocumentSnapshot`, `lockSection`, `unlockSection`, `restoreVersion`, `getSessionsByStatus`, `getOperationCountByType`, `getStaleSessions`, `getMostActiveDocuments`.
- Entity classes: private fields, no-arg + all-args constructors, getters/setters with validation, `equals/hashCode` on id, `toString`. **No SQL. No Lombok.**
- SQL only in `dao` (and connection code in `util`). `PreparedStatement` only — never string-concatenate values.
- Table names `` `User` `` and `` `Session` `` always in backticks.
- Exceptions: `DocumentNotFoundException`, `SessionExpiredException`, `SectionLockedException` — checked, `extends Exception`, constructors `(String)` and `(String, Throwable)`. Thrown from service/dao/domain, **caught in `MainModule`** only.
- Time: inject `java.time.Clock`; never call `LocalDateTime.now()` without a clock in service code.
- Tests: JUnit 5 + Mockito, class names `XxxTest`, method names `methodName_condition_expectedResult`. Tests needing MySQL get `@Tag("integration")`.
- No new libraries beyond `docs/DEPENDENCIES.md` without asking.
- Never commit `src/main/resources/db.properties`, passwords, or `target/`.
- Comments: explain *why*, not *what*. Javadoc on every interface method.
- Keep the user able to explain the code: prefer clear over clever.

## Commands
```powershell
mvn -q compile                       # build
mvn -q test                          # unit tests (no DB needed)
mvn -q test -Dgroups=integration     # integration tests (needs MySQL + db-test.properties)
mvn -q exec:java                     # run the console app
mvn -q exec:java "-Dcollab.inMemory=true"   # run without MySQL
mysql -u root -p < sql\00_run_all.sql       # rebuild the database
```

## Where things are
```
LEARNING.md  daily study guide — updated every executed day
docs/   PRD, CONSTRAINTS, ARCHITECTURE, DECISIONS, FLOW, HANDOVER, CHECKLIST,
        BUGS, ROADMAP, ROLLBACK, DEPENDENCIES, DIFFS, ENV.template, MODELS
plan/   PLAN.md + Day-01.md … Day-26.md
sql/    00_run_all.sql … 09_triggers.sql
labs/   Day 1–2 DSA labs (not part of the app)
src/    Maven sources (from Day 12)
```

## Safety
- Don't delete or rewrite user-written files without asking. Don't `push --force`. Don't drop a database other than `CollabSpaceDB` / `CollabSpaceDB_test`.
- If a day's plan conflicts with `CONSTRAINTS.md`, constraints win — tell the user.
