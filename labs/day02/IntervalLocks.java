import java.util.*;

/**
 * Section-lock overlap detection using a TreeMap<start, end>.
 *
 * CollabSpace lets a session lock a range of a document (e.g. a table or
 * heading).  Before granting a lock we must check that it does not overlap
 * any existing lock.  A TreeMap gives us O(log n) neighbour lookup via
 * floorEntry / ceilingEntry instead of scanning the whole list.
 *
 * Also demonstrates a classic two-pointer merge of overlapping intervals.
 */
public class IntervalLocks {

    // ── Lock store: start → end (no two locks overlap) ──────────────
    private final TreeMap<Integer, Integer> locks = new TreeMap<>();

    /**
     * Try to add a lock [start, end).  Returns true if granted (no overlap).
     * Uses floorEntry and ceilingEntry to check the two neighbours in O(log n).
     */
    boolean tryLock(int start, int end) {
        // Check the lock that starts at or just before `start`
        Map.Entry<Integer, Integer> floor = locks.floorEntry(start);
        if (floor != null && floor.getValue() > start) {
            return false;   // floor's end extends past our start → overlap
        }

        // Check the lock that starts at or just after `start`
        Map.Entry<Integer, Integer> ceiling = locks.ceilingEntry(start);
        if (ceiling != null && ceiling.getKey() < end) {
            return false;   // ceiling starts before our end → overlap
        }

        locks.put(start, end);
        return true;
    }

    /** Remove an existing lock. */
    void unlock(int start) {
        locks.remove(start);
    }

    /** Current locks (for display). */
    Map<Integer, Integer> currentLocks() {
        return Collections.unmodifiableMap(locks);
    }

    // ── Two-pointer merge of overlapping intervals ──────────────────
    /**
     * Given a list of [start, end) intervals (not necessarily sorted),
     * merge all overlapping ones into a minimal set.
     * Classic two-pointer / sweep-line approach: sort by start, then
     * walk left-to-right extending the current interval.
     */
    static List<int[]> mergeIntervals(List<int[]> intervals) {
        if (intervals.isEmpty()) return List.of();

        // Sort by start (break ties by end descending so wider intervals come first)
        intervals.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0])
                                                : Integer.compare(b[1], a[1]));

        List<int[]> merged = new ArrayList<>();
        int[] current = intervals.get(0);

        for (int i = 1; i < intervals.size(); i++) {
            int[] next = intervals.get(i);
            if (next[0] <= current[1]) {
                // Overlapping or adjacent — extend current
                current[1] = Math.max(current[1], next[1]);
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        return merged;
    }

    // ── Main: self-checking demo ────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== IntervalLocks: TreeMap overlap detection ===\n");

        var store = new IntervalLocks();

        // Lock [0,10) for session 1 — should succeed
        check(store.tryLock(0, 10), true, "lock [0,10)");

        // Lock [5,15) — overlaps [0,10) — should fail
        check(store.tryLock(5, 15), false, "lock [5,15) overlaps");

        // Lock [10,20) — adjacent, no overlap — should succeed
        check(store.tryLock(10, 20), true, "lock [10,20) adjacent");

        // Lock [25,30) — no overlap — should succeed
        check(store.tryLock(25, 30), true, "lock [25,30)");

        // Lock [19,26) — overlaps [10,20) and [25,30) — should fail
        check(store.tryLock(19, 26), false, "lock [19,26) double overlap");

        // Unlock [0,10) then lock [5,9) — now it fits (doesn't reach [10,20))
        store.unlock(0);
        check(store.tryLock(5, 9), true, "lock [5,9) after unlock [0,10)");

        // Lock [5,15) still fails — overlaps [10,20)
        store.unlock(5);
        check(store.tryLock(5, 15), false, "lock [5,15) still overlaps [10,20)");

        System.out.println("\nCurrent locks: " + store.currentLocks());

        // ── Interval merge demo ──
        System.out.println("\n=== Two-pointer interval merge ===\n");

        List<int[]> intervals = new ArrayList<>(List.of(
            new int[]{1, 3}, new int[]{2, 6}, new int[]{8, 10},
            new int[]{15, 18}, new int[]{17, 20}, new int[]{9, 11}
        ));

        List<int[]> merged = mergeIntervals(intervals);
        System.out.print("Input:  ");
        intervals.forEach(iv -> System.out.printf("[%d,%d) ", iv[0], iv[1]));
        System.out.print("\nMerged: ");
        merged.forEach(iv -> System.out.printf("[%d,%d) ", iv[0], iv[1]));
        System.out.println();

        // Expected: [1,6) [8,11) [15,20)
        check(merged.size() == 3, true, "merge count = 3");
        check(merged.get(0)[0] == 1 && merged.get(0)[1] == 6, true, "[1,6)");
        check(merged.get(1)[0] == 8 && merged.get(1)[1] == 11, true, "[8,11)");
        check(merged.get(2)[0] == 15 && merged.get(2)[1] == 20, true, "[15,20)");

        System.out.println("\nAll checks passed.");
    }

    private static void check(boolean actual, boolean expected, String label) {
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("  [%s] %s%n", status, label);
        if (actual != expected) throw new AssertionError("Check failed: " + label);
    }
}
