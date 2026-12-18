# Day 02 — Problem framing complete

**Course topics:** trees, hashing & HashMap, graphs, two-pointer & sliding window, problem-solving lab II.
**Excel capstone column:** Phase 0 part 2 — business problem statement, entity list, algorithm/data-structure decision table (input for Day 3 backlog).

## Goal
A written problem framing for CollabSpace that the backlog and schema come from, plus 3 labs for the trickier structures.

## Before you start
- Day 1 done and pushed. Read the case study §1 (overview) and §3 (database) once yourself.

## Agent does (say: `execute Day 2`)
1. `docs/PROBLEM_FRAMING.md`:
   - **Problem statement** (Inkwell's check-out problem → what CollabSpace fixes), in ≤ 150 words.
   - **Stakeholders & goals** (from PRD §2).
   - **Entity list**: User, Document, Session, EditOperation (Insert/Delete), DocumentSnapshot — attributes, keys, relationships (the 6 relationships from the case study).
   - **Assumptions** (plain text, single server, simulated clients, 2-minute timeout, etc.).
   - **DS decision table**: need → structure → why → complexity. Must cover: presence map (`ConcurrentHashMap<docId, Set<sessionId>>`), op queue (`ArrayBlockingQueue`), revision log (`ArrayList` per doc), section locks (sorted intervals / `TreeMap` overlap check), snapshot lookup by time (`TreeMap.floorEntry`), throughput counter (sliding window deque), top-N (heap / sort), stale detection (scan vs `PriorityQueue` by LastSeenAt), op counts by type (`EnumMap`).
2. `labs/day02/`:
   - `IntervalLocks.java` — section-lock overlap detection with a `TreeMap<start, end>`; two-pointer merge of overlapping intervals.
   - `SlidingThroughput.java` — ops-per-second over a sliding 1 s window (deque of timestamps).
   - `SnapshotLookup.java` — find the snapshot in effect at time T (`TreeMap.floorEntry`, a BST under the hood).
   - `PresenceGraph.java` — bipartite user↔document graph as adjacency `HashMap`s; BFS "who shares a document with user X".
3. Add rows for the new labs to `labs/day02/COMPLEXITY.md`.
4. Commit `docs: problem framing and DS decision table` + `feat(labs): day 2 labs`.

## Verify
```powershell
java labs\day02\IntervalLocks.java
java labs\day02\SlidingThroughput.java
java labs\day02\SnapshotLookup.java
java labs\day02\PresenceGraph.java
```

## YOU do manually
1. Read `PROBLEM_FRAMING.md` and fix anything you'd say differently — it's your project; the trainer may ask you to present it.
2. Draw the entity relationships by hand once (paper is fine) — it makes Day 5 easy.
3. Push. Stand-up note.

## Understand it
- Why a `TreeMap` for intervals instead of a list? What does `floorEntry` cost?
- What is a sliding window and why is it O(1) amortised per event?
- Why is the presence data a graph? What would BFS give you?
- What makes a HashMap degrade, and why does `ConcurrentHashMap` matter with threads?
