import java.util.Random;

/**
 * Day 1 lab 1 - find an edit operation by its OperationID.
 *
 * Operation IDs come out of the database in increasing order (AUTO_INCREMENT),
 * so the array is already sorted. That lets us use binary search instead of
 * checking every element.
 *
 * Run: java labs\day01\OpSearch.java
 */
public class OpSearch {

    // Counts comparisons so we can see the difference between the two approaches.
    static long comparisons;

    /** Brute force: look at every ID until we find it. O(n) time, O(1) space. */
    static int linearSearch(long[] ids, long target) {
        for (int i = 0; i < ids.length; i++) {
            comparisons++;
            if (ids[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Divide and conquer: compare with the middle, throw away the half that
     * cannot contain the target. O(log n) time, O(1) space.
     * Precondition: ids is sorted ascending.
     */
    static int binarySearch(long[] ids, long target) {
        int low = 0;
        int high = ids.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;   // avoids int overflow of (low + high)
            comparisons++;
            if (ids[mid] == target) {
                return mid;
            } else if (ids[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /** Builds n sorted IDs with small random gaps, like rows left after some deletes. */
    static long[] sortedIds(int n, long seed) {
        Random random = new Random(seed);
        long[] ids = new long[n];
        long next = 1000;
        for (int i = 0; i < n; i++) {
            next += 1 + random.nextInt(3);
            ids[i] = next;
        }
        return ids;
    }

    static void compare(long[] ids, long target) {
        comparisons = 0;
        int linearIndex = linearSearch(ids, target);
        long linearComparisons = comparisons;

        comparisons = 0;
        int binaryIndex = binarySearch(ids, target);
        long binaryComparisons = comparisons;

        System.out.printf("n=%,10d  target=%,10d  index=%,8d  linear=%,9d comparisons  binary=%2d comparisons  %s%n",
                ids.length, target, binaryIndex, linearComparisons, binaryComparisons,
                linearIndex == binaryIndex ? "OK" : "MISMATCH!");
    }

    public static void main(String[] args) {
        System.out.println("=== Find an OperationID: linear vs binary search ===");

        long[] small = {1001, 1002, 1005, 1006, 1010, 1011, 1015, 1020};
        compare(small, 1010);           // present, middle
        compare(small, 1001);           // first element
        compare(small, 1020);           // last element
        compare(small, 1007);           // missing

        long[] big = sortedIds(1_000_000, 42);
        compare(big, big[0]);
        compare(big, big[big.length / 2]);
        compare(big, big[big.length - 1]);
        compare(big, big[big.length - 1] + 5);   // missing, larger than all

        System.out.println();
        System.out.println("Binary search needs at most floor(log2 n) + 1 comparisons: "
                + (int) (Math.floor(Math.log(big.length) / Math.log(2)) + 1) + " for n = 1,000,000.");
    }
}
