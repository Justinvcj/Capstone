# LEARNING — your CollabSpace study guide

> **Updated every day.** Whenever a day is executed, the agent adds that day's section below **before** it finishes (see `CLAUDE.md` step 7). Read the new section the same day. It's written so you can explain every part of the project in the viva without having typed all of it.

**How to use it (≈ 30 min a day)**
1. Read today's section top to bottom.
2. Open each file in "Walk through the code" and find the lines it points to.
3. Do the "Try it yourself" exercise (≈ 10 min); it locks the concept in.
4. Cover the answers and test yourself on the viva questions. Tick ☑ the ones you can answer cold.
5. Anything unclear → ask the agent: "explain <thing> from Day N like I'm new to it".

---

## Contents
- [Big picture (read first)](#big-picture-read-first)
- [Progress tracker](#progress-tracker)
- [Glossary](#glossary)
- [Day 0 — The project explained](#day-0--the-project-explained)
- [Day 01 — Setup + DSA labs on CollabSpace data](#day-01--setup--dsa-labs-on-collabspace-data)
- Day 2 … Day 26 — added as each day is executed

---

## Big picture (read first)

**One sentence:** CollabSpace lets many people edit the same text document at the same moment, merges their edits so everyone ends up with identical text, shows who is online, and cleans up people who vanish — all inside a console program backed by MySQL.

**The story of one keystroke** (you'll understand every step by Day 22):
```
Editor types "a" at position 5
  → EditorProducer (a virtual thread) wraps it as an InsertOperation
  → puts it on a bounded queue (ArrayBlockingQueue)
  → a worker thread takes it off the queue
  → CollabEngine locks that document, transforms the op against edits
    that happened meanwhile (Operational Transformation), applies it
  → BroadcastFanOut sends the new text to every other editor at once
    (CompletableFuture.allOf) and records how long it took (< 300 ms!)
  → PersistenceFlusher saves ops to MySQL in batches (JDBC batch)
Meanwhile, every 30 s, the sweeper closes anyone silent for ≥ 2 minutes.
```

**Layers (top calls down, never up):**
| Layer | Package | Job | Think of it as |
|---|---|---|---|
| main | `main` | menu + dashboard | the reception desk |
| service | `service` | merge engine, analytics, real-time pipeline | the brain |
| dao | `dao` | talks to the database | the filing clerk |
| util | `util` | DB connection, OT maths, text tables | the toolbox |
| entity | `entity` | User, Document, Session, EditOperation… | the nouns |
| exception | `exception` | custom errors | the alarm bells |

**Course topic → where it shows up in CollabSpace**
| Topic | Used for |
|---|---|
| DSA (Days 1–2) | binary search ops, heap for top-N, interval checks for section locks, sliding window for ops/sec |
| Agile (3–4) | JIRA backlog, sprints, reviews, retros |
| SQL (5–10) | schema, reports, transactions, views, procedures, cursor sweep, triggers |
| OOP (12–14) | entities, abstract EditOperation, polymorphism |
| Collections/Lambdas/Streams (15–17) | in-memory data, analytics, exceptions |
| Threads (18) | real-time pipeline |
| JDBC (18, 20) | `CollabSpaceServiceImpl` |
| JUnit/Mockito (19) | 25+ tests incl. latency |
| Git (21) | branches, PR, conflict |
| Docker/Cloud (23) | deployment view |

---

## Progress tracker
| Day | Topic | Section added | I read it | I did "Try it" | Viva Qs solid |
|---|---|---|---|---|---|
| 0 | Project explained | ☑ | ☐ | — | ☐ |
| 1 | DSA labs + setup | ☑ | ☐ | ☐ | ☐ |
| 2 | Problem framing | ☐ | ☐ | ☐ | ☐ |
| 3 | Backlog | ☐ | ☐ | ☐ | ☐ |
| 4 | Sprint 1 plan | ☐ | ☐ | ☐ | ☐ |
| 5 | Schema + seed | ☐ | ☐ | ☐ | ☐ |
| 6 | Reports | ☐ | ☐ | ☐ | ☐ |
| 7 | Advanced reports | ☐ | ☐ | ☐ | ☐ |
| 8 | Windows + transactions | ☐ | ☐ | ☐ | ☐ |
| 9 | Views, procs, cursor | ☐ | ☐ | ☐ | ☐ |
| 10 | Triggers | ☐ | ☐ | ☐ | ☐ |
| 11 | (buffer) | ☐ | ☐ | ☐ | ☐ |
| 12 | Java skeleton | ☐ | ☐ | ☐ | ☐ |
| 13 | Domain model | ☐ | ☐ | ☐ | ☐ |
| 14 | Value objects | ☐ | ☐ | ☐ | ☐ |
| 15 | Interface + collections | ☐ | ☐ | ☐ | ☐ |
| 16 | OT merge + lambdas | ☐ | ☐ | ☐ | ☐ |
| 17 | Exceptions + streams | ☐ | ☐ | ☐ | ☐ |
| 18 | Pipeline + JDBC setup | ☐ | ☐ | ☐ | ☐ |
| 19 | Tests | ☐ | ☐ | ☐ | ☐ |
| 20 | JDBC service | ☐ | ☐ | ☐ | ☐ |
| 21 | MainModule + Git | ☐ | ☐ | ☐ | ☐ |
| 22 | Integration + demo | ☐ | ☐ | ☐ | ☐ |
| 23 | Docker + cloud | ☐ | ☐ | ☐ | ☐ |
| 24 | Coverage | ☐ | ☐ | ☐ | ☐ |
| 25 | README | ☐ | ☐ | ☐ | ☐ |
| 26 | Final | ☐ | ☐ | ☐ | ☐ |

---

## Glossary
Added to as new terms appear. Alphabetical.

| Term | Plain meaning | Where in CollabSpace |
|---|---|---|
| Back-pressure | a full buffer refusing new items so the producer slows down | `BoundedOpQueue.offer` (Day 1), `ArrayBlockingQueue` (Day 18) |
| Big-O | how work grows as input grows (O(1), O(log n), O(n), O(n log n), O(n²)) | `labs/day01/COMPLEXITY.md` |
| Binary search | find an item in sorted data by halving the range each step | `OpSearch` |
| Broadcast fan-out | sending one update to many receivers at the same time | `BroadcastFanOut` |
| Circular queue | FIFO queue on a fixed array whose head/tail wrap around | `UndoStack.BoundedOpQueue` |
| Divide and conquer | split a problem in halves, solve each, combine | binary search, merge sort |
| Greedy | keep the best choice so far, never go back | top-N heap |
| Min-heap | tree-shaped structure whose smallest element is always on top (`PriorityQueue`) | `TopDocuments` |
| Stable sort | equal keys keep their original order | merge sort in `OpSort` |
| Heartbeat | a "still here" signal; here, any op updates `LastSeenAt` | `Session.touch` |
| Operational Transformation (OT) | adjusting an edit's position to account for edits that happened at the same time, so everyone converges | `MergeUtil`, `transformAgainst` |
| Presence | who is currently in a document | `PresenceAggregator`, `vw_live_presence` |
| Revision | how many ops a document has had applied; an editor's `baseRevision` is the version it last saw | `CollabEngine.DocState` |
| Snapshot | saved full copy of a document's text at a moment | `DocumentSnapshot` |
| Stale session | a session silent for ≥ 120 s | `StaleSessionSweeper` |
| Virtual thread | a very cheap Java thread (JDK 21+), good for thousands of mostly-waiting tasks | `EditorProducer` |

---

## Day 0 — The project explained

### What happened today
No code. We read the case study and the course plan, and wrote the planning docs (`docs/`), the day plans (`plan/`) and the agent rules (`CLAUDE.md`).

### The problem in plain English
A company (Inkwell) has a document editor where only one person can edit at a time; everyone else sees an old read-only copy. They want Google-Docs-style editing. You're building the **backend** of that — simulated, in a console.

### The 4 features you must deliver
1. **Concurrent editing** — two people type at once, nothing is lost, everyone ends up with the same text.
2. **Live presence** — show who is in each document.
3. **Session cleanup** — if someone's laptop dies, their session is closed automatically after 2 minutes, so they can't block a section forever.
4. **Edit history** — every single insert/delete is stored, and old versions can be restored.

### The hard part: why merging is tricky (understand this now)
Text is `"Hello"`. At the same moment:
- Asha inserts `"!"` at position 5 → she expects `"Hello!"`
- Ravi deletes 1 char at position 0 (the `H`) → he expects `"ello"`

If the server applies Ravi first, the text is `"ello"` (length 4). Now Asha's "insert at 5" is past the end — wrong! The fix: **transform** Asha's op against Ravi's: a delete *before* her position shifts her left by 1 → insert at 4 → `"ello!"`. Both orders give `"ello!"`. That adjustment is **Operational Transformation**, and it's what Day 16 builds.

### How you'll be graded
- A trainer checklist of 13 items (`docs/CHECKLIST.md` §A).
- The real bar: **every edit reaches every other editor in under 300 ms** with 30 editors on 10 documents — proven by a test (TC10).
- Two demo + review sessions (Day 22 and Day 26), 75 % to pass. They will ask you to explain your code.

### Files to know
| File | Why open it |
|---|---|
| `plan/PLAN.md` | the 26-day map |
| `docs/PRD.md` | what the product must do |
| `docs/ARCHITECTURE.md` | how the code is organised |
| `docs/MODELS.md` | tables and classes |
| `docs/HANDOVER.md` | where we are right now |

### Viva questions (answers hidden below each)
1. What problem does CollabSpace solve?
   <details><summary>answer</summary>It replaces "check-out" editing (one editor at a time) with real-time collaborative editing where concurrent edits merge automatically.</details>
2. Name the 5 tables.
   <details><summary>answer</summary>User, Document, Session, EditOperation, DocumentSnapshot.</details>
3. What is the main acceptance criterion?
   <details><summary>answer</summary>Submit→broadcast to every other session under 300 ms with 30 editors across 10 documents, asserted in a unit test.</details>
4. Why can't the server just apply edits in the order they arrive?
   <details><summary>answer</summary>Positions were chosen against an older version of the text; once someone else's edit lands first, those positions are wrong. They must be transformed.</details>

### Try it yourself
On paper: text `"abc"`. A inserts `"X"` at 1, B inserts `"Y"` at 1 at the same time. Rule: on a tie, the lower session id goes first (A=1, B=2). What's the final text? *(Answer: `"aXYbc"`.)*

---

## Day 01 — Setup + DSA labs on CollabSpace data

### What we built today
We turned the project folder into a Git repository with the layered folder structure the case study requires (`entity`, `dao`, `exception`, `util`, `main`, plus `service`). Then we wrote 5 small Java programs ("labs") in `labs/day01/`. Each solves a problem the real system will face, first the slow obvious way, then the smart way, and measures the difference.

### Why it matters for CollabSpace
Every lab is an early version of something real:
| Lab | Becomes later |
|---|---|
| `OpSearch` (binary search) | finding an operation in a document's history |
| `OpSort` (merge sort, stable) | replaying operations in order to rebuild a document |
| `DuplicateSessions` (HashSet) | stopping someone from appearing twice in presence |
| `TopDocuments` (heap) | the dashboard's "most active documents" and `getMostActiveDocuments` |
| `UndoStack` (stack + bounded queue) | the pipeline's `ArrayBlockingQueue` on Day 18 |

### Concepts you learned

**1. Big-O: how the work grows as the input grows.** Not "how many seconds", but "if the input is 10× bigger, how much more work?" O(n) → 10× more. O(n²) → 100× more. O(log n) → barely more.
Proof from our run: brute-force duplicate check went from 41 ms (10,000) to 1,485 ms (40,000). 4× more input, ~36× more time, roughly the 16× O(n²) predicts plus cache effects. The HashSet went 2 ms → 6 ms (≈ linear).

**2. Binary search (divide and conquer).** Only works on **sorted** data. Look at the middle; if the target is bigger, throw away the left half; repeat.
```java
int mid = low + (high - low) / 2;   // OpSearch.java
if (ids[mid] == target) return mid;
else if (ids[mid] < target) low = mid + 1;
else high = mid - 1;
```
Why `low + (high - low) / 2` and not `(low + high) / 2`? With huge arrays, `low + high` can overflow `int` and go negative. Ours can't.
Why it fits: OperationIDs are AUTO_INCREMENT, so they arrive sorted for free.

**3. Merge sort and stability.** Split the array in half, sort each half (recursively), merge the two sorted halves. Always O(n log n).
*Stable* = items with equal keys keep their original order. In the lab, ops 9 and 4 both have time 200; sorting by time alone keeps 9 before 4. The line that makes it stable:
```java
if (order.compare(buffer[i], buffer[j]) <= 0)   // "<=" prefers the LEFT half on ties
```
Change `<=` to `<` and it's no longer stable. Why we care: two edits with the same timestamp must replay in a fixed order, or two servers could rebuild different text.

**4. Hashing (HashSet).** A HashSet finds an item in O(1) on average by computing its `hashCode()` and jumping straight to a bucket. `set.add(x)` returns **false** if `x` was already there, which detects duplicates in one line:
```java
if (session.status().equals("Active")
        && !seen.add(new UserDoc(session.userId(), session.documentId()))) {
    duplicates.add(session);
}
```
`UserDoc` is a **record**: Java generates `equals` and `hashCode` from both fields, so two `UserDoc(10, 1)` objects count as the same key. With a normal class and no `equals`/`hashCode`, every key would look different and nothing would be detected. (Day 14 goes deeper on this.)

**5. Greedy + heap (top-N).** Greedy = make the best local choice and never look back. We keep only the best N documents seen so far in a **min-heap**, which always has the *weakest* of the N at its head:
```java
} else if (BEST_FIRST.compare(activity, heap.peek()) < 0) {   // beats the weakest?
    heap.poll();      // drop the weakest
    heap.offer(activity);
}
```
Cost O(d log N) instead of sorting all d documents, O(d log d). With N = 5 and d = 50,000 that's ~7 ms vs ~18 ms.
Tie rule: equal counts → lower DocumentID first (`thenComparingInt`), so the result is always the same. That's exactly what the case study's TC08 ("ties") will test.

**6. Stack and circular queue.**
- **Stack** = LIFO (last in, first out): undo removes your *latest* edit. Undo works by applying the *inverse* op (undo an insert = delete it).
- **Queue** = FIFO: edits must be handled in arrival order. Ours is a **circular array**: `head` and `tail` wrap around with `% capacity`, so nothing is ever shifted.
- **Bounded** = fixed capacity. When full, `offer` returns false instead of eating memory. That refusal is called **back-pressure**: it tells the producer to slow down. The real pipeline does the same with `ArrayBlockingQueue.offer(op, timeout)`.

### Walk through the code
| File | Where | What to notice |
|---|---|---|
| `labs/day01/OpSearch.java` | `binarySearch` | the `while (low <= high)` loop and the overflow-safe `mid` |
| `labs/day01/OpSort.java` | `merge` | the `<=` that makes it stable; `System.arraycopy` into a buffer |
| `labs/day01/OpSort.java` | `REPLAY_ORDER` | `comparingLong(...).thenComparingLong(...)`: sort by two keys |
| `labs/day01/DuplicateSessions.java` | `record UserDoc` + `duplicatesWithHashSet` | a record as a composite map/set key |
| `labs/day01/TopDocuments.java` | `topNWithHeap` | heap ordered by `BEST_FIRST.reversed()` so the weakest is on top |
| `labs/day01/UndoStack.java` | `BoundedOpQueue.offer/poll` | `tail = (tail + 1) % items.length`: the wrap-around |
| `labs/day01/COMPLEXITY.md` | whole file | the table you'll present: problem, approach, Big-O, why |

### How it connects
- **Uses:** nothing yet; this is the start.
- **Used by:** Day 2 (more structures: TreeMap, sliding window, graph), Day 16 (`getMostActiveDocuments` = this heap/sort logic with streams), Day 18 (bounded queue), Day 19 (TC08 ties test).

### Commands you ran and what the output means
```powershell
java labs\day01\OpSearch.java
```
Java 11+ can run a single `.java` file directly, with no separate `javac` step. Each line shows how many comparisons each search needed; `OK` means both found the same index.
`git init -b main` created the repository with `main` as the branch; the first commit holds the skeleton and docs. `.gitkeep` files exist only because Git doesn't track empty folders.

### Mistakes people make with this (and what we did instead)
- Binary search on **unsorted** data gives wrong answers silently. We only use it on AUTO_INCREMENT IDs.
- `(low + high) / 2` overflows on huge arrays. We used `low + (high - low) / 2`.
- Using a class as a HashSet key without `equals`/`hashCode`, so duplicates go undetected. We used a record.
- Top-N with no tie rule gives a different order each run. We added `thenComparingInt(documentId)`.
- Unbounded queues: a fast producer fills memory until the program dies. Ours is bounded.

### Viva questions
1. Why is binary search O(log n)?
   <details><summary>answer</summary>Each comparison halves the remaining range: n → n/2 → n/4 … → 1. The number of halvings is log₂ n, about 20 for a million.</details>
2. What must be true before you can binary search?
   <details><summary>answer</summary>The data must be sorted by the key you search on. Our OperationIDs are AUTO_INCREMENT, so they already are.</details>
3. What does "stable sort" mean and why does CollabSpace need it?
   <details><summary>answer</summary>Equal keys keep their original relative order. Operations with identical timestamps must replay in a fixed order or the rebuilt text could differ. (We also tie-break on OperationID to be fully deterministic.)</details>
4. Merge sort vs insertion sort: when would you pick insertion sort?
   <details><summary>answer</summary>Very small or nearly-sorted inputs: it's O(n) when almost sorted, has no extra memory and tiny overhead. Merge sort is O(n log n) always and wins on large or random data (12 ms vs 260 ms at 20,000).</details>
5. How does a HashSet detect duplicates in O(n) overall?
   <details><summary>answer</summary>Each `add` is O(1) on average (hash → bucket) and returns false when the element is already present. One pass over n sessions → O(n).</details>
6. What is the worst case of a HashSet lookup and when does it happen?
   <details><summary>answer</summary>Many keys landing in the same bucket (bad hashCode or collisions). Java turns large buckets into balanced trees, so worst case is O(log n) per lookup rather than O(n).</details>
7. Why does a size-N min-heap beat sorting for top-N?
   <details><summary>answer</summary>Each of the d documents costs at most O(log N) heap work, so O(d log N); sorting costs O(d log d). For small N and large d, log N is much smaller than log d.</details>
8. Where in CollabSpace will a bounded queue be used, and why bounded?
   <details><summary>answer</summary>Between the simulated editors and the merge workers (ArrayBlockingQueue, Day 18). Bounded so a burst of edits can't use unlimited memory; when full, producers are slowed down (back-pressure).</details>
9. Name the four algorithm techniques and give a CollabSpace example of each.
   <details><summary>answer</summary>Brute force: linear search / pairwise duplicate check. Greedy: top-N heap. Divide and conquer: binary search, merge sort. Dynamic programming: edit distance between two snapshots (the fewest inserts/deletes to turn one into the other).</details>

### Try it yourself (10 min)
1. In `OpSort.java`, change the `<=` in `merge` to `<` and re-run. Look at the "Stability" section: id 4 now comes **before** id 9. Change it back.
2. In `TopDocuments.java` `main`, change `topNWithHeap(counts, 3)` to `topNWithHeap(counts, 2)`. Expected: `[doc 2 (3), doc 3 (3)]`.
3. In `UndoStack.java`, change `new BoundedOpQueue(4)` to `new BoundedOpQueue(2)`. Expected: k1, k2 accepted; k3–k6 rejected.

### New glossary terms
Back-pressure, Big-O, Binary search, Circular queue, Divide and conquer, Greedy, Min-heap, Stable sort (added to the Glossary above).

---

<!--
TEMPLATE FOR EACH NEW DAY — the agent copies this, fills it, and appends it above this comment.
Keep it plain English. Quote short snippets of OUR code (not generic examples). Point to real file:line.

## Day NN — <title>

### What we built today (2–4 sentences)
### Why it matters for CollabSpace
### Concepts you learned
For each concept: what it is (1–2 lines) → a short snippet from our code → why we used it here.
### Walk through the code
| File | Lines | What to notice |
### How it connects
What earlier day this builds on, what later day uses it.
### Commands you ran and what the output means
### Mistakes people make with this (and what we did instead)
### Viva questions (with <details> answers) — 5 to 8
### Try it yourself (10 min exercise, with the expected result)
### New glossary terms (also added to the Glossary table)
-->
