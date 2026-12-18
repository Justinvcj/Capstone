import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Day 1 lab 2 - put edit operations in the order they were applied.
 *
 * To rebuild a document we must replay its operations in (AppliedAt, OperationID)
 * order. Merge sort does this in O(n log n) and is stable: operations with equal
 * keys keep their original relative order.
 *
 * Run: java labs\day01\OpSort.java
 */
public class OpSort {

    /** A cut-down EditOperation: only the fields this lab needs. */
    record Op(long operationId, long appliedAtMicros, String content) { }

    /** Replay order: earliest time first; same time -> lower ID first. */
    static final Comparator<Op> REPLAY_ORDER =
            Comparator.comparingLong(Op::appliedAtMicros).thenComparingLong(Op::operationId);

    // ---------------------------------------------------------------- merge sort

    /** Divide and conquer. O(n log n) time, O(n) extra space, stable. */
    static void mergeSort(Op[] ops, Comparator<Op> order) {
        if (ops.length < 2) {
            return;
        }
        Op[] buffer = new Op[ops.length];
        mergeSort(ops, buffer, 0, ops.length - 1, order);
    }

    private static void mergeSort(Op[] ops, Op[] buffer, int left, int right, Comparator<Op> order) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(ops, buffer, left, mid, order);
        mergeSort(ops, buffer, mid + 1, right, order);
        merge(ops, buffer, left, mid, right, order);
    }

    private static void merge(Op[] ops, Op[] buffer, int left, int mid, int right, Comparator<Op> order) {
        System.arraycopy(ops, left, buffer, left, right - left + 1);
        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            // "<=" takes from the left half on ties - this is what makes the sort stable.
            if (order.compare(buffer[i], buffer[j]) <= 0) {
                ops[k++] = buffer[i++];
            } else {
                ops[k++] = buffer[j++];
            }
        }
        while (i <= mid) {
            ops[k++] = buffer[i++];
        }
        while (j <= right) {
            ops[k++] = buffer[j++];
        }
    }

    // ------------------------------------------------------------ insertion sort

    /** Simple, stable, O(n^2) worst case - fine for tiny or nearly-sorted input. */
    static void insertionSort(Op[] ops, Comparator<Op> order) {
        for (int i = 1; i < ops.length; i++) {
            Op current = ops[i];
            int j = i - 1;
            while (j >= 0 && order.compare(ops[j], current) > 0) {
                ops[j + 1] = ops[j];
                j--;
            }
            ops[j + 1] = current;
        }
    }

    // ------------------------------------------------------------------- helpers

    static Op[] randomOps(int n, long seed) {
        Random random = new Random(seed);
        Op[] ops = new Op[n];
        for (int i = 0; i < n; i++) {
            // Few distinct timestamps on purpose, so many operations share the same AppliedAt.
            long time = 1_000_000L + random.nextInt(Math.max(1, n / 4)) * 1000L;
            ops[i] = new Op(i + 1, time, "op" + (i + 1));
        }
        // Shuffle so IDs are not already in order.
        for (int i = n - 1; i > 0; i--) {
            int swap = random.nextInt(i + 1);
            Op tmp = ops[i];
            ops[i] = ops[swap];
            ops[swap] = tmp;
        }
        return ops;
    }

    static boolean isSorted(Op[] ops, Comparator<Op> order) {
        for (int i = 1; i < ops.length; i++) {
            if (order.compare(ops[i - 1], ops[i]) > 0) {
                return false;
            }
        }
        return true;
    }

    static void timeBoth(int n) {
        Op[] forMerge = randomOps(n, 7);
        Op[] forInsertion = forMerge.clone();

        long start = System.nanoTime();
        mergeSort(forMerge, REPLAY_ORDER);
        long mergeMicros = (System.nanoTime() - start) / 1000;

        String insertionResult;
        if (n <= 20_000) {
            start = System.nanoTime();
            insertionSort(forInsertion, REPLAY_ORDER);
            long insertionMicros = (System.nanoTime() - start) / 1000;
            insertionResult = String.format("%,10d us  sorted=%b", insertionMicros, isSorted(forInsertion, REPLAY_ORDER));
        } else {
            insertionResult = "   skipped (would take far too long at O(n^2))";
        }
        System.out.printf("n=%,8d   merge sort %,8d us  sorted=%b   |   insertion sort %s%n",
                n, mergeMicros, isSorted(forMerge, REPLAY_ORDER), insertionResult);
    }

    public static void main(String[] args) {
        System.out.println("=== Stability: sort by AppliedAt ONLY, ties keep input order ===");
        Op[] ops = {
                new Op(7, 300, "c"),
                new Op(3, 100, "H"),
                new Op(9, 200, "first at t=200"),
                new Op(4, 200, "second at t=200"),
                new Op(5, 100, "i"),
        };
        mergeSort(ops, Comparator.comparingLong(Op::appliedAtMicros));
        for (Op op : ops) {
            System.out.printf("  t=%d  id=%d  %s%n", op.appliedAtMicros(), op.operationId(), op.content());
        }
        System.out.println("  -> id 9 stays before id 4 (same time, original order kept).");

        System.out.println();
        System.out.println("=== Replay order (AppliedAt, then OperationID) ===");
        mergeSort(ops, REPLAY_ORDER);
        for (Op op : ops) {
            System.out.printf("  t=%d  id=%d%n", op.appliedAtMicros(), op.operationId());
        }

        System.out.println();
        System.out.println("=== Cross-check against Java's List.sort (also a stable merge sort, TimSort) ===");
        Op[] mine = randomOps(5_000, 11);
        List<Op> library = new ArrayList<>(List.of(mine));
        mergeSort(mine, REPLAY_ORDER);
        library.sort(REPLAY_ORDER);
        System.out.println("  same result: " + library.equals(List.of(mine)));

        System.out.println();
        System.out.println("=== Timing ===");
        timeBoth(10);
        timeBoth(1_000);
        timeBoth(20_000);
        timeBoth(100_000);
    }
}
