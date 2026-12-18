# Day 02 Labs — Complexity Notes

| Lab | Key operation | Structure | Time | Space | Why |
|---|---|---|---|---|---|
| **IntervalLocks** (overlap check) | `tryLock(start, end)` | `TreeMap<Integer, Integer>` | O(log n) — `floorEntry` + `ceilingEntry` | O(n) locks | Only 2 neighbour checks needed vs O(n) list scan |
| **IntervalLocks** (merge intervals) | `mergeIntervals(list)` | sort + single scan | O(k log k) sort + O(k) scan | O(k) merged list | Classic sweep-line; two-pointer walk after sort |
| **SlidingThroughput** | `record` / `getRate` | `ArrayDeque<Long>` | O(1) amortised — each timestamp enters and leaves the deque exactly once | O(w) where w = events in window | Deque head eviction keeps the window bounded |
| **SnapshotLookup** | `lookupAt(T)` | `TreeMap<LocalDateTime, String>` | O(log n) — `floorEntry` | O(n) snapshots | Red-black BST gives logarithmic floor search; ArrayList would need O(n) scan |
| **PresenceGraph** (BFS collaborators) | `collaboratorsBFS(user)` | `HashMap` adjacency + `ArrayDeque` queue | O(d + u) where d = user's docs, u = total co-editors | O(d + u) visited sets | BFS naturally discovers the 2-hop neighbourhood of a bipartite graph |

## Comparison with Day 01 structures

| Day 01 | Day 02 counterpart | Upgrade |
|---|---|---|
| Binary search on sorted array (`OpSearch`) | `TreeMap.floorEntry` (`SnapshotLookup`) | TreeMap maintains order on insert; no manual sort needed |
| `PriorityQueue` for top-N (`TopDocuments`) | `TreeMap` for overlap check (`IntervalLocks`) | Both are balanced trees; PQ gives min/max, TreeMap gives arbitrary key lookup |
| Linear scan for duplicates (`DuplicateSessions`) | `HashMap` adjacency lists (`PresenceGraph`) | HashMap O(1) lookup enables efficient graph traversal |
| Stack for undo (`UndoStack`) | Deque for sliding window (`SlidingThroughput`) | Both are LIFO/FIFO-capable; deque adds efficient head removal |
