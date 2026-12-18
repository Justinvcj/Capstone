# Day 01 — Setup + Problem framing part 1 (DSA labs)

**Course topics:** algorithm basics (brute force, greedy, divide & conquer, DP), Big-O, arrays, linked list, stack, queue, sorting, searching.
**Excel capstone column:** Phase 0 — Problem framing, part 1. Java at algorithm level only, no DB.
**Case-study tasks:** S1-T1 (repository and project).

## Goal
A Git repo with the docs and the layered folder skeleton, plus 5 small Java labs that solve problems CollabSpace will really need, each with a complexity note.

## Before you start — YOU do manually *(before)*
1. Install **JDK 25** (Temurin from adoptium.net or Oracle). Set `JAVA_HOME`, add `%JAVA_HOME%\bin` to PATH. Check: `java -version`.
2. Install **Maven 3.9+**, add `bin` to PATH. Check: `mvn -v` shows Java 25.
3. Install **Git**. Run once: `git config --global user.name "Your Name"` and `git config --global user.email "you@example.com"`.
4. Install **IntelliJ IDEA** (Community is fine).
5. Install **MySQL 8.4 LTS** + **Workbench** now (you need it on Day 5; installers take time). Remember the root password.
6. Create an **empty** GitHub repo named `collabspace` (private for now; no README so the first push is clean). Copy its URL.

## Agent does (say: `execute Day 1`)
1. `git init` in the project folder; create `.gitignore` (from `docs/ENV.template.md` §5) and a short `README.md` stub (title, one paragraph, "setup coming").
2. Create the folder skeleton (empty dirs get a `.gitkeep`):
   ```
   src/main/java/com/collabspace/{entity,dao,service/realtime,exception,util,main}
   src/main/resources
   src/test/java/com/collabspace
   sql/  labs/day01/  labs/day02/  docs/agile/  docs/screenshots/
   ```
3. Create `labs/day01/` with plain Java (no packages, each runnable with `java File.java`), sample data hard-coded as arrays of edit operations / sessions:
   - `OpSearch.java` — **binary search** an OperationID in a sorted `long[]`; compare with linear search (count comparisons).
   - `OpSort.java` — **merge sort** (divide & conquer) of operations by `(appliedAtMicros, operationId)`; show it is stable; compare with insertion sort on 10 / 1 000 / 100 000 items (timings).
   - `DuplicateSessions.java` — detect duplicate **active** sessions for the same `(userId, documentId)`: brute force O(n²) vs `HashSet` O(n).
   - `TopDocuments.java` — top-N most active documents: sort-all O(n log n) vs **min-heap** of size N O(n log N) (greedy keep-best).
   - `UndoStack.java` — a **stack** of operations for undo and a **queue** for incoming ops (array-based circular queue you write yourself) — preview of the bounded queue.
4. `labs/day01/COMPLEXITY.md` — table: problem · approach · time · space · why this data structure · where CollabSpace uses it.
5. Commit: `chore: project skeleton and planning docs` then `feat(labs): day 1 DSA labs on CollabSpace data`.
6. Update HANDOVER / CHECKLIST (C-1) / DIFFS.

## Verify (Definition of Done)
```powershell
java labs\day01\OpSearch.java
java labs\day01\OpSort.java
java labs\day01\DuplicateSessions.java
java labs\day01\TopDocuments.java
java labs\day01\UndoStack.java
git log --oneline
```
All print correct results; `git status` is clean.

## YOU do manually *(after)*
1. Add the remote and push: `git remote add origin <your repo URL>` then `git push -u origin main`.
2. Run each lab yourself and change one input to see the output change.
3. Do the day's MCQs / timed drills (binary search, duplicate detection) **without AI** — they are assessed.
4. Write today's stand-up in `docs/agile/STANDUP.md` (create it).

## Understand it (viva prep)
- Why is binary search O(log n), and what must be true about the array?
- Why is merge sort stable, and why does stability matter for ops with equal timestamps?
- HashSet duplicate check: what is the average vs worst case, and why?
- Why does a size-N min-heap beat sorting for top-N?
- Where in CollabSpace will a bounded queue be used and why bounded?
