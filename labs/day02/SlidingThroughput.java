import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Ops-per-second counter using a sliding 1-second window.
 *
 * CollabSpace's dashboard shows "operations merged per second".  Instead of
 * counting in fixed 1 s buckets (which gives stale numbers at bucket edges),
 * we keep a deque of recent timestamps and evict anything older than 1 s.
 *
 * Each record() and getRate() call is O(1) amortised because every timestamp
 * enters the deque once and leaves once.
 */
public class SlidingThroughput {

    private final Deque<Long> window = new ArrayDeque<>();
    private final long windowNanos;

    SlidingThroughput(long windowNanos) {
        this.windowNanos = windowNanos;
    }

    /** Record that one operation was merged at the given timestamp. */
    void record(long nowNanos) {
        evict(nowNanos);
        window.addLast(nowNanos);
    }

    /** How many operations were merged in the last window? */
    int getRate(long nowNanos) {
        evict(nowNanos);
        return window.size();
    }

    /** Remove timestamps older than the window from the front. */
    private void evict(long nowNanos) {
        long cutoff = nowNanos - windowNanos;
        while (!window.isEmpty() && window.peekFirst() <= cutoff) {
            window.pollFirst();
        }
    }

    // ── Main: self-checking demo ────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== SlidingThroughput: sliding-window ops/sec ===\n");

        long ONE_SEC = 1_000_000_000L;
        var counter = new SlidingThroughput(ONE_SEC);

        // Record 5 ops at t=0.0s
        for (int i = 0; i < 5; i++) {
            counter.record(0);
        }
        check(counter.getRate(0), 5, "5 ops at t=0");

        // Record 3 more at t=0.5s — total in window = 8
        long halfSec = ONE_SEC / 2;
        for (int i = 0; i < 3; i++) {
            counter.record(halfSec);
        }
        check(counter.getRate(halfSec), 8, "8 ops at t=0.5s");

        // At t=1.0s the first 5 ops (at t=0) fall out — 3 remain
        check(counter.getRate(ONE_SEC), 3, "3 ops at t=1.0s (first 5 evicted)");

        // At t=1.5s all ops have fallen out
        check(counter.getRate(ONE_SEC + halfSec), 0, "0 ops at t=1.5s");

        // Burst: 100 ops at t=2.0s
        long twoSec = 2 * ONE_SEC;
        for (int i = 0; i < 100; i++) {
            counter.record(twoSec);
        }
        check(counter.getRate(twoSec), 100, "burst of 100 at t=2.0s");

        // Just inside window at t=2.999...s
        check(counter.getRate(twoSec + ONE_SEC - 1), 100, "100 still in window at t≈3.0s");

        // Just outside at t=3.0s
        check(counter.getRate(twoSec + ONE_SEC), 0, "0 at t=3.0s (all evicted)");

        System.out.println("\nAll checks passed.");
    }

    private static void check(int actual, int expected, String label) {
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("  [%s] %s (got %d)%n", status, label, actual);
        if (actual != expected) throw new AssertionError(label + ": expected " + expected + " got " + actual);
    }
}
