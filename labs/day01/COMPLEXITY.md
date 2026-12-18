# Day 1 — Complexity justification note

n = number of items; N = how many results we want (top-N); d = number of documents; m = number of operations.

| Lab | Problem | Approach | Time | Extra space | Why this data structure | Where CollabSpace uses it |
|---|---|---|---|---|---|---|
| `OpSearch` | Find an operation by OperationID | Linear search (brute force) | O(n) | O(1) | Works on unsorted data, but checks every element | — (baseline) |
| | | **Binary search** (divide & conquer) | **O(log n)** | O(1) | IDs are AUTO_INCREMENT, so they're already sorted; halving the range each step needs ≤ 20 comparisons for 1,000,000 IDs | Looking up an op in a document's in-memory log by ID |
| `OpSort` | Replay ops in (AppliedAt, OperationID) order | Insertion sort | O(n²) worst, O(n) nearly sorted | O(1) | Fine for tiny input; 20× slower than merge sort at 1,000 items, 21× at 20,000 | — (baseline) |
| | | **Merge sort** (divide & conquer) | **O(n log n)** always | O(n) | Predictable speed and **stable**: ops with equal timestamps keep their order | Rebuilding a document from snapshot + ops (`getDocumentSnapshot`) |
| `DuplicateSessions` | Same user has 2 Active sessions on 1 document | Compare every pair | O(n²) | O(1) | Simple but 1.5 s at 40,000 sessions | — (baseline) |
| | | **HashSet of (userId, documentId)** | **O(n) average** | O(n) | `add` is O(1) on average and returns false if the key is already present; a record key gives correct `equals`/`hashCode` | Presence list must not show a person twice; `openSession` can detect re-connects |
| `TopDocuments` | N most active documents | Count with HashMap, then sort all | O(m + d log d) | O(d) | Simple, but sorts documents we'll throw away | — (baseline) |
| | | Count with HashMap, then **min-heap of size N** (greedy: keep the best N so far) | **O(m + d log N)** | O(d + N) | Heap head = weakest of the current top N, so each new document is one compare and maybe one O(log N) swap | Dashboard "top documents", `getMostActiveDocuments` |
| `UndoStack` | Undo the last edit | **Stack** (array, grows ×2) | O(1) push*/pop | O(n) | Undo is last-in-first-out | Per-session undo (stretch goal) |
| | Buffer incoming edits | **Bounded circular queue** | O(1) offer/poll | O(capacity) | Edits must be handled first-in-first-out; a fixed capacity stops memory from growing without limit and pushes back on producers when full | The real pipeline's `ArrayBlockingQueue` (Day 18) |

\* amortised: an occasional resize copies everything, but averaged over many pushes it's O(1).

## Measured on this machine (from the lab output)
| Measurement | Result |
|---|---|
| Binary vs linear search, 1,000,000 IDs, last element | 20 vs 1,000,000 comparisons |
| Merge vs insertion sort, 20,000 ops | ~12 ms vs ~260 ms |
| HashSet vs brute force, 40,000 sessions | ~6 ms vs ~1,500 ms |
| Heap vs sort, top 5 of 50,000 documents | ~7 ms vs ~18 ms |

## Which technique is which
| Technique | Where it appears today |
|---|---|
| Brute force | linear search, pairwise duplicate check |
| Greedy | top-N heap: keep the best N seen so far, never reconsider dropped items |
| Divide and conquer | binary search, merge sort |
| Dynamic programming | not needed today. Later example: the minimum number of insert/delete ops to turn one snapshot into another is the edit-distance DP |
