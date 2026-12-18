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
- [Day 02 — Problem framing + data-structure decisions](#day-02--problem-framing--data-structure-decisions)
- Day 3 … Day 26 — added as each day is executed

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
| 2 | Problem framing | ☑ | ☐ | ☐ | ☐ |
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
| Adjacency list | a graph stored as a map from each node to its neighbours | `PresenceGraph` user↔doc HashMaps |
| Bipartite graph | a graph with two kinds of nodes where edges only cross between kinds | user↔document presence |
| BFS (Breadth-First Search) | visit all neighbours, then neighbours' neighbours, level by level | `PresenceGraph.collaboratorsBFS` |
| floorEntry | TreeMap method: the entry with the largest key ≤ the given key | `SnapshotLookup`, `IntervalLocks` |
| Heartbeat | a "still here" signal; here, any op updates `LastSeenAt` | `Session.touch` |
| Operational Transformation (OT) | adjusting an edit's position to account for edits that happened at the same time, so everyone converges | `MergeUtil`, `transformAgainst` |
| Presence | who is currently in a document | `PresenceAggregator`, `vw_live_presence` |
| Revision | how many ops a document has had applied; an editor's `baseRevision` is the version it last saw | `CollabEngine.DocState` |
| Snapshot | saved full copy of a document's text at a moment | `DocumentSnapshot` |
| Sliding window | keep only recent items in a deque; evict old ones from the front | `SlidingThroughput`, `ThroughputCounter` |
| Stale session | a session silent for ≥ 120 s | `StaleSessionSweeper` |
| TreeMap | sorted map backed by a red-black BST; O(log n) operations | `IntervalLocks`, `SnapshotLookup` |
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

## Day 02 — Problem framing + data-structure decisions

### What we built today (2–4 sentences)
We wrote the **problem framing document** (`docs/PROBLEM_FRAMING.md`) that pins down what CollabSpace is, who it's for, what entities exist, what we assume, and which data structure solves each need. We also built **4 labs** in `labs/day02/` that demonstrate the trickier structures from the decision table: TreeMap-based interval overlap detection, a sliding-window throughput counter, snapshot lookup by time, and a bipartite presence graph with BFS.

### Why it matters for CollabSpace
Everything from here on — the backlog (Day 3), the schema (Day 5), the Java domain model (Day 13), the real-time pipeline (Day 18) — traces back to this framing. The decision table is especially important: when the trainer asks "why did you use a TreeMap for section locks?" you point here.

### Concepts you learned

**1. TreeMap and `floorEntry` / `ceilingEntry`**
A `TreeMap` is a sorted map backed by a red-black tree (a self-balancing binary search tree). Unlike a `HashMap` (O(1) but unordered), a `TreeMap` keeps keys in sorted order and supports O(log n) neighbour lookups.

```java
// From labs/day02/IntervalLocks.java — checking for overlap
Map.Entry<Integer, Integer> floor = locks.floorEntry(start);
if (floor != null && floor.getValue() > start) {
    return false;   // floor's end extends past our start → overlap
}
Map.Entry<Integer, Integer> ceiling = locks.ceilingEntry(start);
if (ceiling != null && ceiling.getKey() < end) {
    return false;   // ceiling starts before our end → overlap
}
```
`floorEntry(key)` returns the entry with the greatest key ≤ `key`. `ceilingEntry(key)` returns the entry with the smallest key ≥ `key`. Together they check the two neighbours that could overlap — no need to scan the whole map.

**2. Sliding window with a Deque**
A sliding window keeps only the most recent events within a time span. We use an `ArrayDeque` as a FIFO: new timestamps go to the tail, expired ones are evicted from the head. Each timestamp enters once and leaves once, so the amortised cost per event is O(1).

```java
// From labs/day02/SlidingThroughput.java — evicting old timestamps
private void evict(long nowNanos) {
    long cutoff = nowNanos - windowNanos;
    while (!window.isEmpty() && window.peekFirst() <= cutoff) {
        window.pollFirst();
    }
}
```
CollabSpace's dashboard will use exactly this pattern in `ThroughputCounter` to show "operations merged per second".

**3. Bipartite graph + BFS**
Presence data is naturally a bipartite graph: one kind of node is a user, the other is a document, and edges mean "user has an active session on document". We store it as two `HashMap`s (user→docs, doc→users). BFS from a user visits their documents, then the other users on those documents — a 2-hop traversal that answers "who is collaborating with user X?".

```java
// From labs/day02/PresenceGraph.java — BFS to find collaborators
Set<String> startDocs = userToDocs.getOrDefault(startUser, Set.of());
for (String doc : startDocs) {
    queue.add(doc);
}
while (!queue.isEmpty()) {
    String doc = queue.poll();
    for (String user : docToUsers.getOrDefault(doc, Set.of())) {
        if (!user.equals(startUser) && visited.add(user)) {
            // direct co-editor found
        }
    }
}
```

**4. Two-pointer interval merge**
Given a list of possibly-overlapping intervals, we sort by start and then walk with a "current" pointer that extends whenever the next interval overlaps. This is the classic sweep-line approach: O(k log k) for the sort plus O(k) for the scan.

```java
// From labs/day02/IntervalLocks.java — merge overlapping intervals
if (next[0] <= current[1]) {
    current[1] = Math.max(current[1], next[1]);  // extend
} else {
    merged.add(current);
    current = next;  // start a new interval
}
```

**5. `ConcurrentHashMap` vs `HashMap`**
When multiple threads read and write a map at the same time, `HashMap` can corrupt its internal array (infinite loops in old Java, wrong values in new Java). `ConcurrentHashMap` splits the map into segments, each with its own lock, so threads mostly don't block each other. We'll use it everywhere in the real-time pipeline (Day 18).

### Walk through the code
| File | Lines | What to notice |
|---|---|---|
| `docs/PROBLEM_FRAMING.md` | §1 | Problem statement in ≤ 150 words — the "elevator pitch" for CollabSpace |
| `docs/PROBLEM_FRAMING.md` | §3 | Entity list with all 6 relationships — this becomes the ER diagram on Day 5 |
| `docs/PROBLEM_FRAMING.md` | §5 | DS decision table: 9 rows, each with a need, structure, why, and complexity |
| `labs/day02/IntervalLocks.java` | lines 24–37 | `tryLock` using `floorEntry` + `ceilingEntry` — only 2 checks instead of scanning all locks |
| `labs/day02/IntervalLocks.java` | lines 55–76 | Two-pointer interval merge after sorting |
| `labs/day02/SlidingThroughput.java` | lines 27–34 | `record` + `evict` — the sliding window pattern |
| `labs/day02/SnapshotLookup.java` | lines 26–29 | `floorEntry` for "latest snapshot at or before T" |
| `labs/day02/PresenceGraph.java` | lines 51–69 | BFS from a user through documents to other users |
| `labs/day02/COMPLEXITY.md` | whole file | Complexity of each lab + comparison with Day 1 structures |

### How it connects
- **Builds on Day 1:** Day 1's `TopDocuments` used a `PriorityQueue` (also a tree); Day 2's `TreeMap` is a more flexible tree that supports arbitrary key lookup. Day 1's `UndoStack` used a bounded queue; Day 2's sliding window uses a `Deque` for similar FIFO eviction.
- **Used by later days:** The entity list feeds the ER diagram (Day 5) and the Java entity classes (Day 13). The DS decision table feeds the real-time pipeline design (Day 18). The TreeMap interval check becomes `SectionLock` overlap logic. The sliding-window pattern becomes `ThroughputCounter`. The presence graph pattern becomes `PresenceAggregator`.

### Commands you ran and what the output means
```
> java labs/day02/IntervalLocks.java
  [PASS] lock [0,10)                        ← first lock always succeeds
  [PASS] lock [5,15) overlaps               ← [5,15) hits [0,10) → rejected
  [PASS] lock [10,20) adjacent              ← starts exactly where [0,10) ends → no overlap
  [PASS] lock [25,30)                       ← far away → fine
  [PASS] lock [19,26) double overlap        ← overlaps both [10,20) and [25,30)
  [PASS] lock [5,9) after unlock [0,10)     ← [0,10) removed, [5,9) doesn't reach [10,20)
  [PASS] lock [5,15) still overlaps [10,20) ← even after the first unlock, [10,20) blocks [5,15)
  merge: [1,6) [8,11) [15,20)              ← 6 intervals merged into 3

> java labs/day02/SlidingThroughput.java
  5 ops at t=0, 8 at t=0.5s, 3 at t=1.0s (first 5 evicted), 0 at t=1.5s
  burst of 100 at t=2.0s → all evicted by t=3.0s

> java labs/day02/SnapshotLookup.java
  before first snapshot → null, at t1 → 'Hello', between → still 'Hello', etc.

> java labs/day02/PresenceGraph.java
  Alice's collaborators = [Bob], Bob's = [Alice, Carol], Dave's = [] (alone)
  After Bob leaves doc1, Alice has no collaborators
```

### Mistakes people make with this (and what we did instead)
1. **Using a list to check lock overlaps** — O(n) per check. We used a `TreeMap` for O(log n).
2. **Fixed-bucket throughput counter** — counting in fixed 1-second buckets gives stale readings at bucket boundaries (you might show 0 ops/sec right after a burst ended 0.1 s ago). A sliding window always reflects the true last second.
3. **Strict `<` for window eviction** — if the cutoff is `nowNanos - windowNanos` and you use `<`, events at exactly the boundary stay in the window forever. We use `<=` to evict them.
4. **Forgetting that `floorEntry` can return `null`** — if you call `floorEntry` on an empty TreeMap or with a key smaller than all existing keys, you get `null`. Always check.
5. **Using `HashMap` in multithreaded code** — works fine in labs (single-threaded), but in the pipeline we'll need `ConcurrentHashMap`. The labs note this.

### Viva questions

1. Why did we choose a `TreeMap` for section locks instead of an `ArrayList` of intervals?
   <details><summary>answer</summary>A TreeMap keeps entries sorted by key, so `floorEntry(start)` and `ceilingEntry(start)` find the two possible overlapping neighbours in O(log n). An ArrayList would need an O(n) scan every time we check for overlap.</details>

2. What does `floorEntry(key)` return, and what is its time complexity?
   <details><summary>answer</summary>It returns the entry with the greatest key that is less than or equal to the given key, or null if no such entry exists. It costs O(log n) because TreeMap is a red-black BST and it walks from root to leaf.</details>

3. What is a sliding window, and why is it O(1) amortised per event?
   <details><summary>answer</summary>A sliding window keeps events from the most recent time span in a deque. Each event enters the deque once (addLast) and leaves once (pollFirst). Over n events, there are at most n adds and n removes = O(2n) = O(n) total work, so O(1) per event amortised.</details>

4. Why is the presence data modelled as a bipartite graph? What would BFS give you?
   <details><summary>answer</summary>Users and documents are two distinct kinds of nodes, and edges only connect a user to a document (never user-to-user or doc-to-doc). BFS from a user traverses their documents, then the other users on those documents — giving all direct collaborators in O(d + u) where d = docs and u = co-editors.</details>

5. What makes a HashMap degrade, and why does `ConcurrentHashMap` matter with threads?
   <details><summary>answer</summary>If many keys hash to the same bucket, lookups degrade from O(1) to O(log n) (tree buckets in Java 8+). With threads, `HashMap` has no synchronisation — two threads resizing or writing at the same time can corrupt the internal array. `ConcurrentHashMap` uses fine-grained locking (segment-level) so multiple threads can read and write concurrently without blocking each other.</details>

6. In the interval merge algorithm, why must we sort by start before scanning?
   <details><summary>answer</summary>If the intervals aren't sorted, a later interval with a smaller start could overlap an earlier one that we already closed. Sorting by start lets us walk left-to-right, knowing that the only possible overlap is with the current interval — one pass, O(k) after sorting.</details>

7. What is the difference between a `TreeMap` and a `PriorityQueue`? When would you pick each?
   <details><summary>answer</summary>Both use balanced trees internally. A PriorityQueue (min-heap) only gives efficient access to the smallest element (peek/poll in O(1)/O(log n)). A TreeMap gives O(log n) access to any key plus neighbours (floor, ceiling, range). Pick PriorityQueue for top-N or scheduling; pick TreeMap when you need key lookup, ranges, or ordered iteration.</details>

8. The `SlidingThroughput` eviction uses `<=` instead of `<`. What would go wrong with `<`?
   <details><summary>answer</summary>With `<`, events at exactly the cutoff boundary (`nowNanos - windowNanos`) would never be evicted — they'd stay in the deque forever, inflating the count. Using `<=` ensures events whose age equals the window size are correctly evicted.</details>

### Try it yourself (10 min)

1. In `IntervalLocks.java`, add a lock `[20, 25)` after the existing `[10, 20)` and `[25, 30)`. Predict: will it succeed? (Yes — it's exactly adjacent to both.) Run it and check.

2. In `SlidingThroughput.java`, change the window from `ONE_SEC` to `ONE_SEC * 2` (a 2-second window). Run it. Expected: the "3 ops at t=1.0s" test should now show 8 (because the first 5 ops at t=0 are still within 2 seconds). Change it back.

3. In `PresenceGraph.java`, add `graph.connect("Carol", "doc3")` after Dave's connection. Run it. Expected: Dave's collaborators are now `[Carol]` instead of `[]`, and Carol's collaborators are `[Bob, Dave]`. (Remove it after.)

### New glossary terms
Adjacency list, Bipartite graph, BFS, floorEntry, Sliding window, TreeMap (added to the Glossary above).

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
